import { PDFDocument, StandardFonts, rgb } from 'pdf-lib';
import { generateQRCode } from '@/lib/qrcode';

export interface TicketPdfInput {
  passCode: string;
  roleType: string;
  qrCodeUrl: string;
  createdAt: Date;
  event: {
    title: string;
    category: string;
    venue: string;
    startDate: Date;
    endDate: Date;
    organizerName?: string | null;
  };
  attendee: {
    name: string;
    email: string;
    rollNumber?: string | null;
    department?: string | null;
    year?: number | null;
    section?: string | null;
  };
}

function sanitizeText(value: string | null | undefined, fallback = 'N/A'): string {
  if (!value) return fallback;
  // Standard PDFWinAnsiEncoding only supports Latin-1 characters
  return value.replace(/[^\x20-\xFF]/g, ' ').trim() || fallback;
}

function formatDateTime(date: Date): string {
  return date.toLocaleString('en-US', {
    weekday: 'short',
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}

function wrapText(text: string, maxChars: number): string[] {
  const words = sanitizeText(text, '').split(/\s+/).filter(Boolean);
  const lines: string[] = [];
  let current = '';
  for (const word of words) {
    if ((current + ' ' + word).trim().length > maxChars) {
      if (current) lines.push(current);
      current = word;
    } else {
      current = (current + ' ' + word).trim();
    }
  }
  if (current) lines.push(current);
  return lines.length ? lines : ['Event'];
}

export async function generateTicketPdf(input: TicketPdfInput): Promise<Uint8Array> {
  const pdfDoc = await PDFDocument.create();
  const page = pdfDoc.addPage([595, 420]); // Landscape A5-style ticket
  const { width, height } = page.getSize();

  const fontRegular = await pdfDoc.embedFont(StandardFonts.Helvetica);
  const fontBold = await pdfDoc.embedFont(StandardFonts.HelveticaBold);

  const isVolunteer = input.roleType === 'VOLUNTEER';
  const accent = isVolunteer ? rgb(0.427, 0.157, 0.851) : rgb(0.145, 0.388, 0.922);
  const dark = rgb(0.067, 0.094, 0.153);
  const muted = rgb(0.392, 0.455, 0.545);
  const border = rgb(0.886, 0.910, 0.941);
  const cardBg = rgb(0.976, 0.980, 0.988);

  // Outer ticket border
  page.drawRectangle({
    x: 20,
    y: 20,
    width: width - 40,
    height: height - 40,
    borderColor: border,
    borderWidth: 1.5,
    color: rgb(1, 1, 1),
  });

  // Top header banner
  page.drawRectangle({
    x: 20,
    y: height - 92,
    width: width - 40,
    height: 72,
    color: accent,
  });

  page.drawText('CAMPUSCONNECT EVENT TICKET', {
    x: 38,
    y: height - 48,
    size: 10,
    font: fontBold,
    color: rgb(0.9, 0.94, 1),
  });

  // Role badge
  const roleLabel = isVolunteer ? 'VOLUNTEER PASS' : 'PARTICIPANT PASS';
  const badgeWidth = isVolunteer ? 128 : 138;
  page.drawRectangle({
    x: width - 38 - badgeWidth,
    y: height - 66,
    width: badgeWidth,
    height: 26,
    color: rgb(1, 1, 1),
  });
  page.drawText(roleLabel, {
    x: width - 38 - badgeWidth + 12,
    y: height - 57,
    size: 10,
    font: fontBold,
    color: accent,
  });

  // Event title (wrapped up to 2 lines)
  const titleLines = wrapText(input.event.title, 44).slice(0, 2);
  titleLines.forEach((line, idx) => {
    page.drawText(line, {
      x: 38,
      y: height - 68 - idx * 18,
      size: 16,
      font: fontBold,
      color: rgb(1, 1, 1),
    });
  });

  // Left column: Event Details + Attendee Details
  const leftX = 38;
  let cursorY = height - 118;

  page.drawText('EVENT DETAILS', {
    x: leftX,
    y: cursorY,
    size: 9,
    font: fontBold,
    color: accent,
  });
  cursorY -= 16;

  const eventRows: Array<[string, string]> = [
    ['Category', sanitizeText(input.event.category)],
    ['Venue', sanitizeText(input.event.venue)],
    ['Starts', formatDateTime(input.event.startDate)],
    ['Ends', formatDateTime(input.event.endDate)],
    ['Organizer', sanitizeText(input.event.organizerName)],
  ];

  for (const [label, value] of eventRows) {
    page.drawText(`${label}:`, {
      x: leftX,
      y: cursorY,
      size: 9.5,
      font: fontBold,
      color: muted,
    });
    page.drawText(sanitizeText(value).slice(0, 42), {
      x: leftX + 70,
      y: cursorY,
      size: 9.5,
      font: fontRegular,
      color: dark,
    });
    cursorY -= 15;
  }

  cursorY -= 10;
  page.drawLine({
    start: { x: leftX, y: cursorY + 4 },
    end: { x: 375, y: cursorY + 4 },
    thickness: 1,
    color: border,
  });
  cursorY -= 12;

  page.drawText('ATTENDEE DETAILS', {
    x: leftX,
    y: cursorY,
    size: 9,
    font: fontBold,
    color: accent,
  });
  cursorY -= 16;

  const academicInfo = [
    input.attendee.department,
    input.attendee.year ? `Year ${input.attendee.year}` : null,
    input.attendee.section ? `Sec ${input.attendee.section}` : null,
  ]
    .filter(Boolean)
    .join(' · ');

  const attendeeRows: Array<[string, string]> = [
    ['Name', sanitizeText(input.attendee.name)],
    ['Email', sanitizeText(input.attendee.email)],
    ['Roll No.', sanitizeText(input.attendee.rollNumber)],
    ['Dept/Year', sanitizeText(academicInfo)],
    ['Role', isVolunteer ? 'Approved Volunteer' : 'Registered Participant'],
  ];

  for (const [label, value] of attendeeRows) {
    page.drawText(`${label}:`, {
      x: leftX,
      y: cursorY,
      size: 9.5,
      font: fontBold,
      color: muted,
    });
    page.drawText(sanitizeText(value).slice(0, 42), {
      x: leftX + 70,
      y: cursorY,
      size: 9.5,
      font: fontRegular,
      color: dark,
    });
    cursorY -= 15;
  }

  // Right column: QR Code box
  const qrBoxX = 395;
  const qrBoxY = 72;
  const qrBoxW = 162;
  const qrBoxH = 236;

  page.drawRectangle({
    x: qrBoxX,
    y: qrBoxY,
    width: qrBoxW,
    height: qrBoxH,
    color: cardBg,
    borderColor: border,
    borderWidth: 1,
  });

  // Ensure we have a PNG data URL for embedding
  let qrDataUrl = input.qrCodeUrl;
  if (!qrDataUrl || !qrDataUrl.startsWith('data:image/png;base64,')) {
    qrDataUrl = await generateQRCode(input.passCode);
  }
  const base64Data = qrDataUrl.split(',')[1];
  const qrBytes = Buffer.from(base64Data, 'base64');
  const qrImage = await pdfDoc.embedPng(qrBytes);

  page.drawImage(qrImage, {
    x: qrBoxX + 16,
    y: qrBoxY + 76,
    width: 130,
    height: 130,
  });

  page.drawText('PASS CODE', {
    x: qrBoxX + 48,
    y: qrBoxY + 56,
    size: 8.5,
    font: fontBold,
    color: muted,
  });

  page.drawText(sanitizeText(input.passCode), {
    x: qrBoxX + 14,
    y: qrBoxY + 40,
    size: 9,
    font: fontBold,
    color: dark,
  });

  page.drawText('Valid for single attendee entry', {
    x: qrBoxX + 20,
    y: qrBoxY + 18,
    size: 8,
    font: fontRegular,
    color: muted,
  });

  // Footer
  page.drawText(`Issued on ${formatDateTime(input.createdAt)} · CampusConnect`, {
    x: leftX,
    y: 34,
    size: 8.5,
    font: fontRegular,
    color: muted,
  });

  return pdfDoc.save();
}
