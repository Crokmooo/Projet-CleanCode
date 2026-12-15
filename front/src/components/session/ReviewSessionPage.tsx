"use client";

import { useEffect, useState } from "react";
import { ErrorAlert } from "@/components/ErrorAlert";
import { errorMessageOf } from "@/components/errorMessageOf";
import { useCardGateway } from "@/components/CardGatewayProvider";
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
    <section className="flex flex-col gap-6">
      <h1 className="text-2xl font-semibold">Session de revue</h1>
      <ErrorAlert message={error} />
      {session ? (
        <>
          <p>{`Session du ${frenchDate(session.date)}`}</p>
          {session.cards.length === 0 && <p>Aucune fiche à revoir aujourd&apos;hui.</p>}
          {session.cards.map((card) => (
            <CardReview key={card.id} card={card} metric={metrics.find((metric) => metric.code === card.metric)} />
          ))}
        </>
      ) : (
        <button type="button" onClick={startSession} className="self-start rounded bg-blue-700 px-4 py-2 text-white">
          Démarrer la session du jour
        </button>
      )}
    </section>
  );
}
