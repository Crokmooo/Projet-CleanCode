"use client";

import { useId } from "react";
import { ErrorAlert } from "@/components/ErrorAlert";
import { Field } from "@/components/Field";
import { LevelBadge } from "@/components/LevelBadge";
import { Button } from "@/components/ui/Button";
import { inputClassName } from "@/components/ui/inputClassName";
import type { Card } from "@/domain/card";
import { comparisonSymbol, type Metric, withUnit } from "@/domain/metric";
import { ReviewDecision } from "./ReviewDecision";
import { ReviewResult } from "./ReviewResult";
import { useCardReview } from "./useCardReview";

interface CardReviewProps {
  card: Card;
  metric?: Metric;
}

export function CardReview({ card, metric }: CardReviewProps) {
  const headingId = useId();
  const review = useCardReview(card.id);
  const unit = metric?.unit ?? "";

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
        <LevelBadge level={review.outcome?.card.level ?? card.level} />
      </div>
      {review.outcome ? (
        <ReviewResult outcome={review.outcome} unit={unit} />
      ) : (
        <>
          <div className="flex flex-wrap items-end gap-2">
            <Field label="Mesure">
              {(id) => (
                <input
                  id={id}
                  type="number"
                  step="any"
                  value={review.measure}
                  onChange={(event) => review.changeMeasure(event.target.value)}
                  className={`w-48 ${inputClassName}`}
                />
              )}
            </Field>
            <Button onClick={review.evaluate} disabled={review.measure === ""}>
              Évaluer
            </Button>
          </div>
          {review.evaluation && (
            <ReviewDecision evaluation={review.evaluation} unit={unit} onValidate={review.validate} onForceConformity={review.forceConformity} />
          )}
        </>
      )}
      <ErrorAlert message={review.error} />
    </article>
  );
}
