import type { Card, CardDraft } from "@/domain/card";
import type { Evaluation } from "@/domain/evaluation";
import type { Level } from "@/domain/level";
import type { Metric } from "@/domain/metric";
import type { ReviewOutcome, ReviewSession, ReviewSubmission } from "@/domain/review";
import type { CardGateway } from "@/ports/CardGateway";
import type { GatewayError } from "@/ports/GatewayError";
import { METRICS, anEvaluation } from "./fixtures";

export class FakeCardGateway implements CardGateway {
  metrics: Metric[] = METRICS;
  cards: Card[] = [];
  sessionDate = "2026-12-20";
  evaluation: Evaluation = anEvaluation();
  levelAfterReview: Level = "LEVEL_2";
  readonly submittedReviews: { cardId: string; submission: ReviewSubmission }[] = [];
  private readonly failures = new Map<keyof CardGateway, GatewayError>();

  failOn(method: keyof CardGateway, error: GatewayError): void {
    this.failures.set(method, error);
  }

  listMetrics(): Promise<Metric[]> {
    return this.respond("listMetrics", () => this.metrics);
  }

  listCards(tags: string[]): Promise<Card[]> {
    return this.respond("listCards", () =>
      tags.length === 0 ? this.cards : this.cards.filter((card) => card.tags.some((tag) => tags.includes(tag))),
    );
  }

  createCard(draft: CardDraft): Promise<Card> {
    return this.respond("createCard", () => {
      const card: Card = { ...draft, id: `card-${this.cards.length + 1}`, level: "LEVEL_1", lastReviewDate: null };
      this.cards = [...this.cards, card];
      return card;
    });
  }

  startReviewSession(date?: string): Promise<ReviewSession> {
    return this.respond("startReviewSession", () => ({ date: date ?? this.sessionDate, cards: this.cards }));
  }

  evaluateMeasure(): Promise<Evaluation> {
    return this.respond("evaluateMeasure", () => this.evaluation);
  }

  submitReview(cardId: string, submission: ReviewSubmission): Promise<ReviewOutcome> {
    return this.respond("submitReview", () => {
      this.submittedReviews.push({ cardId, submission });
      const card = this.cards.find((candidate) => candidate.id === cardId)!;
      return {
        card: { ...card, level: this.levelAfterReview, lastReviewDate: this.sessionDate },
        evaluation: this.evaluation,
        previousLevel: card.level,
        waived: submission.forceConformity,
      };
    });
  }

  private async respond<T>(method: keyof CardGateway, answer: () => T): Promise<T> {
    const failure = this.failures.get(method);
    if (failure) {
      throw failure;
    }
    return answer();
  }
}
