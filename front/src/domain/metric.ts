import { frenchNumber } from "./number";

export type MetricCode =
  | "TEST_COVERAGE"
  | "CYCLOMATIC_COMPLEXITY"
  | "FUNCTION_LENGTH"
  | "PARAMETER_COUNT"
  | "DUPLICATION_RATE";

export type Comparison = "AT_LEAST" | "AT_MOST";

export interface Metric {
  code: MetricCode;
  label: string;
  unit: string;
  comparison: Comparison;
}

const COMPARISON_SYMBOLS: Record<Comparison, string> = {
  AT_LEAST: "≥",
  AT_MOST: "≤",
};

export function comparisonSymbol(comparison: Comparison): string {
  return COMPARISON_SYMBOLS[comparison];
}

export function withUnit(value: number, unit: string): string {
  const formattedValue = frenchNumber(value);
  return unit ? `${formattedValue} ${unit}` : formattedValue;
}
