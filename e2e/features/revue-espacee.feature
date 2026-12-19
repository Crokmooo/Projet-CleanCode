# language: fr
Fonctionnalité: Revue de code espacée
  Une fiche jugée conforme lors d'une revue est proposée moins souvent.

  Scénario: Une fiche conforme passe au niveau supérieur
    Étant donné une fiche "src/order/Checkout.ts" sur la "Couverture de test" avec un seuil de 80
    Quand je démarre la session de revue du jour
    Et je mesure 90 pour la fiche "src/order/Checkout.ts"
    Alors la fiche "src/order/Checkout.ts" est jugée "Conforme"
    Quand je valide la revue de la fiche "src/order/Checkout.ts"
    Alors la fiche "src/order/Checkout.ts" passe du niveau 1 au niveau 2
    Et la liste des fiches affiche "src/order/Checkout.ts" au niveau 2
