package fr.cleancode.backend.infrastructure.rest.card;

import fr.cleancode.backend.application.port.CurrentUserProvider;
import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.port.CardRepository;
import fr.cleancode.backend.infrastructure.config.BeanConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import static fr.cleancode.backend.domain.card.CardFixtures.complexityCardOf;
import static fr.cleancode.backend.infrastructure.rest.ApiContract.respectsContract;
import static org.assertj.core.api.Assertions.assertThat;

@WebMvcTest(CardController.class)
@Import(BeanConfiguration.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@DisplayName("/cards")
class CardControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private CurrentUserProvider currentUserProvider;

    @Nested
    @DisplayName("GET")
    class ListCards {

        @Test
        @DisplayName("sans paramètre, liste toutes les fiches au format du contrat")
        void listsAllCards() {
            ReviewCard card = savedCard("back", "domain");
            savedCard("front");

            assertThat(mvc.get().uri("/cards"))
                    .hasStatusOk()
                    .matches(respectsContract())
                    .bodyJson()
                    .isLenientlyEqualTo("""
                            [{
                              "id": "%s",
                              "module": "src/order/OrderService.ts",
                              "metric": "CYCLOMATIC_COMPLEXITY",
                              "threshold": 10,
                              "tags": ["back", "domain"],
                              "level": "LEVEL_1",
                              "lastReviewDate": null
                            }, {}]
                            """.formatted(card.id().value()));
        }

        @Test
        @DisplayName("avec plusieurs tags, garde les fiches portant au moins l'un d'eux")
        void filtersByAnyTag() {
            ReviewCard backCard = savedCard("back");
            ReviewCard legacyCard = savedCard("front", "legacy");
            savedCard("front");

            assertThat(mvc.get().uri("/cards").param("tags", "back", "legacy"))
                    .hasStatusOk()
                    .matches(respectsContract())
                    .bodyJson()
                    .extractingPath("$[*].id")
                    .asArray()
                    .containsExactly(backCard.id().value().toString(), legacyCard.id().value().toString());
        }

        @Test
        @DisplayName("renvoie une liste vide de tags pour une fiche sans tag")
        void givesEmptyTagList() {
            savedCard();

            assertThat(mvc.get().uri("/cards"))
                    .bodyJson()
                    .extractingPath("$[0].tags")
                    .asArray()
                    .isEmpty();
        }
    }

    @Nested
    @DisplayName("POST")
    class CreateCard {

        @Test
        @DisplayName("crée une fiche au niveau 1 et la renvoie avec le statut 201")
        void createsCard() {
            String body = """
                    {"module": "src/order/OrderService.ts", "metric": "TEST_COVERAGE", "threshold": 80, "tags": ["back", "domain"]}
                    """;

            assertThat(postCard(body))
                    .hasStatus(HttpStatus.CREATED)
                    .matches(respectsContract())
                    .bodyJson()
                    .isLenientlyEqualTo("""
                            {
                              "module": "src/order/OrderService.ts",
                              "metric": "TEST_COVERAGE",
                              "threshold": 80,
                              "tags": ["back", "domain"],
                              "level": "LEVEL_1",
                              "lastReviewDate": null
                            }
                            """);
            assertThat(cardRepository.findAllByOwner(currentUserProvider.currentUser())).hasSize(1);
        }

        @Test
        @DisplayName("renvoie une liste de tags vide quand aucun tag n'est donné")
        void givesEmptyTagsWhenNoneGiven() {
            String body = """
                    {"module": "src/order/OrderService.ts", "metric": "TEST_COVERAGE", "threshold": 80}
                    """;

            assertThat(postCard(body))
                    .hasStatus(HttpStatus.CREATED)
                    .matches(respectsContract())
                    .bodyJson()
                    .extractingPath("$.tags")
                    .asArray()
                    .isEmpty();
        }

        @ParameterizedTest(name = "{1}")
        @DisplayName("refuse une fiche invalide avec un message")
        @CsvSource(delimiter = '|', textBlock = """
                {"module": "  ", "metric": "TEST_COVERAGE", "threshold": 80}                      | Le module est obligatoire
                {"metric": "TEST_COVERAGE", "threshold": 80}                                      | Le module est obligatoire
                {"module": "src/order/OrderService.ts", "threshold": 80}                          | La métrique est obligatoire
                {"module": "src/order/OrderService.ts", "metric": "TEST_COVERAGE", "threshold": 0} | Le seuil doit être strictement positif
                {"module": "src/order/OrderService.ts", "metric": "TEST_COVERAGE"}                | Le seuil est obligatoire
                {"module": "src/order/OrderService.ts", "metric": "TEST_COVERAGE", "threshold": 80, "tags": [" "]} | Un tag ne peut pas être vide
                """)
        void rejectsInvalidCard(String body, String expectedMessage) {
            assertThat(postCard(body))
                    .hasStatus(HttpStatus.BAD_REQUEST)
                    .matches(respectsContract())
                    .bodyJson()
                    .extractingPath("$.message")
                    .isEqualTo(expectedMessage);
        }

        @ParameterizedTest(name = "{0}")
        @DisplayName("refuse un corps illisible avec un 400")
        @ValueSource(strings = {
                "",
                "{\"module\": ",
                "{\"module\": \"src/a.ts\", \"metric\": \"UNKNOWN_METRIC\", \"threshold\": 80}",
                "{\"module\": \"src/a.ts\", \"metric\": \"TEST_COVERAGE\", \"threshold\": \"beaucoup\"}"
        })
        void rejectsUnreadableBody(String body) {
            assertThat(postCard(body))
                    .hasStatus(HttpStatus.BAD_REQUEST)
                    .matches(respectsContract())
                    .bodyJson()
                    .extractingPath("$.message")
                    .isEqualTo("Le corps de la requête est absent ou invalide");
        }

        private MvcTestResult postCard(String body) {
            return mvc.post().uri("/cards").contentType(MediaType.APPLICATION_JSON).content(body).exchange();
        }
    }

    private ReviewCard savedCard(String... tags) {
        ReviewCard card = complexityCardOf(currentUserProvider.currentUser(), tags);
        cardRepository.save(card);
        return card;
    }
}
