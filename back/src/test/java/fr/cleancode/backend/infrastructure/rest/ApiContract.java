package fr.cleancode.backend.infrastructure.rest;

import com.atlassian.oai.validator.OpenApiInteractionValidator;
import com.atlassian.oai.validator.report.LevelResolver;
import com.atlassian.oai.validator.report.ValidationReport;
import org.springframework.test.web.servlet.ResultMatcher;

import static com.atlassian.oai.validator.mockmvc.OpenApiValidationMatchers.openApi;

public final class ApiContract {

    private static final OpenApiInteractionValidator RESPONSE_VALIDATOR = OpenApiInteractionValidator
            .createForSpecificationUrl("Swagger.yaml")
            .withResolveCombinators(true)
            .withLevelResolver(LevelResolver.create()
                    .withLevel("validation.request", ValidationReport.Level.IGNORE)
                    .build())
            .build();

    private ApiContract() {
    }

    public static ResultMatcher respectsContract() {
        return openApi().isValid(RESPONSE_VALIDATOR);
    }
}
