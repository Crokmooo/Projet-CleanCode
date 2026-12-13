import type { Card } from "@/domain/card";
import type { Evaluation } from "@/domain/evaluation";
import type { Metric } from "@/domain/metric";

export const METRICS: Metric[] = [
  { code: "TEST_COVERAGE", label: "Couverture de test", unit: "%", comparison: "AT_LEAST" },
  { code: "CYCLOMATIC_COMPLEXITY", label: "Complexité cyclomatique maximale", unit: "", comparison: "AT_MOST" },
  { code: "FUNCTION_LENGTH", label: "Longueur maximale d'une fonction", unit: "lignes", comparison: "AT_MOST" },
];

export function aCard(overrides: Partial<Card> = {}): Card {
  return {
    id: "card-1",
    module: "src/order/OrderService.ts",
    metric: "CYCLOMATIC_COMPLEXITY",
    threshold: 10,
    tags: [],
    level: "LEVEL_1",
    lastReviewDate: null,
    ...overrides,
  };
}

export function anEvaluation(overrides: Partial<Evaluation> = {}): Evaluation {
  return {
    measuredValue: 8,
    threshold: 10,
    comparison: "AT_MOST",
    deviationRate: 0,
    conformity: "CONFORM",
    ...overrides,
  };
}
