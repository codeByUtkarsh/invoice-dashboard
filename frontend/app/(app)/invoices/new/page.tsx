"use client";
import { InvoiceForm } from "@/components/InvoiceForm";

export default function NewInvoicePage() {
  return (
    <>
      <h1 className="text-xl font-semibold">New invoice</h1>
      <InvoiceForm />
    </>
  );
}
