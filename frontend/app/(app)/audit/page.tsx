"use client";
import { ErrorNote, Loading } from "@/components/ui";
import { useApi } from "@/lib/useApi";

type Entry = { id: number; invoiceNumber: string; action: string; changedBy: string; changedAt: string; details: string };

export default function AuditPage() {
  const { data, error } = useApi<Entry[]>("/audit");
  if (error) return <ErrorNote message={error} />;
  if (!data) return <Loading />;
  return (
    <>
      <h1 className="text-xl font-semibold">Audit log</h1>
      <p className="text-sm text-slate-500">The latest 50 changes.</p>
      <div className="card overflow-x-auto p-0">
        <table className="w-full">
          <thead className="border-b border-slate-200">
            <tr><th className="th">When</th><th className="th">Who</th><th className="th">Invoice</th><th className="th">Change</th></tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {data.map((e) => (
              <tr key={e.id}>
                <td className="td whitespace-nowrap">{new Date(e.changedAt).toLocaleString()}</td>
                <td className="td">{e.changedBy}</td>
                <td className="td whitespace-nowrap">{e.invoiceNumber}</td>
                <td className="td">{e.details}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}
