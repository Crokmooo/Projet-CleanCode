import { Badge, type BadgeTone } from "@/components/ui/Badge";
import { type Conformity, conformityLabel } from "@/domain/evaluation";

const CONFORMITY_TONES: Record<Conformity, BadgeTone> = {
  CONFORM: "success",
  MINOR_DEVIATION: "warning",
  MAJOR_DEVIATION: "danger",
};

export function ConformityBadge({ conformity }: { conformity: Conformity }) {
  return <Badge tone={CONFORMITY_TONES[conformity]}>{conformityLabel(conformity)}</Badge>;
}
