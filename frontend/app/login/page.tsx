"use client";
import { useRouter } from "next/navigation";
import { useEffect, useState, type FormEvent } from "react";
import { api, saveSession, type Session } from "@/lib/api";
import { ErrorNote } from "@/components/ui";

export default function LoginPage() {
  const router = useRouter();
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string>();
  const [busy, setBusy] = useState(false);
  const [slow, setSlow] = useState(false);

  // The hosted API sleeps when idle, so say why a first sign-in takes long.
  useEffect(() => {
    if (!busy) return;
    const timer = setTimeout(() => setSlow(true), 3000);
    return () => { clearTimeout(timer); setSlow(false); };
  }, [busy]);

  async function submit(e?: FormEvent, demo?: { username: string; password: string }) {
    e?.preventDefault();
    setBusy(true);
    setError(undefined);
    try {
      saveSession(await api<Session>("/auth/login", { method: "POST", body: JSON.stringify(demo ?? { username, password }) }));
      router.push("/");
    } catch (err) {
      setError((err as Error).message);
      setBusy(false);
    }
  }

  return (
    <main className="flex min-h-screen items-center justify-center p-4">
      <form onSubmit={submit} className="card w-full max-w-sm space-y-4">
        <div>
          <h1 className="text-lg font-semibold">Invoice Dashboard</h1>
          <p className="text-sm text-slate-500">Demo project with made-up data.</p>
        </div>
        <label className="block text-sm">Username
          <input className="field mt-1" autoComplete="username" required value={username} onChange={(e) => setUsername(e.target.value)} />
        </label>
        <label className="block text-sm">Password
          <input className="field mt-1" type="password" autoComplete="current-password" required value={password} onChange={(e) => setPassword(e.target.value)} />
        </label>
        <ErrorNote message={error} />
        <button className="btn w-full" disabled={busy}>Sign in</button>
        {/* The viewer account is read only and intentionally public. */}
        <button type="button" className="btn-quiet w-full" disabled={busy}
          onClick={() => submit(undefined, { username: "viewer", password: "viewer-demo" })}>
          Explore as demo viewer
        </button>
        <p role="status" className="text-center text-sm text-slate-500">
          {slow && "Starting the demo server. This can take about a minute."}
        </p>
      </form>
    </main>
  );
}
