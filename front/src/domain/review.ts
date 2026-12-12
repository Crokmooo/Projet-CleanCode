import type { Card } from "./card";
import type { Evaluation } from "./evaluation";
import type { Level } from "./level";

export interface ReviewSession {
  date: string;
  cards: Card[];
}

export interface ReviewSubmission {
  measuredValue: number;
  forceConformity: boolean;
}

export interface ReviewOutcome {
  card: Card;
  evaluation: Evaluation;
  previousLevel: Level;
  waived: boolean;
}
