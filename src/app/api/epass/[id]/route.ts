import { NextResponse } from 'next/server';
import { auth } from '@/auth';
import { prisma } from '@/lib/prisma';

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
    return NextResponse.json({ message: 'E-Pass not found' }, { status: 404 });
  }

  if (epass.studentId !== session.user.id && session.user.role !== 'ADMIN') {
    return NextResponse.json({ message: 'Forbidden' }, { status: 403 });
  }

  return NextResponse.json({
    epass: {
      ...epass,
      createdAt: epass.createdAt.toISOString(),
      downloadedAt: epass.downloadedAt ? epass.downloadedAt.toISOString() : null,
      event: epass.event
        ? {
            title: epass.event.title,
            category: epass.event.category,
            venue: epass.event.venue,
            startDate: epass.event.startDate.toISOString(),
            endDate: epass.event.endDate.toISOString(),
            organizerName: epass.event.author.name,
          }
        : null,
      student: epass.student ?? null,
    },
  });
}
