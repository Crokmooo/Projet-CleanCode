"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";

const LINKS = [
  { href: "/cards", label: "Fiches" },
  { href: "/session", label: "Session de revue" },
];

export function MainNav() {
  const pathname = usePathname();
  return (
    <nav aria-label="Navigation principale" className="flex gap-1">
      {LINKS.map(({ href, label }) => {
        const isCurrent = pathname === href;
        return (
          <Link
            key={href}
            href={href}
            aria-current={isCurrent ? "page" : undefined}
            className={`rounded-md px-3 py-2 text-sm font-medium ${isCurrent ? "bg-zinc-100 text-zinc-950" : "text-zinc-500 hover:text-zinc-950"}`}
          >
            {label}
          </Link>
        );
      })}
    </nav>
  );
}
