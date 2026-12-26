export type Role = "ADMIN" | "VIEWER";
export type Session = { token: string; username: string; role: Role };
export type Invoice = {
  id: number; number: string; customer: string; amount: number;
  issueDate: string; dueDate: string; paidDate: string | null;
  status: "PENDING" | "PAID"; overdue: boolean; version: number;
};

const KEY = "session";

// sessionStorage keeps the demo simple. A production app should prefer an httpOnly cookie.
export function getSession(): Session | null {
  const raw = sessionStorage.getItem(KEY);
  return raw ? (JSON.parse(raw) as Session) : null;
}
export const saveSession = (s: Session) => sessionStorage.setItem(KEY, JSON.stringify(s));
export const clearSession = () => sessionStorage.removeItem(KEY);

export async function api<T>(path: string, init: RequestInit = {}): Promise<T> {
  const session = getSession();
  const res = await fetch(`/api${path}`, {
    ...init,
    headers: {
      "Content-Type": "application/json",
      ...(session && path !== "/auth/login" ? { Authorization: `Bearer ${session.token}` } : {}),
    },
  });
  if (res.status === 401 && path !== "/auth/login") {
    clearSession();
    window.location.assign("/login");
  }
  if (!res.ok) {
    const body = await res.json().catch(() => null);
    throw new Error(res.status === 401 ? "Wrong username or password" : body?.detail ?? "Something went wrong. Try again.");
  }
  return res.json() as Promise<T>;
}

export const money = (n: number) =>
  new Intl.NumberFormat("en-US", { style: "currency", currency: "USD" }).format(n);
