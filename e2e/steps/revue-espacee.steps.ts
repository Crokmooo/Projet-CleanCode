import { Given, Then, When } from "../support/fixtures";

Given("une fiche {string} sur la {string} avec un seuil de {int}", async ({ cardsPage }, module: string, metric: string, threshold: number) => {
  await cardsPage.open();
  await cardsPage.createCard(module, metric, threshold);
});

When("je démarre la session de revue du jour", async ({ reviewSessionPage }) => {
  await reviewSessionPage.startTodaySession();
});

When("je mesure {int} pour la fiche {string}", async ({ reviewSessionPage }, measure: number, module: string) => {
  await reviewSessionPage.evaluate(module, measure);
});

Then("la fiche {string} est jugée {string}", async ({ reviewSessionPage }, module: string, result: string) => {
  await reviewSessionPage.expectResult(module, result);
});

When("je valide la revue de la fiche {string}", async ({ reviewSessionPage }, module: string) => {
  await reviewSessionPage.validate(module);
});

Then("la fiche {string} passe du niveau {int} au niveau {int}", async ({ reviewSessionPage }, module: string, previousLevel: number, newLevel: number) => {
  await reviewSessionPage.expectLevelChange(module, previousLevel, newLevel);
});

Then("la liste des fiches affiche {string} au niveau {int}", async ({ cardsPage }, module: string, level: number) => {
  await cardsPage.open();
  await cardsPage.expectLevel(module, level);
});
