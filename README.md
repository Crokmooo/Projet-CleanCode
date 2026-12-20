# Revue de code espacée

Planifie des revues de code ciblées selon la répétition espacée : chaque fiche (module + métrique + seuil) est proposée à intervalles croissants tant que la mesure reste conforme.

- `back/` : API Spring Boot, architecture hexagonale
- `front/` : application Next.js
- `e2e/` : test de bout en bout, Playwright et Gherkin
- `docs/` : schémas de l'architecture et des modèles

## Équipe

- Jérémy Chény ([Crokmooo](https://github.com/Crokmooo))
- Thomas Mounkassa ([Lynxrs](https://github.com/Lynxrs))
- Maxence Grados ([Fkmaxe](https://github.com/Fkmaxe))

## Prérequis

- JDK 21 (`JAVA_HOME` doit pointer dessus, Maven l'utilise)
- Node.js 22.12 ou plus récent

Sous Windows, hors Git Bash, remplacer `./mvnw` par `.\mvnw.cmd`.

## Démarrage

```bash
cd back && ./mvnw spring-boot:run
```

API sur http://localhost:8080, avec un jeu de fiches de démonstration. Les données sont en mémoire et repartent de zéro à chaque démarrage.

```bash
cd front && npm install && npm run dev
```

Application sur http://localhost:3000.

Le front appelle `http://localhost:8080` par défaut. Pour viser un autre back :

```bash
NEXT_PUBLIC_API_URL=http://autre-hote:8080 npm run dev
```

La variable est lue au build : après l'avoir changée, relancer `npm run dev` ou refaire `npm run build`.

### Sous Linux

Exemple sous Ubuntu ou Debian. Node.js s'installe avec [nvm](https://github.com/nvm-sh/nvm), la version des dépôts `apt` étant souvent trop ancienne.

```bash
sudo apt install openjdk-21-jdk
nvm install 22
```

Si plusieurs JDK sont installés, pointer `JAVA_HOME` sur le 21 :

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
```

Puis, dans deux terminaux :

```bash
cd back && ./mvnw spring-boot:run
```

```bash
cd front && npm install && npm run dev
```

Pour le test de bout en bout, installer Chromium avec ses bibliothèques système : `npx playwright install --with-deps chromium` au lieu de `npx playwright install chromium`.

## Tests et couverture

```bash
cd back && ./mvnw verify
```

Tests unitaires, tests des use cases, tests MockMvc dont chaque réponse est validée contre le Swagger, règles d'architecture ArchUnit. Rapport de couverture : `back/target/site/jacoco/index.html`.

```bash
cd front && npm run test:coverage
```

Tests Vitest et Testing Library, couverture v8 affichée dans le terminal et dans `front/coverage/index.html`.

## Test de bout en bout

```bash
cd front && npm install
cd ../e2e && npm install && npx playwright install chromium && npm test
```

Le scénario `e2e/features/revue-espacee.feature`, écrit en français, crée une fiche, la revoit avec une mesure conforme et vérifie qu'elle passe au niveau 2. Playwright démarre lui-même un back neuf (le port 8080 doit être libre) et le front (réutilisé s'il tourne déjà sur le port 3000). Rapport : `e2e/playwright-report/index.html`.

## Schémas

| Schéma | Fichier |
|---|---|
| Vue globale : front, back hexagonal, responsabilités et interactions | [docs/architecture.png](docs/architecture.png) |
| Couches hexagonales du back et services externes | [docs/hexagone.png](docs/hexagone.png) |
| Modèle du domaine du back | [docs/back-domain.png](docs/back-domain.png) |
| Modèle du front | [docs/front-model.png](docs/front-model.png) |
| Séquence d'une revue | [docs/review-sequence.png](docs/review-sequence.png) |

## Choix

**Back**

- **Architecture hexagonale** : le domaine est en Java pur, l'application ne dépend que du domaine, Spring reste dans `infrastructure`. Les règles métier se testent sans framework et un test ArchUnit empêche toute dépendance dans le mauvais sens.
- **Deux familles de ports** : ceux du domaine (`domain/port`) décrivent la persistance des agrégats, ceux de l'application (`application/port`) les besoins techniques des use cases (date du jour, utilisateur courant, notification).
- **Un use case par action** (`CreateCardUseCase`, `SubmitReviewUseCase`…) : chaque classe a une seule raison de changer et se teste avec des repositories en mémoire, sans mock.
- **Deux agrégats** : `ReviewCard` garde son niveau et sa date de dernière revue, `ReviewSession` garde les fiches proposées et déjà revues.
- **Le comportement est porté par les enums** : `Level` connaît son délai et son niveau suivant, `Conformity` sait comment elle fait bouger un niveau, `MetricCode` porte son libellé, son unité et son sens de comparaison. Ajouter une métrique revient à ajouter une constante, sans `switch` ailleurs.
- **Objets valeur immuables** (`Threshold`, `Measure`, `ModulePath`, `Tag`…) validés à la construction : un seuil nul ou un module vide ne peut pas exister dans le domaine.
- **`BigDecimal` pour l'écart** : mineur ou majeur se décide sans division (`|mesure − seuil| ≤ 0,20 × seuil`), donc sans erreur d'arrondi à la limite des 20 %.
- **Bonus 1, fiches dues sans calendrier** : une fiche est proposée si elle n'a jamais été revue ou si `date de session ≥ dernière revue + délai du niveau`. Une fiche oubliée garde sa date de dernière revue et revient donc à la session suivante sans code en plus.
- **Revue rattachée à la session du jour**, comme le dit le Swagger : sans session à la date du jour, ou pour une fiche qu'elle ne propose pas, la revue est refusée (400). Une deuxième revue de la même fiche dans la session l'est aussi.
- **Stockage en mémoire** derrière les ports `CardRepository` et `ReviewSessionRepository` : brancher une base revient à écrire un nouvel adaptateur, sans toucher au domaine ni aux use cases.
- **Le domaine ne lit pas l'horloge** : le use case passe la date du jour, fournie par le port `TodayProvider`. Les règles de date se testent avec des dates fixes.
- **Revue avec ou sans dérogation** : deux méthodes, `review` et `reviewWithWaiver`, plutôt qu'un paramètre booléen.
- **Connexion et notification (architecture seulement)** : chaque fiche et chaque session a un propriétaire, les use cases lisent l'utilisateur via `CurrentUserProvider` et les repositories cherchent par propriétaire. `DefaultUserProvider` fournit un utilisateur unique ; un vrai fournisseur d'identité le remplacerait sans toucher au reste. La notification est décrite par `ReminderPreference` et les ports `ReminderPreferenceRepository` et `ReviewReminderNotifier`, sans implémentation.
- **Le Swagger fait foi** : les tests de contrôleurs valident chaque réponse contre une copie du contrat (`back/src/test/resources/Swagger.yaml`), une propriété en trop ou un type faux fait échouer le build.

**Front**

- **Même découpage que le back** : `domain` (types et fonctions d'affichage), `ports/CardGateway`, `adapters/HttpCardGateway`, composants.
- **Gateway injectée par contexte React** : les composants n'appellent que `useCardGateway()`. Seul `AppProviders` crée l'adaptateur HTTP, les tests injectent un `FakeCardGateway` en mémoire.
- **Tests par le comportement** : Testing Library cherche les éléments par rôle et libellé, comme un utilisateur.
- **Erreurs lisibles** : le message `{message}` du back est affiché tel quel, avec un message par défaut pour les 404 sans corps et le serveur injoignable.

**Test de bout en bout**

- **Projet séparé** : `e2e/` ne dépend que de l'interface affichée, pas du code du back ni du front.
- **Gherkin en langage métier** : le scénario décrit ce que fait l'utilisateur, jamais des clics ou des sélecteurs.
- **Page objects** (`CardsPage`, `ReviewSessionPage`) : les steps leur délèguent tout, un changement d'écran ne touche qu'un fichier. Les éléments sont trouvés par rôle et libellé, sans attente fixe.
