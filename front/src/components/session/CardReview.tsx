"use client";

import { useId, useState } from "react";
import { ErrorAlert } from "@/components/ErrorAlert";
import { Field } from "@/components/Field";
import { errorMessageOf } from "@/components/errorMessageOf";
import { useCardGateway } from "@/components/CardGatewayProvider";
import type { Card } from "@/domain/card";
import type { Evaluation } from "@/domain/evaluation";
import { levelLabel } from "@/domain/level";
import { comparisonSymbol, type Metric, withUnit } from "@/domain/metric";
import type { ReviewOutcome } from "@/domain/review";
import { EvaluationSummary } from "./EvaluationSummary";

interface CardReviewProps {
  card: Card;
  metric?: Metric;
}

export function CardReview({ card, metric }: CardReviewProps) {
  const gateway = useCardGateway();
  const headingId = useId();
  const [measure, setMeasure] = useState("");
  const [evaluation, setEvaluation] = useState<Evaluation | null>(null);
  const [outcome, setOutcome] = useState<ReviewOutcome | null>(null);
  const [error, setError] = useState<string | null>(null);
  const unit = metric?.unit ?? "";

  function changeMeasure(value: string) {
    setMeasure(value);
    setEvaluation(null);
  }

  async function run(action: () => Promise<void>) {
    try {
      await action();
      setError(null);
    } catch (actionError) {
      setError(errorMessageOf(actionError));
    }
  }

  const evaluate = () => run(async () => setEvaluation(await gateway.evaluateMeasure(card.id, Number(measure))));

  const submit = (forceConformity: boolean) =>
    run(async () => setOutcome(await gateway.submitReview(card.id, { measuredValue: Number(measure), forceConformity })));

  return (
    <article aria-labelledby={headingId} className="flex flex-col gap-3 rounded border p-4">
      <h2 id={headingId} className="font-mono font-semibold">
        {card.module}
      </h2>
      <p>
        {metric?.label ?? card.metric} : {metric ? comparisonSymbol(metric.comparison) : ""} {withUnit(card.threshold, unit)}
        {" · "}
        {levelLabel(card.level)}
      </p>
      {outcome ? (
        <ReviewResult outcome={outcome} unit={unit} />
      ) : (
        <>
          <div className="flex items-end gap-2">
            <Field label="Mesure">
              {(id) => (
                <input
                  id={id}
                  type="number"
                  step="any"
                  value={measure}
                  onChange={(event) => changeMeasure(event.target.value)}
                  className="rounded border px-2 py-1"
                />
              )}
            </Field>
            <button type="button" onClick={evaluate} disabled={measure === ""} className="rounded border px-3 py-1">
              Évaluer
            </button>
          </div>
          {evaluation && (
            <>
              <EvaluationSummary evaluation={evaluation} unit={unit} />
              <div className="flex gap-2">
                <button type="button" onClick={() => submit(false)} className="rounded bg-blue-700 px-3 py-1 text-white">
                  Valider
                </button>
                {evaluation.conformity !== "CONFORM" && (
                  <button type="button" onClick={() => submit(true)} className="rounded border border-amber-600 px-3 py-1">
                    Forcer la conformité
                  </button>
                )}
              </div>
            </>
          )}
        </>
      )}
      <ErrorAlert message={error} />
    </article>
  );
}

function ReviewResult({ outcome, unit }: { outcome: ReviewOutcome; unit: string }) {
  return (
    <div role="status" className="flex flex-col gap-2">
      <EvaluationSummary evaluation={outcome.evaluation} unit={unit} />
      <p className="font-semibold">
        {`Revue enregistrée : ${levelLabel(outcome.previousLevel)} → ${levelLabel(outcome.card.level)}`}
        {outcome.waived && " (conformité forcée)"}
      </p>
    </div>
  );
}
