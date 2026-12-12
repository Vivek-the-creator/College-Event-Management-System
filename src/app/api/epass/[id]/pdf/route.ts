import { NextResponse } from 'next/server';
import { auth } from '@/auth';
import { prisma } from '@/lib/prisma';
import { generateTicketPdf } from '@/lib/ticket-pdf';

const APPROVED_VOLUNTEER_STATUSES = ['SELECTED', 'PROPOSER_SELECTED'];

export async function GET(
  _request: Request,
  { params }: { params: Promise<{ id: string }> }
) {
  const session = await auth();
  if (!session?.user) {
    return NextResponse.json({ message: 'Unauthorized' }, { status: 401 });
  }

  const { id: epassId } = await params;

  const epass = await prisma.ePass.findUnique({
    where: { id: epassId },
    include: {
      event: {
        select: {
          id: true,
          title: true,
          category: true,
          venue: true,
          startDate: true,
          endDate: true,
          author: { select: { name: true } },
        },
      },
      student: {
        select: {
          id: true,
          name: true,
          email: true,
          department: true,
          rollNumber: true,
          year: true,
          section: true,
        },
      },
    },
  });

  if (!epass) {
    return NextResponse.json({ message: 'Ticket not found' }, { status: 404 });
  }

  if (epass.studentId !== session.user.id && session.user.role !== 'ADMIN') {
    return NextResponse.json({ message: 'Forbidden' }, { status: 403 });
  }

  if (epass.roleType === 'VOLUNTEER') {
    const volunteerApp = await prisma.volunteerApplication.findUnique({
      where: {
        eventId_studentId: {
          eventId: epass.eventId,
          studentId: epass.studentId,
        },
      },
      select: { status: true },
    });

    if (!volunteerApp || !APPROVED_VOLUNTEER_STATUSES.includes(volunteerApp.status)) {
      return NextResponse.json(
        { message: 'Volunteer ticket can only be downloaded after approval' },
        { status: 403 }
      );
    }
  }

  const updated = await prisma.ePass.update({
    where: { id: epass.id },
    data: {
      downloadCount: { increment: 1 },
      downloadedAt: epass.downloadedAt ?? new Date(),
    },
  });

  const pdfBytes = await generateTicketPdf({
    passCode: epass.passCode,
    roleType: epass.roleType,
    qrCodeUrl: epass.qrCodeUrl,
    createdAt: epass.createdAt,
    event: {
      title: epass.event.title,
      category: epass.event.category,
      venue: epass.event.venue,
      startDate: epass.event.startDate,
      endDate: epass.event.endDate,
      organizerName: epass.event.author.name,
    },
    attendee: {
      name: epass.student.name,
      email: epass.student.email,
      rollNumber: epass.student.rollNumber,
      department: epass.student.department,
      year: epass.student.year,
      section: epass.student.section,
    },
  });

  return new NextResponse(Buffer.from(pdfBytes), {
    status: 200,
    headers: {
      'Content-Type': 'application/pdf',
      'Content-Disposition': `attachment; filename="CampusConnect-Ticket-${epass.passCode}.pdf"`,
      'X-Download-Count': String(updated.downloadCount),
      'Cache-Control': 'no-store',
    },
  });
}
