import { useState } from "react";
import { useCardGateway } from "@/components/CardGatewayProvider";
import { errorMessageOf } from "@/components/errorMessageOf";
import type { Evaluation } from "@/domain/evaluation";
import type { ReviewOutcome } from "@/domain/review";

export function useCardReview(cardId: string) {
  const gateway = useCardGateway();
  const [measure, setMeasure] = useState("");
  const [evaluation, setEvaluation] = useState<Evaluation | null>(null);
  const [outcome, setOutcome] = useState<ReviewOutcome | null>(null);
  const [error, setError] = useState<string | null>(null);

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

  const evaluate = () => run(async () => setEvaluation(await gateway.evaluateMeasure(cardId, Number(measure))));

  const submit = (forceConformity: boolean) =>
    run(async () => setOutcome(await gateway.submitReview(cardId, { measuredValue: Number(measure), forceConformity })));

  return {
    measure,
    changeMeasure,
    evaluation,
    outcome,
    error,
    evaluate,
    validate: () => submit(false),
    forceConformity: () => submit(true),
  };
}
