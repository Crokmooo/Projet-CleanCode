import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { HttpCardGateway } from "@/adapters/HttpCardGateway";
import { GatewayError } from "@/ports/GatewayError";

const API_URL = "http://api.test";

function jsonResponse(body: unknown, status = 200): Response {
  return new Response(JSON.stringify(body), { status, headers: { "Content-Type": "application/json" } });
}

describe("HttpCardGateway", () => {
  const fetchMock = vi.fn<typeof fetch>();
  const gateway = new HttpCardGateway(`${API_URL}/`);

  beforeEach(() => {
    vi.stubGlobal("fetch", fetchMock);
  });

  afterEach(() => {
    fetchMock.mockReset();
    vi.unstubAllGlobals();
  });

  function lastRequest(): { url: string; init: RequestInit | undefined } {
    const [url, init] = fetchMock.mock.lastCall ?? [];
    return { url: String(url), init };
  }

  describe("requêtes envoyées", () => {
    it("liste les métriques", async () => {
      fetchMock.mockResolvedValue(jsonResponse([]));

      await gateway.listMetrics();

      expect(lastRequest().url).toBe(`${API_URL}/metrics`);
      expect(lastRequest().init?.method).toBe("GET");
    });

    it("liste toutes les fiches sans paramètre quand aucun tag n'est choisi", async () => {
      fetchMock.mockResolvedValue(jsonResponse([]));

      await gateway.listCards([]);

      expect(lastRequest().url).toBe(`${API_URL}/cards`);
    });

    it("répète le paramètre tags pour chaque tag choisi", async () => {
      fetchMock.mockResolvedValue(jsonResponse([]));

      await gateway.listCards(["back", "legacy code"]);

      expect(lastRequest().url).toBe(`${API_URL}/cards?tags=back&tags=legacy+code`);
    });

    it("crée une fiche en JSON", async () => {
      fetchMock.mockResolvedValue(jsonResponse({}, 201));
      const draft = { module: "src/a.ts", metric: "TEST_COVERAGE" as const, threshold: 80, tags: ["back"] };

      await gateway.createCard(draft);

      expect(lastRequest().init).toMatchObject({
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(draft),
      });
    });

    it("démarre la session du jour sans corps quand aucune date n'est donnée", async () => {
      fetchMock.mockResolvedValue(jsonResponse({ date: "2026-12-20", cards: [] }, 201));

      await gateway.startReviewSession();

      expect(lastRequest().url).toBe(`${API_URL}/review-sessions`);
      expect(lastRequest().init).toMatchObject({ method: "POST", body: undefined, headers: undefined });
    });

    it("démarre la session à la date demandée", async () => {
      fetchMock.mockResolvedValue(jsonResponse({ date: "2026-12-25", cards: [] }, 201));

      await gateway.startReviewSession("2026-12-25");

      expect(lastRequest().init?.body).toBe(JSON.stringify({ date: "2026-12-25" }));
    });

    it("évalue une mesure sur la fiche", async () => {
      fetchMock.mockResolvedValue(jsonResponse({}));

      await gateway.evaluateMeasure("card-1", 12);

      expect(lastRequest().url).toBe(`${API_URL}/cards/card-1/evaluation`);
      expect(lastRequest().init).toMatchObject({ method: "POST", body: JSON.stringify({ measuredValue: 12 }) });
    });

    it("enregistre la revue d'une fiche en PATCH", async () => {
      fetchMock.mockResolvedValue(jsonResponse({}));

      await gateway.submitReview("card-1", { measuredValue: 13, forceConformity: true });

      expect(lastRequest().url).toBe(`${API_URL}/cards/card-1/review`);
      expect(lastRequest().init).toMatchObject({
        method: "PATCH",
        body: JSON.stringify({ measuredValue: 13, forceConformity: true }),
      });
    });

    it("renvoie le corps JSON de la réponse", async () => {
      const metrics = [{ code: "TEST_COVERAGE", label: "Couverture de test", unit: "%", comparison: "AT_LEAST" }];
      fetchMock.mockResolvedValue(jsonResponse(metrics));

      await expect(gateway.listMetrics()).resolves.toEqual(metrics);
    });
  });

  describe("erreurs", () => {
    it("reprend le message renvoyé par le serveur", async () => {
      fetchMock.mockResolvedValue(jsonResponse({ message: "Le module est obligatoire" }, 400));

      await expect(gateway.listCards([])).rejects.toEqual(new GatewayError(400, "Le module est obligatoire"));
    });

    it.each([
      [404, "Fiche introuvable"],
      [409, "Une session de revue existe déjà pour cette date"],
      [500, "Erreur inattendue du serveur (500)"],
    ])("donne un message par défaut quand la réponse %d n'a pas de corps", async (status, message) => {
      fetchMock.mockResolvedValue(new Response(null, { status }));

      await expect(gateway.evaluateMeasure("card-1", 12)).rejects.toEqual(new GatewayError(status, message));
    });

    it("donne le message par défaut quand le corps n'a pas de message", async () => {
      fetchMock.mockResolvedValue(jsonResponse({ error: "Bad Request" }, 400));

      await expect(gateway.listCards([])).rejects.toThrow("Les données envoyées sont invalides");
    });

    it("signale un serveur injoignable", async () => {
      fetchMock.mockRejectedValue(new TypeError("Failed to fetch"));

      await expect(gateway.listMetrics()).rejects.toEqual(new GatewayError(0, "Le serveur est injoignable"));
    });
  });
});
