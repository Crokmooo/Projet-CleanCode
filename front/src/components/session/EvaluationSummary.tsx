import { conformityLabel, deviationPercentage, type Evaluation } from "@/domain/evaluation";
import { comparisonSymbol, withUnit } from "@/domain/metric";

export function EvaluationSummary({ evaluation, unit }: { evaluation: Evaluation; unit: string }) {
  return (
    <dl className="grid grid-cols-[auto_1fr] gap-x-4">
      <dt>Mesure</dt>
      <dd>{withUnit(evaluation.measuredValue, unit)}</dd>
      <dt>Seuil</dt>
      <dd>{`${comparisonSymbol(evaluation.comparison)} ${withUnit(evaluation.threshold, unit)}`}</dd>
      <dt>Écart</dt>
      <dd>{deviationPercentage(evaluation.deviationRate)}</dd>
      <dt>Résultat</dt>
      <dd>{conformityLabel(evaluation.conformity)}</dd>
    </dl>
  );
}
