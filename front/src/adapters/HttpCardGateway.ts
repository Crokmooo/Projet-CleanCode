import type { Card, CardDraft } from "@/domain/card";
import type { Evaluation } from "@/domain/evaluation";
import type { Metric } from "@/domain/metric";
import type { ReviewOutcome, ReviewSession, ReviewSubmission } from "@/domain/review";
import type { CardGateway } from "@/ports/CardGateway";
import { GatewayError } from "@/ports/GatewayError";

const UNREACHABLE_SERVER = 0;

const DEFAULT_ERROR_MESSAGES: Record<number, string> = {
  [UNREACHABLE_SERVER]: "Le serveur est injoignable",
  400: "Les données envoyées sont invalides",
  404: "Fiche introuvable",
  409: "Une session de revue existe déjà pour cette date",
};

interface RequestOptions {
  method?: "GET" | "POST" | "PATCH";
  body?: unknown;
}

export class HttpCardGateway implements CardGateway {
  private readonly baseUrl: string;

  constructor(baseUrl: string) {
    this.baseUrl = baseUrl.replace(/\/+$/, "");
  }

  listMetrics(): Promise<Metric[]> {
    return this.request("/metrics");
  }

  listCards(tags: string[]): Promise<Card[]> {
    const query = new URLSearchParams(tags.map((tag) => ["tags", tag]));
    return this.request(query.size > 0 ? `/cards?${query}` : "/cards");
  }

  createCard(draft: CardDraft): Promise<Card> {
    return this.request("/cards", { method: "POST", body: draft });
  }

  startReviewSession(date?: string): Promise<ReviewSession> {
    return this.request("/review-sessions", { method: "POST", body: date ? { date } : undefined });
  }

  evaluateMeasure(cardId: string, measuredValue: number): Promise<Evaluation> {
    return this.request(`/cards/${encodeURIComponent(cardId)}/evaluation`, {
      method: "POST",
      body: { measuredValue },
    });
  }

  submitReview(cardId: string, submission: ReviewSubmission): Promise<ReviewOutcome> {
    return this.request(`/cards/${encodeURIComponent(cardId)}/review`, { method: "PATCH", body: submission });
  }

  private async request<T>(path: string, { method = "GET", body }: RequestOptions = {}): Promise<T> {
    const response = await this.send(path, method, body);
    if (!response.ok) {
      throw new GatewayError(response.status, await errorMessageOf(response));
    }
    return response.json();
  }

  private async send(path: string, method: string, body: unknown): Promise<Response> {
    try {
      return await fetch(`${this.baseUrl}${path}`, {
        method,
        headers: body === undefined ? undefined : { "Content-Type": "application/json" },
        body: body === undefined ? undefined : JSON.stringify(body),
      });
    } catch {
      throw new GatewayError(UNREACHABLE_SERVER, DEFAULT_ERROR_MESSAGES[UNREACHABLE_SERVER]);
    }
  }
}

async function errorMessageOf(response: Response): Promise<string> {
  const defaultMessage = DEFAULT_ERROR_MESSAGES[response.status] ?? `Erreur inattendue du serveur (${response.status})`;
  try {
    const body = await response.json();
    return typeof body?.message === "string" ? body.message : defaultMessage;
  } catch {
    return defaultMessage;
  }
}
