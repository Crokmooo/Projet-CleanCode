export type Level = "LEVEL_1" | "LEVEL_2" | "LEVEL_3" | "LEVEL_4" | "LEVEL_5" | "LEVEL_6" | "STABILIZED";

export function levelLabel(level: Level): string {
  return level === "STABILIZED" ? "Stabilisée" : `Niveau ${level.replace("LEVEL_", "")}`;
}
