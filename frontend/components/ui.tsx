import type { Invoice } from "@/lib/api";

export function StatusBadge({ invoice }: { invoice: Invoice }) {
  const [label, icon, style] = invoice.status === "PAID"
    ? ["Paid", "✓", "bg-emerald-50 text-emerald-800"]
    : invoice.overdue
      ? ["Overdue", "!", "bg-red-50 text-red-800"]
      : ["Pending", "○", "bg-amber-50 text-amber-800"];
  return (
    <span className={`inline-flex items-center gap-1.5 rounded-full px-2.5 py-1 text-xs font-medium ${style}`}>
      <span aria-hidden>{icon}</span>{label}
    </span>
  );
}

export const ErrorNote = ({ message }: { message?: string }) =>
  message ? <p role="alert" className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-800">{message}</p> : null;

export const Loading = () => <p className="text-sm text-slate-500">Loading…</p>;
