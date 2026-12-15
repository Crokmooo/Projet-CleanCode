import { Badge } from "@/components/ui/Badge";
import { type Level, levelLabel } from "@/domain/level";

export function LevelBadge({ level }: { level: Level }) {
  return <Badge tone={level === "STABILIZED" ? "success" : "neutral"}>{levelLabel(level)}</Badge>;
}
