import type { Metadata } from "next";
import Link from "next/link";
import { AppProviders } from "./AppProviders";
import "./globals.css";

export const metadata: Metadata = {
  title: "Revue de code espacée",
  description: "Planification de revues de code par répétition espacée",
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html lang="fr">
      <body className="mx-auto max-w-5xl p-6">
        <nav aria-label="Navigation principale" className="mb-8 flex gap-6 border-b pb-3">
          <Link href="/cards" className="font-semibold text-blue-800 hover:underline">
            Fiches
          </Link>
          <Link href="/session" className="font-semibold text-blue-800 hover:underline">
            Session de revue
          </Link>
        </nav>
        <AppProviders>{children}</AppProviders>
      </body>
    </html>
  );
}
