package fr.cleancode.backend.infrastructure.config;

import fr.cleancode.backend.infrastructure.rest.review.CardReviewController;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@WebMvcTest(CardReviewController.class)
@Import({BeanConfiguration.class, WebCorsConfiguration.class})
@DisplayName("CORS")
class WebCorsConfigurationTest {

    private static final String FRONT_ORIGIN = "http://localhost:3000";

    @Autowired
    private MockMvcTester mvc;

    @ParameterizedTest(name = "{0}")
    @DisplayName("autorise les méthodes du contrat depuis n'importe quelle origine")
    @ValueSource(strings = {"GET", "POST", "PATCH"})
    void allowsContractMethodsFromAnyOrigin(String method) {
        assertThat(mvc.options().uri("/cards/{cardId}/review", UUID.randomUUID())
                .header(HttpHeaders.ORIGIN, FRONT_ORIGIN)
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, method)
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, HttpHeaders.CONTENT_TYPE))
                .hasStatusOk()
                .hasHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "*")
                .headers()
                .hasHeaderSatisfying(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS,
                        values -> assertThat(String.join(",", values)).contains(method));
    }

    @Test
    @DisplayName("refuse une méthode absente du contrat")
    void rejectsMethodOutsideContract() {
        assertThat(mvc.options().uri("/cards/{cardId}/review", UUID.randomUUID())
                .header(HttpHeaders.ORIGIN, FRONT_ORIGIN)
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "DELETE"))
                .hasStatus4xxClientError();
    }
}
