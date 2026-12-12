import { prisma } from '@/lib/prisma';
import { generatePassCode, generateQRCode } from '@/lib/qrcode';

export type TicketRoleType = 'PARTICIPANT' | 'VOLUNTEER';

/**
 * Finds or creates an E-Pass for a student and event in the specified role.
 */
export async function ensureEPass(
  eventId: string,
  studentId: string,
  roleType: TicketRoleType
) {
  const existing = await prisma.ePass.findUnique({
    where: {
      eventId_studentId_roleType: {
        eventId,
        studentId,
        roleType,
      },
    },
  });

  if (existing) {
    return existing;
  }

  const passCode = generatePassCode();
  const qrPayload = JSON.stringify({
    passCode,
    eventId,
    studentId,
    role: roleType,
  });
  const qrCodeUrl = await generateQRCode(qrPayload);

  return prisma.ePass.create({
    data: {
      eventId,
      studentId,
      roleType,
      passCode,
      qrCodeUrl,
    },
  });
}
