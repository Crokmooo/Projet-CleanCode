import type { Metadata } from "next";
import { AppProviders } from "./AppProviders";
import "./globals.css";

export const metadata: Metadata = {
  title: "Revue de code espacée",
  description: "Planification de revues de code par répétition espacée",
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html lang="fr">
      <body>
        <AppProviders>{children}</AppProviders>
      </body>
    </html>
  );
}
