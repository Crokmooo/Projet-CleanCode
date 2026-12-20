import { levelLabel } from "@/domain/level";
import type { ReviewOutcome } from "@/domain/review";
import { EvaluationSummary } from "./EvaluationSummary";

export function ReviewResult({ outcome, unit }: { outcome: ReviewOutcome; unit: string }) {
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
