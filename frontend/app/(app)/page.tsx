"use client";
import { RevenueChart } from "@/components/RevenueChart";
import { ErrorNote, Loading } from "@/components/ui";
import { money } from "@/lib/api";
import { useApi } from "@/lib/useApi";

type Overview = {
  totals: { paid: number; pending: number; overdue: number };
  months: { month: string; revenue: number }[];
};

export default function OverviewPage() {
  const { data, error } = useApi<Overview>("/overview");
  if (error) return <ErrorNote message={error} />;
  if (!data) return <Loading />;
  const tiles: [string, number, string][] = [
    ["Paid", data.totals.paid, "All time"],
    ["Pending", data.totals.pending, "Not yet due"],
    ["Overdue", data.totals.overdue, "Past the due date"],
  ];
  return (
    <>
      <h1 className="text-xl font-semibold">Overview</h1>
      <div className="grid gap-4 sm:grid-cols-3">
        {tiles.map(([name, value, note]) => (
          <div key={name} className="card">
            <p className="text-sm text-slate-500">{name}</p>
            <p className="mt-1 text-2xl font-semibold">{money(value)}</p>
            <p className="text-xs text-slate-500">{note}</p>
          </div>
        ))}
      </div>
      <RevenueChart months={data.months} />
    </>
  );
}
