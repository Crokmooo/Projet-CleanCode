"use client";

import type { ReactNode } from "react";
import { HttpCardGateway } from "@/adapters/HttpCardGateway";
import { CardGatewayProvider } from "@/components/CardGatewayProvider";

const gateway = new HttpCardGateway(process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080");

export function AppProviders({ children }: { children: ReactNode }) {
  return <CardGatewayProvider gateway={gateway}>{children}</CardGatewayProvider>;
}
