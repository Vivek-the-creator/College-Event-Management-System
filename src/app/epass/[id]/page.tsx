'use client';

import { useEffect, useState } from 'react';
import { useParams, useRouter } from 'next/navigation';
import { toast } from 'sonner';
import { useSession } from '@/lib/auth-client';
import { downloadTicketPdf } from '@/lib/download-ticket';
import { Loader2, Download, Printer } from 'lucide-react';

interface EPass {
  id: string;
  passCode: string;
  roleType: 'PARTICIPANT' | 'VOLUNTEER' | string;
  downloadCount: number;
  qrCodeUrl: string;
  event?: {
    title: string;
    category?: string;
    venue: string;
    startDate: string;
    endDate: string;
    organizerName?: string;
  };
  student?: {
    name: string;
    email?: string;
    department?: string | null;
    rollNumber?: string | null;
    year?: number | null;
    section?: string | null;
  };
}

export default function EPassPage() {
  const params = useParams<{ id: string }>();
  const router = useRouter();
  const { data: session } = useSession();
  const [epass, setEpass] = useState<EPass | null>(null);
  const [loading, setLoading] = useState(true);
  const [downloading, setDownloading] = useState(false);

  useEffect(() => {
    if (!session) {
      router.push('/login');
      return;
    }

    if (!params.id) return;

    fetch(`/api/epass/${params.id}`)
      .then((r) => r.json())
      .then((data) => {
        setEpass(data.epass ?? null);
        setLoading(false);
      })
      .catch(() => {
        toast.error('Failed to load e-pass');
        setLoading(false);
      });
  }, [session, params.id, router]);

  async function handleDownload() {
    if (!epass) return;
    setDownloading(true);
    try {
      await downloadTicketPdf(epass.id, epass.passCode);
      setEpass((prev) => (prev ? { ...prev, downloadCount: prev.downloadCount + 1 } : prev));
      toast.success('Ticket PDF downloaded!');
    } catch (error) {
      toast.error(error instanceof Error ? error.message : 'Failed to download PDF');
    } finally {
      setDownloading(false);
    }
  }

  function handlePrint() {
    window.print();
  }

  if (loading) {
    return (
      <div className="flex h-full items-center justify-center p-8">
        <div className="flex flex-col items-center gap-3">
          <Loader2 className="h-8 w-8 animate-spin text-blue-400" />
          <p className="text-sm text-slate-500">Loading e-pass...</p>
        </div>
      </div>
    );
  }

  if (!epass) {
    return (
      <div className="flex h-full items-center justify-center p-8">
        <p className="text-slate-500">E-Pass not found</p>
      </div>
    );
  }

  const isVolunteer = epass.roleType === 'VOLUNTEER';

  return (
    <div className="animate-fade-in p-8">
      <div className="mb-8">
        <h1 className="text-2xl font-bold text-white">Digital Event Ticket</h1>
        <p className="mt-1 text-sm text-slate-500">
          Present this pass at the venue. You can download the PDF as many times as needed.
        </p>
      </div>

      <div className="flex justify-center">
        <div className="w-full max-w-md rounded-2xl border border-white/5 bg-slate-900/50 p-6 print:border-none print:bg-white print:text-black">
          <div className="mb-6 text-center">
            <span
              className={`inline-block rounded-full px-3 py-1 text-xs font-semibold mb-2 ${
                isVolunteer
                  ? 'bg-purple-500/20 text-purple-300'
                  : 'bg-blue-500/20 text-blue-300'
              }`}
            >
              {isVolunteer ? 'VOLUNTEER PASS' : 'PARTICIPANT PASS'}
            </span>
            <h2 className="text-xl font-bold text-white print:text-black">{epass.event?.title}</h2>
            {epass.event?.category && (
              <p className="text-xs text-slate-400 print:text-gray-600 mt-0.5">{epass.event.category}</p>
            )}
          </div>

          <div className="mb-6 flex justify-center">
            <img src={epass.qrCodeUrl} alt="QR Code" className="h-48 w-48 rounded-lg bg-white p-2" />
          </div>

          <div className="space-y-3 border-t border-white/5 pt-4 text-sm">
            <div className="flex justify-between">
              <span className="text-slate-400 print:text-gray-600">Pass Code</span>
              <span className="font-mono font-medium text-white print:text-black">{epass.passCode}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-slate-400 print:text-gray-600">Role</span>
              <span className="font-medium text-white print:text-black">
                {isVolunteer ? 'Approved Volunteer' : 'Registered Participant'}
              </span>
            </div>
            {epass.student && (
              <>
                <div className="flex justify-between">
                  <span className="text-slate-400 print:text-gray-600">Name</span>
                  <span className="text-white print:text-black">{epass.student.name}</span>
                </div>
                {epass.student.email && (
                  <div className="flex justify-between">
                    <span className="text-slate-400 print:text-gray-600">Email</span>
                    <span className="text-white print:text-black">{epass.student.email}</span>
                  </div>
                )}
                {epass.student.rollNumber && (
                  <div className="flex justify-between">
                    <span className="text-slate-400 print:text-gray-600">Roll Number</span>
                    <span className="text-white print:text-black">{epass.student.rollNumber}</span>
                  </div>
                )}
                {epass.student.department && (
                  <div className="flex justify-between">
                    <span className="text-slate-400 print:text-gray-600">Department</span>
                    <span className="text-white print:text-black">
                      {epass.student.department}
                      {epass.student.year ? ` · Year ${epass.student.year}` : ''}
                      {epass.student.section ? ` (${epass.student.section})` : ''}
                    </span>
                  </div>
                )}
              </>
            )}
            {epass.event && (
              <>
                <div className="flex justify-between">
                  <span className="text-slate-400 print:text-gray-600">Venue</span>
                  <span className="text-white print:text-black">{epass.event.venue}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-400 print:text-gray-600">Starts</span>
                  <span className="text-white print:text-black">
                    {new Date(epass.event.startDate).toLocaleString()}
                  </span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-400 print:text-gray-600">Ends</span>
                  <span className="text-white print:text-black">
                    {new Date(epass.event.endDate).toLocaleString()}
                  </span>
                </div>
              </>
            )}
            <div className="flex justify-between">
              <span className="text-slate-400 print:text-gray-600">Downloads</span>
              <span className="text-white print:text-black">{epass.downloadCount}</span>
            </div>
          </div>

          <div className="mt-6 flex gap-3 print:hidden">
            <button
              onClick={handleDownload}
              disabled={downloading}
              className="flex flex-1 items-center justify-center gap-2 rounded-xl border border-white/10 bg-white/5 py-2.5 text-sm text-slate-300 hover:bg-white/10 disabled:opacity-60"
            >
              {downloading ? <Loader2 className="h-4 w-4 animate-spin" /> : <Download className="h-4 w-4" />}
              {downloading ? 'Generating PDF...' : 'Download PDF'}
            </button>
            <button
              onClick={handlePrint}
              className="flex flex-1 items-center justify-center gap-2 rounded-xl bg-gradient-to-r from-blue-500 to-cyan-500 py-2.5 text-sm font-semibold text-white"
            >
              <Printer className="h-4 w-4" />
              Print
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
