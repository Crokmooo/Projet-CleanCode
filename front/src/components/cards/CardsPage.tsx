"use client";

import { useEffect, useId, useState } from "react";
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
  const formHeadingId = useId();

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
    <div className="flex flex-col gap-7">
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="text-[28px] font-semibold tracking-tight">Fiches de revue</h1>
          <p className="mt-1.5 text-sm text-zinc-500">Chaque fiche associe un module, une métrique et un seuil.</p>
        </div>
        <TagFilter onFilter={setTags} />
      </div>
      <ErrorAlert message={error} />
      <CardTable cards={cards} metrics={metrics} />
      <section aria-labelledby={formHeadingId} className="flex flex-col gap-5 rounded-lg border border-zinc-200 p-6">
        <div>
          <h2 id={formHeadingId} className="text-lg font-semibold">
            Nouvelle fiche
          </h2>
          <p className="mt-1 text-sm text-zinc-500">Elle démarre au niveau 1 et sera proposée à la prochaine session.</p>
        </div>
        <CardForm metrics={metrics} onCreated={() => setReloadCount((count) => count + 1)} />
      </section>
    </div>
  );
}
