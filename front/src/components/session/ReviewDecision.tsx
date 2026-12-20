import { Button } from "@/components/ui/Button";
import type { Evaluation } from "@/domain/evaluation";
import { EvaluationSummary } from "./EvaluationSummary";

interface ReviewDecisionProps {
  evaluation: Evaluation;
  unit: string;
  onValidate: () => void;
  onForceConformity: () => void;
}

export function ReviewDecision({ evaluation, unit, onValidate, onForceConformity }: ReviewDecisionProps) {
  return (
    <>
      <EvaluationSummary evaluation={evaluation} unit={unit} />
      <div className="flex flex-wrap justify-end gap-2">
        {evaluation.conformity !== "CONFORM" && <Button onClick={onForceConformity}>Forcer la conformité</Button>}
        <Button variant="primary" onClick={onValidate}>
          Valider
        </Button>
      </div>
    </>
  );
}
