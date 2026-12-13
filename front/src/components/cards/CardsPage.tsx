"use client";

import { useEffect, useState } from "react";
import { ErrorAlert } from "@/components/ErrorAlert";
import { errorMessageOf } from "@/components/errorMessageOf";
import { useCardGateway } from "@/components/CardGatewayProvider";
import type { Card } from "@/domain/card";
import type { Metric } from "@/domain/metric";
import { CardForm } from "./CardForm";
import { CardTable } from "./CardTable";
import { TagFilter } from "./TagFilter";

export function CardsPage() {
  const gateway = useCardGateway();
  const [metrics, setMetrics] = useState<Metric[]>([]);
  const [cards, setCards] = useState<Card[]>([]);
  const [tags, setTags] = useState<string[]>([]);
  const [reloadCount, setReloadCount] = useState(0);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    gateway.listMetrics().then(setMetrics, (loadingError) => setError(errorMessageOf(loadingError)));
  }, [gateway]);

  useEffect(() => {
    let isCurrent = true;
    gateway.listCards(tags).then(
      (loadedCards) => isCurrent && setCards(loadedCards),
      (loadingError) => isCurrent && setError(errorMessageOf(loadingError)),
    );
    return () => {
      isCurrent = false;
    };
  }, [gateway, tags, reloadCount]);

  return (
    <section className="flex flex-col gap-6">
      <h1 className="text-2xl font-semibold">Fiches de revue</h1>
      <ErrorAlert message={error} />
      <TagFilter onFilter={setTags} />
      <CardTable cards={cards} metrics={metrics} />
      <h2 className="text-xl font-semibold">Nouvelle fiche</h2>
      <CardForm metrics={metrics} onCreated={() => setReloadCount((count) => count + 1)} />
    </section>
  );
}
