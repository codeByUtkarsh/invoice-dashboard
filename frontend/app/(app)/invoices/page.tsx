"use client";
import Link from "next/link";
import { useEffect, useState } from "react";
import { ErrorNote, Loading, StatusBadge } from "@/components/ui";
import { getSession, money, type Invoice } from "@/lib/api";
import { useApi } from "@/lib/useApi";

type Result = { items: Invoice[]; page: number; totalPages: number; total: number };

export default function InvoicesPage() {
  const [text, setText] = useState("");
  const [q, setQ] = useState("");
  const [status, setStatus] = useState("");
  const [page, setPage] = useState(0);
  const { data, error } = useApi<Result>(`/invoices?q=${encodeURIComponent(q)}&status=${status}&page=${page}`);

  // Wait for a pause in typing before searching.
  useEffect(() => {
    if (text === q) return;
    const timer = setTimeout(() => { setQ(text); setPage(0); }, 300);
    return () => clearTimeout(timer);
  }, [text, q]);

  return (
    <>
      <div className="flex items-center justify-between">
        <h1 className="text-xl font-semibold">Invoices</h1>
        {getSession()?.role === "ADMIN" && <Link className="btn" href="/invoices/new">New invoice</Link>}
      </div>
      <div className="flex flex-wrap gap-2">
        <input aria-label="Search invoices" placeholder="Search customer or number" className="field max-w-xs"
          value={text} onChange={(e) => setText(e.target.value)} />
        <select aria-label="Filter by status" className="field w-44" value={status}
          onChange={(e) => { setStatus(e.target.value); setPage(0); }}>
          <option value="">All statuses</option>
          <option value="PAID">Paid</option>
          <option value="PENDING">Pending</option>
          <option value="OVERDUE">Overdue</option>
        </select>
      </div>
      <ErrorNote message={error} />
      {!data ? !error && <Loading /> : (
        <>
          <div className="card overflow-x-auto p-0">
            <table className="w-full">
              <thead className="border-b border-slate-200">
                <tr><th className="th">Number</th><th className="th">Customer</th><th className="th">Issued</th>
                  <th className="th">Due</th><th className="th text-right">Amount</th><th className="th">Status</th></tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {data.items.map((i) => (
                  <tr key={i.id} className="hover:bg-slate-50">
                    <td className="td"><Link className="font-medium underline-offset-2 hover:underline" href={`/invoices/${i.id}`}>{i.number}</Link></td>
                    <td className="td">{i.customer}</td>
                    <td className="td whitespace-nowrap">{i.issueDate}</td>
                    <td className="td whitespace-nowrap">{i.dueDate}</td>
                    <td className="td text-right tabular-nums">{money(i.amount)}</td>
                    <td className="td"><StatusBadge invoice={i} /></td>
                  </tr>
                ))}
                {data.items.length === 0 && <tr><td className="td text-slate-500" colSpan={6}>No invoices match.</td></tr>}
              </tbody>
            </table>
          </div>
          <div className="flex items-center justify-between text-sm text-slate-500">
            <span>{data.total} invoices</span>
            <div className="flex items-center gap-2">
              <button className="btn-quiet" disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</button>
              <span>Page {data.totalPages === 0 ? 0 : data.page + 1} of {data.totalPages}</span>
              <button className="btn-quiet" disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>Next</button>
            </div>
          </div>
        </>
      )}
    </>
  );
}
