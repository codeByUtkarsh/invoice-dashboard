"use client";
import { useRouter } from "next/navigation";
import { useState, type FormEvent } from "react";
import { api, getSession, type Invoice } from "@/lib/api";
import { ErrorNote } from "./ui";

// Local calendar date: toISOString() would give the UTC day, which is wrong east of Greenwich after midnight.
const day = (offset: number) => {
  const d = new Date();
  d.setDate(d.getDate() + offset);
  return [d.getFullYear(), d.getMonth() + 1, d.getDate()].map((n) => String(n).padStart(2, "0")).join("-");
};

export function InvoiceForm({ invoice }: { invoice?: Invoice }) {
  const router = useRouter();
  const [error, setError] = useState<string>();
  const [saving, setSaving] = useState(false);
  const readOnly = getSession()?.role !== "ADMIN";

  async function submit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    const data = Object.fromEntries(new FormData(e.currentTarget));
    setSaving(true);
    setError(undefined);
    try {
      await api(invoice ? `/invoices/${invoice.id}` : "/invoices", {
        method: invoice ? "PUT" : "POST",
        body: JSON.stringify({ ...data, version: invoice?.version ?? null }),
      });
      router.push("/invoices");
    } catch (err) {
      setError((err as Error).message);
      setSaving(false);
    }
  }

  return (
    <form onSubmit={submit} className="card grid max-w-2xl gap-4 sm:grid-cols-2">
      {readOnly && <p className="text-sm text-slate-500 sm:col-span-2">You are signed in as a viewer, so this is read only.</p>}
      <fieldset disabled={readOnly} className="contents">
        <label className="text-sm">Invoice number
          <input name="number" className="field mt-1" required maxLength={20} defaultValue={invoice?.number} />
        </label>
        <label className="text-sm">Customer
          <input name="customer" className="field mt-1" required maxLength={100} defaultValue={invoice?.customer} />
        </label>
        <label className="text-sm">Amount (USD)
          <input name="amount" type="number" step="0.01" min="0.01" className="field mt-1" required defaultValue={invoice?.amount} />
        </label>
        <label className="text-sm">Status
          <select name="status" className="field mt-1" defaultValue={invoice?.status ?? "PENDING"}>
            <option value="PENDING">Pending</option>
            <option value="PAID">Paid</option>
          </select>
        </label>
        <label className="text-sm">Issue date
          <input name="issueDate" type="date" className="field mt-1" required defaultValue={invoice?.issueDate ?? day(0)} />
        </label>
        <label className="text-sm">Due date
          <input name="dueDate" type="date" className="field mt-1" required defaultValue={invoice?.dueDate ?? day(30)} />
        </label>
      </fieldset>
      <div className="space-y-3 sm:col-span-2">
        <ErrorNote message={error} />
        <div className="flex gap-2">
          {!readOnly && <button className="btn" disabled={saving}>{saving ? "Saving…" : "Save invoice"}</button>}
          <button type="button" className="btn-quiet" onClick={() => router.push("/invoices")}>{readOnly ? "Back" : "Cancel"}</button>
        </div>
      </div>
    </form>
  );
}
