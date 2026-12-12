import { describe, expect, it } from "vitest";
import { conformityLabel, deviationPercentage } from "@/domain/evaluation";

describe("Évaluation", () => {
  it.each([
    ["CONFORM", "Conforme"],
    ["MINOR_DEVIATION", "Écart mineur"],
    ["MAJOR_DEVIATION", "Écart majeur"],
  ] as const)("affiche la conformité %s comme « %s »", (conformity, label) => {
    expect(conformityLabel(conformity)).toBe(label);
  });

  it.each([
    [0, "0 %"],
    [0.2, "20 %"],
    [0.3333, "33,3 %"],
  ])("affiche l'écart %d en pourcentage : %s", (rate, expected) => {
    expect(deviationPercentage(rate)).toBe(expected);
  });
});
