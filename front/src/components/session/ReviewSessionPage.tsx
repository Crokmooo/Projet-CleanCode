"use client";

import { useEffect, useState } from "react";
import { ErrorAlert } from "@/components/ErrorAlert";
import { errorMessageOf } from "@/components/errorMessageOf";
import { useCardGateway } from "@/components/CardGatewayProvider";
import { Button } from "@/components/ui/Button";
import { frenchDate } from "@/domain/date";
import type { Metric } from "@/domain/metric";
import type { ReviewSession } from "@/domain/review";
import { CardReview } from "./CardReview";

export function ReviewSessionPage() {
  const gateway = useCardGateway();
  const [metrics, setMetrics] = useState<Metric[]>([]);
  const [session, setSession] = useState<ReviewSession | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    gateway.listMetrics().then(setMetrics, (loadingError) => setError(errorMessageOf(loadingError)));
  }, [gateway]);

  async function startSession() {
    try {
      setSession(await gateway.startReviewSession());
      setError(null);
    } catch (startError) {
      setError(errorMessageOf(startError));
    }
  }

  return (
    <div className="mx-auto flex max-w-3xl flex-col gap-5">
      <div>
        <h1 className="text-[28px] font-semibold tracking-tight">Session de revue</h1>
        {session && <p className="mt-1.5 text-sm text-zinc-500">{`Session du ${frenchDate(session.date)}`}</p>}
      </div>
      <ErrorAlert message={error} />
      {session ? (
        <>
          {session.cards.length === 0 && (
            <p className="rounded-lg border border-dashed border-zinc-300 px-6 py-10 text-center text-sm text-zinc-500">
              Aucune fiche à revoir aujourd&apos;hui.
            </p>
          )}
          {session.cards.map((card) => (
            <CardReview key={card.id} card={card} metric={metrics.find((metric) => metric.code === card.metric)} />
          ))}
        </>
      ) : (
        <div className="flex flex-col items-start gap-4 rounded-lg border border-zinc-200 p-6">
          <p className="text-sm text-zinc-500">Les fiches à revoir aujourd&apos;hui s&apos;afficheront ici.</p>
          <Button variant="primary" onClick={startSession}>
            Démarrer la session du jour
          </Button>
        </div>
      )}
    </div>
  );
}
