import { frenchNumber } from "./number";
import type { Comparison } from "./metric";

export type Conformity = "CONFORM" | "MINOR_DEVIATION" | "MAJOR_DEVIATION";

export interface Evaluation {
  measuredValue: number;
  threshold: number;
  comparison: Comparison;
  deviationRate: number;
  conformity: Conformity;
}

const CONFORMITY_LABELS: Record<Conformity, string> = {
  CONFORM: "Conforme",
  MINOR_DEVIATION: "Écart mineur",
  MAJOR_DEVIATION: "Écart majeur",
};

export function conformityLabel(conformity: Conformity): string {
  return CONFORMITY_LABELS[conformity];
}

export function deviationPercentage(deviationRate: number): string {
  return `${frenchNumber(Math.round(deviationRate * 1000) / 10)} %`;
}
