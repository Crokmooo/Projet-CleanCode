import type { Card, CardDraft } from "@/domain/card";
import type { Evaluation } from "@/domain/evaluation";
import type { Metric } from "@/domain/metric";
import type { ReviewOutcome, ReviewSession, ReviewSubmission } from "@/domain/review";

export interface CardGateway {
  listMetrics(): Promise<Metric[]>;
  listCards(tags: string[]): Promise<Card[]>;
  createCard(draft: CardDraft): Promise<Card>;
  startReviewSession(date?: string): Promise<ReviewSession>;
  evaluateMeasure(cardId: string, measuredValue: number): Promise<Evaluation>;
  submitReview(cardId: string, submission: ReviewSubmission): Promise<ReviewOutcome>;
}
