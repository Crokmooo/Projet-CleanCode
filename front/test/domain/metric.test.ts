import { describe, expect, it } from "vitest";
import { comparisonSymbol, withUnit } from "@/domain/metric";

describe("Métrique", () => {
  it.each([
    ["AT_LEAST", "≥"],
    ["AT_MOST", "≤"],
  ] as const)("affiche le sens %s avec le symbole %s", (comparison, symbol) => {
    expect(comparisonSymbol(comparison)).toBe(symbol);
  });

  it.each([
    [80, "%", "80 %"],
    [30, "lignes", "30 lignes"],
    [10, "", "10"],
    [80.5, "%", "80,5 %"],
  ])("affiche %d avec l'unité « %s » : %s", (value, unit, expected) => {
    expect(withUnit(value, unit)).toBe(expected);
  });
});
