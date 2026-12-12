/**
 * Downloads the PDF ticket for a given E-Pass ID and triggers browser file save.
 */
export async function downloadTicketPdf(epassId: string, passCode?: string): Promise<void> {
  const response = await fetch(`/api/epass/${epassId}/pdf`, {
    method: 'GET',
    cache: 'no-store',
  });

  if (!response.ok) {
    const err = await response.json().catch(() => ({}));
    throw new Error(err.message || 'Failed to download ticket PDF');
  }

  const blob = await response.blob();
  const url = window.URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = `CampusConnect-Ticket-${passCode || epassId}.pdf`;
  document.body.appendChild(link);
  link.click();
  link.remove();
  window.URL.revokeObjectURL(url);
}
