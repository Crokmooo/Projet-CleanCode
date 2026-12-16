import type { ReactNode } from "react";
import { deviationPercentage, type Evaluation } from "@/domain/evaluation";
import { comparisonSymbol, withUnit } from "@/domain/metric";
import { ConformityBadge } from "./ConformityBadge";

export function EvaluationSummary({ evaluation, unit }: { evaluation: Evaluation; unit: string }) {
  return (
    <dl className="grid grid-cols-2 gap-3 rounded-md bg-zinc-50 px-4 py-3.5 text-sm sm:grid-cols-4">
      <SummaryItem term="Mesure">{withUnit(evaluation.measuredValue, unit)}</SummaryItem>
      <SummaryItem term="Seuil">{`${comparisonSymbol(evaluation.comparison)} ${withUnit(evaluation.threshold, unit)}`}</SummaryItem>
      <SummaryItem term="Écart">{deviationPercentage(evaluation.deviationRate)}</SummaryItem>
      <SummaryItem term="Résultat">
        <ConformityBadge conformity={evaluation.conformity} />
      </SummaryItem>
    </dl>
  );
}

function SummaryItem({ term, children }: { term: string; children: ReactNode }) {
  return (
    <div>
      <dt className="text-xs text-zinc-500">{term}</dt>
      <dd className="font-medium">{children}</dd>
    </div>
  );
}
