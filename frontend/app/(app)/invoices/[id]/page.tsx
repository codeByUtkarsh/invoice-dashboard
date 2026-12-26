"use client";
import { useParams } from "next/navigation";
import { InvoiceForm } from "@/components/InvoiceForm";
import { ErrorNote, Loading } from "@/components/ui";
import type { Invoice } from "@/lib/api";
import { useApi } from "@/lib/useApi";

export default function InvoicePage() {
  const { id } = useParams<{ id: string }>();
  const { data, error } = useApi<Invoice>(`/invoices/${encodeURIComponent(id)}`);
  if (error) return <ErrorNote message={error} />;
  if (!data) return <Loading />;
  return (
    <>
      <h1 className="text-xl font-semibold">Invoice {data.number}</h1>
      <InvoiceForm invoice={data} />
    </>
  );
}
