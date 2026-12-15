import type { Metadata } from "next";
import { MainNav } from "@/components/MainNav";
import { AppProviders } from "./AppProviders";
import "./globals.css";

export const metadata: Metadata = {
  title: "Revue de code espacée",
  description: "Planification de revues de code par répétition espacée",
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html lang="fr">
      <body className="bg-white text-zinc-950 antialiased">
        <header className="border-b border-zinc-200">
          <div className="mx-auto flex h-15 max-w-5xl flex-wrap items-center gap-8 px-6">
            <span className="flex items-center gap-2.5 text-[15px] font-semibold">
              <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                <path d="M21 12a9 9 0 1 1-3-6.7" />
                <path d="M21 4v5h-5" />
              </svg>
              Revue espacée
            </span>
            <MainNav />
          </div>
        </header>
        <main className="mx-auto max-w-5xl px-6 py-10">
          <AppProviders>{children}</AppProviders>
        </main>
      </body>
    </html>
  );
}
