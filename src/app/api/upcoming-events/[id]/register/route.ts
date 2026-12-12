import { NextResponse } from 'next/server';
import { auth } from '@/auth';
import { prisma } from '@/lib/prisma';
import { ensureEPass } from '@/lib/epass.service';
import { NotificationService } from '@/lib/engagement/notification.service';

export async function POST(_: Request, { params }: { params: Promise<{ id: string }> }) {
  const session = await auth();
  if (!session?.user) return NextResponse.json({ message: 'Unauthorized' }, { status: 401 });
  if (session.user.role !== 'STUDENT') {
    return NextResponse.json({ message: 'Only students can register for events' }, { status: 403 });
  }

  const { id } = await params;
  const userId = session.user.id;

  const event = await prisma.eventProposal.findUnique({
    where: { id },
    select: {
      id: true,
      title: true,
      status: true,
      participantLimit: true,
      authorId: true,
      _count: { select: { registrations: true } },
    },
  });

  if (!event) return NextResponse.json({ message: 'Event not found' }, { status: 404 });

  if (!['ACCEPTED', 'PENDING_FACULTY_APPROVAL', 'PENDING_ADMIN_APPROVAL'].includes(event.status)) {
    return NextResponse.json({ message: 'Registration is not open for this event' }, { status: 400 });
  }

  const existing = await prisma.registration.findUnique({
    where: { userId_eventId: { userId, eventId: id } },
  });

  if (existing) {
    const existingPass = await prisma.ePass.findUnique({
      where: {
        eventId_studentId_roleType: {
          eventId: id,
          studentId: userId,
          roleType: 'PARTICIPANT',
        },
      },
      select: { downloadCount: true },
    });

    if (existingPass && existingPass.downloadCount > 0) {
      return NextResponse.json(
        { message: 'You cannot cancel registration after downloading your ticket' },
        { status: 403 }
      );
    }

    await prisma.$transaction([
      prisma.registration.delete({ where: { userId_eventId: { userId, eventId: id } } }),
      prisma.ePass.deleteMany({ where: { eventId: id, studentId: userId, roleType: 'PARTICIPANT' } }),
      prisma.calendarEvent.deleteMany({ where: { eventId: id, userId, roleType: 'PARTICIPANT' } }),
      prisma.user.update({ where: { id: userId }, data: { registeredEventsCount: { decrement: 1 } } }),
    ]);

    return NextResponse.json({
      registered: false,
      registrationCount: Math.max(0, event._count.registrations - 1),
      epass: null,
    });
  }

  // Enforce participant limit set by the event proposer
  if (
    event.participantLimit !== null &&
    event.participantLimit !== undefined &&
    event._count.registrations >= event.participantLimit
  ) {
    return NextResponse.json({ message: 'This event has reached its participant limit' }, { status: 400 });
  }

  const alreadyInCalendar = await prisma.calendarEvent.findFirst({
    where: { userId, eventId: id, roleType: 'PARTICIPANT' },
  });

  const newCount = event._count.registrations + 1;

  await prisma.$transaction([
    prisma.registration.create({ data: { userId, eventId: id } }),
    prisma.user.update({ where: { id: userId }, data: { registeredEventsCount: { increment: 1 } } }),
    ...(alreadyInCalendar
      ? []
      : [prisma.calendarEvent.create({ data: { userId, eventId: id, roleType: 'PARTICIPANT' } })]),
  ]);

  const epass = await ensureEPass(id, userId, 'PARTICIPANT');

  if (newCount % 10 === 0) {
    await NotificationService.send(
      event.authorId,
      'Registration Milestone',
      `${newCount} members have registered for "${event.title}"!`,
      id
    );
  } else {
    await NotificationService.send(
      event.authorId,
      'New Registration',
      `A new student registered for "${event.title}".`,
      id
    );
  }

  return NextResponse.json({
    registered: true,
    registrationCount: newCount,
    epass: {
      id: epass.id,
      passCode: epass.passCode,
      roleType: epass.roleType,
      downloadCount: epass.downloadCount,
    },
  });
}
