package fr.cleancode.backend.infrastructure.rest.card;

import fr.cleancode.backend.application.port.CurrentUserProvider;
import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.port.CardRepository;
import fr.cleancode.backend.infrastructure.config.BeanConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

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

    private ReviewCard savedCard(String... tags) {
        ReviewCard card = complexityCardOf(currentUserProvider.currentUser(), tags);
        cardRepository.save(card);
        return card;
    }
}
