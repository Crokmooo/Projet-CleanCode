package fr.cleancode.backend.infrastructure.rest.review;

import fr.cleancode.backend.application.port.CurrentUserProvider;
import fr.cleancode.backend.application.port.TodayProvider;
import fr.cleancode.backend.application.review.StartReviewSessionUseCase;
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
import org.junit.jupiter.params.provider.ValueSource;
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

    @Autowired
    private TodayProvider todayProvider;

    @Autowired
    private StartReviewSessionUseCase startSession;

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

    @Nested
    @DisplayName("PATCH /cards/{cardId}/review")
    class SubmitReview {

        @Test
        @DisplayName("une mesure conforme fait monter la fiche et date la revue du jour")
        void conformMeasureMovesCardUp() {
            startSession.startToday();

            assertThat(review(card.id().value().toString(), "{\"measuredValue\": 8, \"forceConformity\": false}"))
                    .hasStatusOk()
                    .matches(respectsContract())
                    .bodyJson()
                    .isLenientlyEqualTo("""
                            {
                              "card": {"id": "%s", "level": "LEVEL_2", "lastReviewDate": "%s"},
                              "evaluation": {"measuredValue": 8, "conformity": "CONFORM", "deviationRate": 0},
                              "previousLevel": "LEVEL_1",
                              "waived": false
                            }
                            """.formatted(card.id().value(), todayProvider.today()));
        }

        @Test
        @DisplayName("la dérogation fait monter la fiche et renvoie l'évaluation réelle")
        void waiverMovesCardUpAndKeepsRealEvaluation() {
            startSession.startToday();

            assertThat(review(card.id().value().toString(), "{\"measuredValue\": 13, \"forceConformity\": true}"))
                    .hasStatusOk()
                    .matches(respectsContract())
                    .bodyJson()
                    .isLenientlyEqualTo("""
                            {
                              "card": {"level": "LEVEL_2"},
                              "evaluation": {"conformity": "MAJOR_DEVIATION", "deviationRate": 0.3},
                              "waived": true
                            }
                            """);
        }

        @ParameterizedTest(name = "{0}")
        @DisplayName("sans dérogation explicite, la revue n'est pas forcée")
        @ValueSource(strings = {"{\"measuredValue\": 13}", "{\"measuredValue\": 13, \"forceConformity\": null}"})
        void waiverDefaultsToFalse(String body) {
            startSession.startToday();

            assertThat(review(card.id().value().toString(), body))
                    .hasStatusOk()
                    .bodyJson()
                    .isLenientlyEqualTo("{\"card\": {\"level\": \"LEVEL_1\"}, \"waived\": false}");
        }

        @Test
        @DisplayName("refuse une deuxième revue de la fiche dans la session du jour")
        void rejectsSecondReview() {
            startSession.startToday();
            review(card.id().value().toString(), "{\"measuredValue\": 8}");

            assertThat(review(card.id().value().toString(), "{\"measuredValue\": 8}"))
                    .hasStatus(HttpStatus.BAD_REQUEST)
                    .matches(respectsContract())
                    .bodyJson()
                    .extractingPath("$.message")
                    .asString()
                    .contains("a déjà été revue");
        }

        @Test
        @DisplayName("refuse la revue d'une fiche quand aucune session n'a été démarrée aujourd'hui")
        void rejectsReviewWithoutTodaySession() {
            assertThat(review(card.id().value().toString(), "{\"measuredValue\": 8}"))
                    .hasStatus(HttpStatus.BAD_REQUEST)
                    .matches(respectsContract())
                    .bodyJson()
                    .extractingPath("$.message")
                    .asString()
                    .contains("n'est pas proposée dans la session du " + todayProvider.today());
        }

        @ParameterizedTest(name = "{0}")
        @DisplayName("refuse une mesure invalide avec un message")
        @CsvSource(delimiter = '|', textBlock = """
                {"measuredValue": -1}                           | La mesure doit être positive ou nulle
                {"forceConformity": true}                       | La mesure est obligatoire
                {"measuredValue": 8, "forceConformity": "oui"}  | Le corps de la requête est absent ou invalide
                ''                                              | Le corps de la requête est absent ou invalide
                """)
        void rejectsInvalidMeasure(String body, String expectedMessage) {
            startSession.startToday();

            assertThat(review(card.id().value().toString(), body))
                    .hasStatus(HttpStatus.BAD_REQUEST)
                    .matches(respectsContract())
                    .bodyJson()
                    .extractingPath("$.message")
                    .isEqualTo(expectedMessage);
        }

        @Test
        @DisplayName("renvoie 404 sans corps pour une fiche inconnue")
        void givesNotFoundWithoutBody() {
            startSession.startToday();

            assertThat(review(UUID.randomUUID().toString(), "{\"measuredValue\": 8}"))
                    .hasStatus(HttpStatus.NOT_FOUND)
                    .matches(respectsContract())
                    .body()
                    .isEmpty();
        }

        @Test
        @DisplayName("refuse un identifiant qui n'est pas un UUID avec un 400")
        void rejectsMalformedCardId() {
            assertThat(review("not-a-uuid", "{\"measuredValue\": 8}"))
                    .hasStatus(HttpStatus.BAD_REQUEST)
                    .matches(respectsContract())
                    .bodyJson()
                    .extractingPath("$.message")
                    .isEqualTo("Le paramètre cardId est invalide");
        }

        private MvcTestResult review(String cardId, String body) {
            return mvc.patch().uri("/cards/{cardId}/review", cardId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body)
                    .exchange();
        }
    }
}
