"use client";

import { createContext, use, type ReactNode } from "react";
import type { CardGateway } from "@/ports/CardGateway";

const CardGatewayContext = createContext<CardGateway | null>(null);

interface CardGatewayProviderProps {
  gateway: CardGateway;
  children: ReactNode;
}

export function CardGatewayProvider({ gateway, children }: CardGatewayProviderProps) {
  return <CardGatewayContext value={gateway}>{children}</CardGatewayContext>;
}

export function useCardGateway(): CardGateway {
  const gateway = use(CardGatewayContext);
  if (!gateway) {
    throw new Error("useCardGateway doit être appelé sous un CardGatewayProvider");
  }
  return gateway;
}
