import { expect, type Locator, type Page } from "@playwright/test";

export class ReviewSessionPage {
  private readonly page: Page;

  constructor(page: Page) {
    this.page = page;
  }

  async startTodaySession() {
    await this.page.goto("/session");
    await this.page.getByRole("button", { name: "Démarrer la session du jour" }).click();
  }

  async evaluate(module: string, measure: number) {
    const review = this.reviewOf(module);
    await review.getByLabel("Mesure", { exact: true }).fill(String(measure));
    await review.getByRole("button", { name: "Évaluer" }).click();
  }

  async expectResult(module: string, result: string) {
    await expect(this.reviewOf(module).getByText(result, { exact: true })).toBeVisible();
  }

  async validate(module: string) {
    await this.reviewOf(module).getByRole("button", { name: "Valider" }).click();
  }

  async expectLevelChange(module: string, previousLevel: number, newLevel: number) {
    await expect(this.reviewOf(module).getByRole("status")).toContainText(`Niveau ${previousLevel} → Niveau ${newLevel}`);
  }

  private reviewOf(module: string): Locator {
    return this.page.getByRole("article", { name: module });
  }
}
