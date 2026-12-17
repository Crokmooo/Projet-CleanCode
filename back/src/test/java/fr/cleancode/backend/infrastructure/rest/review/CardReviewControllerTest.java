package fr.cleancode.backend.infrastructure.rest.review;

import fr.cleancode.backend.application.port.CurrentUserProvider;
import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.level.Level;
import fr.cleancode.backend.domain.port.CardRepository;
import fr.cleancode.backend.infrastructure.config.BeanConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import java.util.UUID;

import static fr.cleancode.backend.domain.card.CardFixtures.complexityCardOf;
import static fr.cleancode.backend.infrastructure.rest.ApiContract.respectsContract;
import static org.assertj.core.api.Assertions.assertThat;

@WebMvcTest(CardReviewController.class)
@Import(BeanConfiguration.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@DisplayName("Revue d'une fiche (complexité ≤ 10)")
class CardReviewControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private CurrentUserProvider currentUserProvider;

    private ReviewCard card;

    @BeforeEach
    void saveCard() {
        card = complexityCardOf(currentUserProvider.currentUser());
        cardRepository.save(card);
    }

    @Nested
    @DisplayName("POST /cards/{cardId}/evaluation")
    class EvaluateMeasure {

        @Test
        @DisplayName("compare la mesure au seuil sans modifier la fiche")
        void evaluatesWithoutChangingCard() {
            assertThat(evaluate(card.id().value().toString(), "{\"measuredValue\": 12}"))
                    .hasStatusOk()
                    .matches(respectsContract())
                    .bodyJson()
                    .isLenientlyEqualTo("""
                            {
                              "measuredValue": 12,
                              "threshold": 10,
                              "comparison": "AT_MOST",
                              "deviationRate": 0.2,
                              "conformity": "MINOR_DEVIATION"
                            }
                            """);
            assertThat(card.level()).isEqualTo(Level.LEVEL_1);
            assertThat(card.lastReviewDate()).isEmpty();
        }

        @ParameterizedTest(name = "{0}")
        @DisplayName("refuse une mesure invalide avec un message")
        @CsvSource(delimiter = '|', textBlock = """
                {"measuredValue": -1}         | La mesure doit être positive ou nulle
                {}                            | La mesure est obligatoire
                {"measuredValue": "beaucoup"} | Le corps de la requête est absent ou invalide
                """)
        void rejectsInvalidMeasure(String body, String expectedMessage) {
            assertThat(evaluate(card.id().value().toString(), body))
                    .hasStatus(HttpStatus.BAD_REQUEST)
                    .matches(respectsContract())
                    .bodyJson()
                    .extractingPath("$.message")
                    .isEqualTo(expectedMessage);
        }

        @Test
        @DisplayName("renvoie 404 sans corps pour une fiche inconnue")
        void givesNotFoundWithoutBody() {
            assertThat(evaluate(UUID.randomUUID().toString(), "{\"measuredValue\": 12}"))
                    .hasStatus(HttpStatus.NOT_FOUND)
                    .matches(respectsContract())
                    .body()
                    .isEmpty();
        }

        @Test
        @DisplayName("refuse un identifiant qui n'est pas un UUID avec un 400")
        void rejectsMalformedCardId() {
            assertThat(evaluate("not-a-uuid", "{\"measuredValue\": 12}"))
                    .hasStatus(HttpStatus.BAD_REQUEST)
                    .matches(respectsContract())
                    .bodyJson()
                    .extractingPath("$.message")
                    .isEqualTo("Le paramètre cardId est invalide");
        }

        private MvcTestResult evaluate(String cardId, String body) {
            return mvc.post().uri("/cards/{cardId}/evaluation", cardId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body)
                    .exchange();
        }
    }
}
