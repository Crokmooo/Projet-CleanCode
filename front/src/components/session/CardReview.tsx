"use client";

import { useId, useState } from "react";
import { ErrorAlert } from "@/components/ErrorAlert";
import { Field } from "@/components/Field";
import { errorMessageOf } from "@/components/errorMessageOf";
import { useCardGateway } from "@/components/CardGatewayProvider";
import { LevelBadge } from "@/components/LevelBadge";
import { Button } from "@/components/ui/Button";
import { inputClassName } from "@/components/ui/inputClassName";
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
    <article aria-labelledby={headingId} className="flex flex-col gap-4 rounded-lg border border-zinc-200 p-5">
      <div className="flex items-start justify-between gap-3">
        <div>
          <h2 id={headingId} className="font-mono text-[15px] font-medium">
            {card.module}
          </h2>
          <p className="mt-1 text-sm text-zinc-500">
            {metric?.label ?? card.metric} · {metric ? `${comparisonSymbol(metric.comparison)} ` : ""}
            {withUnit(card.threshold, unit)}
          </p>
        </div>
        <LevelBadge level={outcome?.card.level ?? card.level} />
      </div>
      {outcome ? (
        <ReviewResult outcome={outcome} unit={unit} />
      ) : (
        <>
          <div className="flex flex-wrap items-end gap-2">
            <Field label="Mesure">
              {(id) => (
                <input
                  id={id}
                  type="number"
                  step="any"
                  value={measure}
                  onChange={(event) => changeMeasure(event.target.value)}
                  className={`w-48 ${inputClassName}`}
                />
              )}
            </Field>
            <Button onClick={evaluate} disabled={measure === ""}>
              Évaluer
            </Button>
          </div>
          {evaluation && (
            <>
              <EvaluationSummary evaluation={evaluation} unit={unit} />
              <div className="flex flex-wrap justify-end gap-2">
                {evaluation.conformity !== "CONFORM" && <Button onClick={() => submit(true)}>Forcer la conformité</Button>}
                <Button variant="primary" onClick={() => submit(false)}>
                  Valider
                </Button>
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
    <div role="status" className="flex flex-col gap-3">
      <EvaluationSummary evaluation={outcome.evaluation} unit={unit} />
      <p className="flex items-center gap-2 text-sm font-medium">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#166534" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
          <path d="M20 6 9 17l-5-5" />
        </svg>
        {`Revue enregistrée : ${levelLabel(outcome.previousLevel)} → ${levelLabel(outcome.card.level)}`}
        {outcome.waived && " (conformité forcée)"}
      </p>
    </div>
  );
}
