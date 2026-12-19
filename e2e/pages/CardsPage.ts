import { expect, type Locator, type Page } from "@playwright/test";

export class CardsPage {
  private readonly page: Page;

  constructor(page: Page) {
    this.page = page;
  }

  async open() {
    await this.page.goto("/cards");
  }

  async createCard(module: string, metric: string, threshold: number) {
    const form = this.page.getByRole("form", { name: "Nouvelle fiche" });
    await form.getByLabel("Module", { exact: true }).fill(module);
    await form.getByLabel("Métrique", { exact: true }).selectOption({ label: metric });
    await form.getByLabel("Seuil", { exact: true }).fill(String(threshold));
    await form.getByRole("button", { name: "Créer la fiche" }).click();
    await expect(this.rowOf(module)).toBeVisible();
  }

  async expectLevel(module: string, level: number) {
    await expect(this.rowOf(module).getByText(`Niveau ${level}`, { exact: true })).toBeVisible();
  }

  private rowOf(module: string): Locator {
    return this.page.getByRole("row").filter({ has: this.page.getByRole("cell", { name: module, exact: true }) });
  }
}
