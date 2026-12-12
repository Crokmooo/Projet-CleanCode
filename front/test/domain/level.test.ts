import { describe, expect, it } from "vitest";
import { levelLabel } from "@/domain/level";

describe("Niveau", () => {
  it.each([
    ["LEVEL_1", "Niveau 1"],
    ["LEVEL_6", "Niveau 6"],
    ["STABILIZED", "Stabilisée"],
  ] as const)("affiche %s comme « %s »", (level, label) => {
    expect(levelLabel(level)).toBe(label);
  });
});
