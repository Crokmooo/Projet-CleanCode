import { screen, within } from "@testing-library/react";
import userEvent, { type UserEvent } from "@testing-library/user-event";
import { beforeEach, describe, expect, it } from "vitest";
import { ReviewSessionPage } from "@/components/session/ReviewSessionPage";
import { GatewayError } from "@/ports/GatewayError";
import { FakeCardGateway } from "../../support/FakeCardGateway";
import { aCard, anEvaluation } from "../../support/fixtures";
import { renderWithGateway } from "../../support/renderWithGateway";

const MODULE = "src/order/OrderService.ts";

describe("Page de session de revue", () => {
  let gateway: FakeCardGateway;
  let user: UserEvent;

  beforeEach(() => {
    gateway = new FakeCardGateway();
    gateway.cards = [aCard({ id: "card-1", module: MODULE, metric: "CYCLOMATIC_COMPLEXITY", threshold: 10 })];
    user = userEvent.setup();
  });

  async function startSession() {
    renderWithGateway(<ReviewSessionPage />, gateway);
    await user.click(screen.getByRole("button", { name: "Démarrer la session du jour" }));
  }

  async function cardReview(module = MODULE) {
    return within(await screen.findByRole("article", { name: module }));
  }

  async function evaluate(measure: string) {
    const review = await cardReview();
    await user.type(review.getByLabelText("Mesure"), measure);
    await user.click(review.getByRole("button", { name: "Évaluer" }));
    return review;
  }

  describe("démarrage", () => {
    it("affiche la date de la session et les fiches proposées", async () => {
      await startSession();

      expect(await screen.findByText("Session du 20/12/2026")).toBeInTheDocument();
      const review = await cardReview();
      expect(review.getByText("Complexité cyclomatique maximale · ≤ 10")).toBeInTheDocument();
      expect(review.getByText("Niveau 1")).toBeInTheDocument();
    });

    it("affiche l'erreur quand les métriques ne se chargent pas", async () => {
      gateway.failOn("listMetrics", new GatewayError(0, "Le serveur est injoignable"));

      renderWithGateway(<ReviewSessionPage />, gateway);

      expect(await screen.findByRole("alert")).toHaveTextContent("Le serveur est injoignable");
    });

    it("indique qu'aucune fiche n'est à revoir", async () => {
      gateway.cards = [];

      await startSession();

      expect(await screen.findByText("Aucune fiche à revoir aujourd'hui.")).toBeInTheDocument();
    });

    it("affiche le refus d'une deuxième session le même jour", async () => {
      gateway.failOn("startReviewSession", new GatewayError(409, "Une session de revue existe déjà pour le 2026-12-20"));

      await startSession();

      expect(await screen.findByRole("alert")).toHaveTextContent("Une session de revue existe déjà pour le 2026-12-20");
      expect(screen.getByRole("button", { name: "Démarrer la session du jour" })).toBeInTheDocument();
    });
  });

  describe("évaluation d'une mesure", () => {
    it("n'évalue pas tant qu'aucune mesure n'est saisie", async () => {
      await startSession();

      expect((await cardReview()).getByRole("button", { name: "Évaluer" })).toBeDisabled();
    });

    it("compare la mesure au seuil et affiche l'écart", async () => {
      gateway.evaluation = anEvaluation({ measuredValue: 12, deviationRate: 0.2, conformity: "MINOR_DEVIATION" });
      await startSession();

      const review = await evaluate("12");

      expect(await review.findByText("20 %")).toBeInTheDocument();
      expect(review.getByText("Écart mineur")).toBeInTheDocument();
      expect(review.getByText("≤ 10")).toBeInTheDocument();
      expect(review.getByRole("button", { name: "Forcer la conformité" })).toBeInTheDocument();
    });

    it("ne propose pas de dérogation pour une mesure conforme", async () => {
      await startSession();

      const review = await evaluate("8");

      expect(await review.findByText("Conforme")).toBeInTheDocument();
      expect(review.queryByRole("button", { name: "Forcer la conformité" })).not.toBeInTheDocument();
    });

    it("efface l'évaluation quand la mesure change", async () => {
      await startSession();
      const review = await evaluate("8");
      await review.findByText("Conforme");

      await user.type(review.getByLabelText("Mesure"), "5");

      expect(review.queryByText("Conforme")).not.toBeInTheDocument();
      expect(review.queryByRole("button", { name: "Valider" })).not.toBeInTheDocument();
    });

    it("affiche le refus d'une mesure invalide", async () => {
      gateway.failOn("evaluateMeasure", new GatewayError(400, "La mesure doit être positive ou nulle"));
      await startSession();

      const review = await evaluate("-1");

      expect(await review.findByRole("alert")).toHaveTextContent("La mesure doit être positive ou nulle");
    });
  });

  describe("enregistrement de la revue", () => {
    it("valide la mesure et affiche le nouveau niveau", async () => {
      await startSession();
      const review = await evaluate("8");

      await user.click(await review.findByRole("button", { name: "Valider" }));

      expect(await review.findByRole("status")).toHaveTextContent("Revue enregistrée : Niveau 1 → Niveau 2");
      expect(gateway.submittedReviews).toEqual([{ cardId: "card-1", submission: { measuredValue: 8, forceConformity: false } }]);
      expect(review.queryByLabelText("Mesure")).not.toBeInTheDocument();
    });

    it("force la conformité d'une mesure non conforme", async () => {
      gateway.evaluation = anEvaluation({ measuredValue: 13, deviationRate: 0.3, conformity: "MAJOR_DEVIATION" });
      await startSession();
      const review = await evaluate("13");

      await user.click(await review.findByRole("button", { name: "Forcer la conformité" }));

      expect(await review.findByRole("status")).toHaveTextContent("Niveau 1 → Niveau 2 (conformité forcée)");
      expect(gateway.submittedReviews[0].submission).toEqual({ measuredValue: 13, forceConformity: true });
    });

    it("affiche le refus du serveur, par exemple une fiche introuvable", async () => {
      gateway.failOn("submitReview", new GatewayError(404, "Fiche introuvable"));
      await startSession();
      const review = await evaluate("8");

      await user.click(await review.findByRole("button", { name: "Valider" }));

      expect(await review.findByRole("alert")).toHaveTextContent("Fiche introuvable");
      expect(review.getByLabelText("Mesure")).toHaveValue(8);
    });
  });
});
