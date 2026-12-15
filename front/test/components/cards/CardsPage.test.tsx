import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it } from "vitest";
import { CardsPage } from "@/components/cards/CardsPage";
import { GatewayError } from "@/ports/GatewayError";
import { FakeCardGateway } from "../../support/FakeCardGateway";
import { aCard } from "../../support/fixtures";
import { renderWithGateway } from "../../support/renderWithGateway";

describe("Page des fiches", () => {
  let gateway: FakeCardGateway;

  beforeEach(() => {
    gateway = new FakeCardGateway();
  });

  async function rowOf(module: string) {
    return (await screen.findByText(module)).closest("tr")!;
  }

  describe("liste", () => {
    it("affiche chaque fiche avec sa métrique, son seuil, ses tags et son niveau", async () => {
      gateway.cards = [
        aCard({ module: "src/a.ts", metric: "TEST_COVERAGE", threshold: 80, tags: ["back", "domain"], level: "LEVEL_3", lastReviewDate: "2026-12-18" }),
      ];

      renderWithGateway(<CardsPage />, gateway);

      const row = within(await rowOf("src/a.ts"));
      expect(row.getByText("Couverture de test")).toBeInTheDocument();
      expect(row.getByText("≥ 80 %")).toBeInTheDocument();
      expect(row.getByText("back")).toBeInTheDocument();
      expect(row.getByText("domain")).toBeInTheDocument();
      expect(row.getByText("Niveau 3")).toBeInTheDocument();
      expect(row.getByText("18/12/2026")).toBeInTheDocument();
    });

    it("signale une fiche jamais revue et une fiche stabilisée", async () => {
      gateway.cards = [aCard({ module: "src/new.ts" }), aCard({ id: "card-2", module: "src/old.ts", level: "STABILIZED", lastReviewDate: "2026-11-01" })];

      renderWithGateway(<CardsPage />, gateway);

      expect(within(await rowOf("src/new.ts")).getByText("Jamais revue")).toBeInTheDocument();
      expect(within(await rowOf("src/old.ts")).getByText("Stabilisée")).toBeInTheDocument();
    });

    it("indique qu'il n'y a aucune fiche", async () => {
      renderWithGateway(<CardsPage />, gateway);

      expect(await screen.findByText("Aucune fiche.")).toBeInTheDocument();
    });

    it("affiche la fiche brute et l'erreur quand les métriques ne se chargent pas", async () => {
      gateway.cards = [aCard({ module: "src/a.ts", metric: "TEST_COVERAGE", threshold: 80 })];
      gateway.failOn("listMetrics", new GatewayError(0, "Le serveur est injoignable"));

      renderWithGateway(<CardsPage />, gateway);

      const row = within(await rowOf("src/a.ts"));
      expect(row.getByText("TEST_COVERAGE")).toBeInTheDocument();
      expect(row.getByText("80")).toBeInTheDocument();
      expect(screen.getByRole("alert")).toHaveTextContent("Le serveur est injoignable");
      expect(screen.getByRole("button", { name: "Créer la fiche" })).toBeDisabled();
    });

    it("affiche l'erreur quand le serveur est injoignable", async () => {
      gateway.failOn("listCards", new GatewayError(0, "Le serveur est injoignable"));

      renderWithGateway(<CardsPage />, gateway);

      expect(await screen.findByRole("alert")).toHaveTextContent("Le serveur est injoignable");
    });
  });

  describe("filtre par tags", () => {
    beforeEach(() => {
      gateway.cards = [
        aCard({ id: "card-1", module: "src/back.ts", tags: ["back"] }),
        aCard({ id: "card-2", module: "src/legacy.ts", tags: ["front", "legacy"] }),
        aCard({ id: "card-3", module: "src/front.ts", tags: ["front"] }),
      ];
    });

    it("garde les fiches portant au moins un des tags saisis", async () => {
      const user = userEvent.setup();
      renderWithGateway(<CardsPage />, gateway);
      await screen.findByText("src/front.ts");

      await user.type(screen.getByLabelText("Filtrer par tags"), "back, legacy");
      await user.click(screen.getByRole("button", { name: "Filtrer" }));

      expect(await screen.findByText("src/back.ts")).toBeInTheDocument();
      expect(screen.getByText("src/legacy.ts")).toBeInTheDocument();
      expect(screen.queryByText("src/front.ts")).not.toBeInTheDocument();
    });

    it("affiche de nouveau toutes les fiches", async () => {
      const user = userEvent.setup();
      renderWithGateway(<CardsPage />, gateway);
      await user.type(screen.getByLabelText("Filtrer par tags"), "back");
      await user.click(screen.getByRole("button", { name: "Filtrer" }));
      await screen.findByText("src/back.ts");

      await user.click(screen.getByRole("button", { name: "Toutes les fiches" }));

      expect(await screen.findByText("src/front.ts")).toBeInTheDocument();
      expect(screen.getByLabelText("Filtrer par tags")).toHaveValue("");
    });
  });

  describe("création", () => {
    it("propose les métriques du référentiel", async () => {
      renderWithGateway(<CardsPage />, gateway);

      const metricChoice = screen.getByLabelText("Métrique");

      expect(await within(metricChoice).findByRole("option", { name: "Couverture de test" })).toBeInTheDocument();
      expect(within(metricChoice).getAllByRole("option")).toHaveLength(3);
    });

    it("crée une fiche et l'ajoute à la liste au niveau 1", async () => {
      const user = userEvent.setup();
      renderWithGateway(<CardsPage />, gateway);
      await screen.findByRole("option", { name: "Longueur maximale d'une fonction" });

      await user.type(screen.getByLabelText("Module"), "src/order/OrderController.ts");
      await user.selectOptions(screen.getByLabelText("Métrique"), "FUNCTION_LENGTH");
      await user.type(screen.getByLabelText("Seuil"), "30");
      await user.type(screen.getByLabelText("Tags"), "back, api");
      await user.click(screen.getByRole("button", { name: "Créer la fiche" }));

      const row = within(await rowOf("src/order/OrderController.ts"));
      expect(row.getByText("Niveau 1")).toBeInTheDocument();
      expect(row.getByText("≤ 30 lignes")).toBeInTheDocument();
      expect(gateway.cards[0]).toMatchObject({ metric: "FUNCTION_LENGTH", threshold: 30, tags: ["back", "api"] });
      expect(screen.getByLabelText("Module")).toHaveValue("");
    });

    it("affiche le refus du serveur sans vider le formulaire", async () => {
      const user = userEvent.setup();
      gateway.failOn("createCard", new GatewayError(400, "Le seuil doit être strictement positif"));
      renderWithGateway(<CardsPage />, gateway);
      await screen.findByRole("option", { name: "Couverture de test" });

      await user.type(screen.getByLabelText("Module"), "src/a.ts");
      await user.type(screen.getByLabelText("Seuil"), "0");
      await user.click(screen.getByRole("button", { name: "Créer la fiche" }));

      expect(await screen.findByRole("alert")).toHaveTextContent("Le seuil doit être strictement positif");
      expect(screen.getByLabelText("Module")).toHaveValue("src/a.ts");
    });
  });
});
