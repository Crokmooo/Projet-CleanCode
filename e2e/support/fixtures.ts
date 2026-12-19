import { createBdd, test as base } from "playwright-bdd";
import { CardsPage } from "../pages/CardsPage";
import { ReviewSessionPage } from "../pages/ReviewSessionPage";

interface PageObjects {
  cardsPage: CardsPage;
  reviewSessionPage: ReviewSessionPage;
}

export const test = base.extend<PageObjects>({
  cardsPage: async ({ page }, use) => use(new CardsPage(page)),
  reviewSessionPage: async ({ page }, use) => use(new ReviewSessionPage(page)),
});

export const { Given, When, Then } = createBdd(test);
