"use client";
import { useState } from "react";
import { money } from "@/lib/api";

type Month = { month: string; revenue: number };
const label = (m: string) => new Date(`${m}-01T00:00:00`).toLocaleString("en-US", { month: "short", year: "2-digit" });

/** One series, so no legend: the heading names it. */
export function RevenueChart({ months }: { months: Month[] }) {
  const [active, setActive] = useState<number | null>(null);
  const raw = Math.max(...months.map((m) => m.revenue), 1);
  const step = 10 ** Math.floor(Math.log10(raw));
  const top = Math.ceil(raw / step) * step;

  return (
    <div className="card">
      <h2 className="text-sm font-semibold">Revenue received per month</h2>
      <div className="mt-6 flex gap-3">
        <div className="flex h-56 flex-col justify-between text-right text-xs text-slate-500">
          <span>{money(top).replace(".00", "")}</span>
          <span>{money(top / 2).replace(".00", "")}</span>
          <span>$0</span>
        </div>
        <div className="flex-1">
          <div className="relative flex h-56 items-end border-b border-slate-300">
            <div className="absolute inset-x-0 top-0 border-t border-slate-100" />
            <div className="absolute inset-x-0 top-1/2 border-t border-slate-100" />
            {months.map((m, i) => (
              <div key={m.month} tabIndex={0} aria-label={`${label(m.month)}: ${money(m.revenue)}`}
                className="relative flex h-full flex-1 items-end justify-center"
                onMouseEnter={() => setActive(i)} onMouseLeave={() => setActive(null)}
                onFocus={() => setActive(i)} onBlur={() => setActive(null)}>
                <div className="w-6 rounded-t bg-[#2a78d6]" style={{ height: `${(m.revenue / top) * 100}%` }} />
                {active === i && (
                  <div className="absolute top-0 z-10 whitespace-nowrap rounded-md border border-slate-200 bg-white px-2 py-1 text-xs shadow">
                    {label(m.month)}: <strong>{money(m.revenue)}</strong>
                  </div>
                )}
              </div>
            ))}
          </div>
          <div className="mt-2 flex text-xs text-slate-500">
            {months.map((m) => <span key={m.month} className="flex-1 text-center">{label(m.month)}</span>)}
          </div>
        </div>
      </div>
      <details className="mt-4 text-sm">
        <summary className="cursor-pointer text-slate-500">Show as table</summary>
        <table className="mt-2"><tbody>
          {months.map((m) => (
            <tr key={m.month}><td className="pr-6">{label(m.month)}</td><td className="text-right tabular-nums">{money(m.revenue)}</td></tr>
          ))}
        </tbody></table>
      </details>
    </div>
  );
}
