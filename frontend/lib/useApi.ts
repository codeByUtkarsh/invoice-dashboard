"use client";
import { useEffect, useState } from "react";
import { api } from "./api";

export function useApi<T>(path: string) {
  const [state, setState] = useState<{ data?: T; error?: string }>({});
  useEffect(() => {
    let current = true; // ignore responses that arrive after the path changed
    api<T>(path)
      .then((data) => current && setState({ data }))
      .catch((e: Error) => current && setState({ error: e.message }));
    return () => { current = false; };
  }, [path]);
  return state;
}
