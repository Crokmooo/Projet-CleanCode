package fr.cleancode.backend.infrastructure.rest.review;

import fr.cleancode.backend.application.port.CurrentUserProvider;
import fr.cleancode.backend.application.port.TodayProvider;
import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.port.CardRepository;
import fr.cleancode.backend.infrastructure.config.BeanConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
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

@WebMvcTest(ReviewSessionController.class)
@Import(BeanConfiguration.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@DisplayName("POST /review-sessions")
class ReviewSessionControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private CurrentUserProvider currentUserProvider;

    @Autowired
    private TodayProvider todayProvider;

    @Test
    @DisplayName("sans corps ni Content-Type, démarre la session du jour avec les fiches dues")
    void startsTodaySessionWithoutBody() {
        ReviewCard card = complexityCardOf(currentUserProvider.currentUser(), "back");
        cardRepository.save(card);

        assertThat(mvc.post().uri("/review-sessions"))
                .hasStatus(HttpStatus.CREATED)
                .matches(respectsContract())
                .bodyJson()
                .isLenientlyEqualTo("""
                        {
                          "date": "%s",
                          "cards": [{"id": "%s", "level": "LEVEL_1", "tags": ["back"], "lastReviewDate": null}]
                        }
                        """.formatted(todayProvider.today(), card.id().value()));
    }

    @ParameterizedTest(name = "{0}")
    @DisplayName("sans date dans le corps, prend la date du jour")
    @ValueSource(strings = {"{}", "{\"date\": null}"})
    void defaultsToToday(String body) {
        assertThat(startSession(body))
                .hasStatus(HttpStatus.CREATED)
                .matches(respectsContract())
                .bodyJson()
                .extractingPath("$.date")
                .isEqualTo(todayProvider.today().toString());
    }

    @Test
    @DisplayName("prend la date demandée")
    void usesRequestedDate() {
        assertThat(startSession("{\"date\": \"2026-12-25\"}"))
                .hasStatus(HttpStatus.CREATED)
                .matches(respectsContract())
                .bodyJson()
                .extractingPath("$.date")
                .isEqualTo("2026-12-25");
    }

    @Test
    @DisplayName("renvoie 409 si une session existe déjà pour cette date")
    void rejectsSecondSessionOnSameDate() {
        startSession("{\"date\": \"2026-12-25\"}");

        assertThat(startSession("{\"date\": \"2026-12-25\"}"))
                .hasStatus(HttpStatus.CONFLICT)
                .matches(respectsContract())
                .bodyJson()
                .extractingPath("$.message")
                .isEqualTo("Une session de revue existe déjà pour le 2026-12-25");
    }

    @Test
    @DisplayName("refuse une date mal formée avec un 400")
    void rejectsMalformedDate() {
        assertThat(startSession("{\"date\": \"25/12/2026\"}"))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson()
                .extractingPath("$.message")
                .isEqualTo("Le corps de la requête est absent ou invalide");
    }

    private MvcTestResult startSession(String body) {
        return mvc.post().uri("/review-sessions").contentType(MediaType.APPLICATION_JSON).content(body).exchange();
    }
}
