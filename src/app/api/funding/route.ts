import { NextResponse } from 'next/server';
import { auth } from '@/auth';
import { prisma } from '@/lib/prisma';
import { forwardToSpring } from '@/lib/spring-client';

export async function POST(request: Request) {
  const session = await auth();
  if (!session?.user) {
    return NextResponse.json({ message: 'Unauthorized' }, { status: 401 });
  }

  const { proposalId, amount } = await request.json();
  if (!proposalId || !amount) {
    return NextResponse.json({ message: 'proposalId and amount are required' }, { status: 400 });
  }

  const springResponse = await forwardToSpring('/api/spring/funding', {
    method: 'POST',
    userId: session.user.id,
    role: session.user.role,
    body: { proposalId, amount: Number(amount) },
  });
  if (springResponse) return springResponse;

  const contribution = await prisma.fundingContribution.create({
    data: {
      proposalId,
      amount: Number(amount),
      contributorId: session.user.id,
    },
    include: { contributor: { select: { name: true } } },
  });

  return NextResponse.json({
    contribution: {
      id: contribution.id,
      amount: contribution.amount,
      proposalId: contribution.proposalId,
      contributor: contribution.contributor.name,
      date: contribution.contributionDate.toISOString(),
    },
  });
}
