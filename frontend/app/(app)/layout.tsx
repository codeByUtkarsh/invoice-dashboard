"use client";
import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { useEffect, useState, type ReactNode } from "react";
import { clearSession, getSession, type Session } from "@/lib/api";

const links = [["/", "Overview"], ["/invoices", "Invoices"], ["/audit", "Audit log"]];

export default function AppLayout({ children }: { children: ReactNode }) {
  const router = useRouter();
  const path = usePathname();
  const [session, setSession] = useState<Session | null>(null);

  useEffect(() => {
    const s = getSession();
    if (s) setSession(s);
    else router.replace("/login");
  }, [router]);

  if (!session) return null;
  return (
    <>
      <header className="border-b border-slate-200 bg-white">
        <nav className="mx-auto flex max-w-5xl flex-wrap items-center gap-1 px-4 py-3">
          <strong className="mr-4 text-sm">Invoice Dashboard</strong>
          {links.map(([href, name]) => (
            <Link key={href} href={href}
              className={`rounded-lg px-3 py-1.5 text-sm ${(href === "/" ? path === "/" : path.startsWith(href)) ? "bg-slate-100 font-medium" : "text-slate-600 hover:bg-slate-50"}`}>
              {name}
            </Link>
          ))}
          <span className="ml-auto text-sm text-slate-500">{session.username} ({session.role.toLowerCase()})</span>
          <button className="btn-quiet ml-2" onClick={() => { clearSession(); router.push("/login"); }}>Sign out</button>
        </nav>
      </header>
      <main className="mx-auto max-w-5xl space-y-5 px-4 py-6">{children}</main>
    </>
  );
}
