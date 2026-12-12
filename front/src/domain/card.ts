import type { Level } from "./level";
import type { MetricCode } from "./metric";

export interface CardDraft {
  module: string;
  metric: MetricCode;
  threshold: number;
  tags: string[];
}

export interface Card extends CardDraft {
  id: string;
  level: Level;
  lastReviewDate: string | null;
}
