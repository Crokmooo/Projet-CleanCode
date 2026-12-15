package fr.cleancode.backend.infrastructure.config;

import fr.cleancode.backend.application.card.CreateCardUseCase;
import fr.cleancode.backend.application.card.ListCardsUseCase;
import fr.cleancode.backend.application.metric.ListMetricsUseCase;
import fr.cleancode.backend.application.port.CurrentUserProvider;
import fr.cleancode.backend.application.port.TodayProvider;
import fr.cleancode.backend.application.review.EvaluateMeasureUseCase;
import fr.cleancode.backend.application.review.StartReviewSessionUseCase;
import fr.cleancode.backend.application.review.SubmitReviewUseCase;
import fr.cleancode.backend.domain.port.CardRepository;
import fr.cleancode.backend.domain.port.ReviewSessionRepository;
import fr.cleancode.backend.infrastructure.clock.SystemTodayProvider;
import fr.cleancode.backend.infrastructure.persistence.InMemoryCardRepository;
import fr.cleancode.backend.infrastructure.persistence.InMemoryReviewSessionRepository;
import fr.cleancode.backend.infrastructure.user.DefaultUserProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class BeanConfiguration {

    @Bean
    CardRepository cardRepository() {
        return new InMemoryCardRepository();
    }

    @Bean
    ReviewSessionRepository reviewSessionRepository() {
        return new InMemoryReviewSessionRepository();
    }

    @Bean
    TodayProvider todayProvider() {
        return new SystemTodayProvider(Clock.systemDefaultZone());
    }

    @Bean
    CurrentUserProvider currentUserProvider() {
        return new DefaultUserProvider();
    }

    @Bean
    ListMetricsUseCase listMetricsUseCase() {
        return new ListMetricsUseCase();
    }

    @Bean
    CreateCardUseCase createCardUseCase(CardRepository cardRepository, CurrentUserProvider currentUserProvider) {
        return new CreateCardUseCase(cardRepository, currentUserProvider);
    }

    @Bean
    ListCardsUseCase listCardsUseCase(CardRepository cardRepository, CurrentUserProvider currentUserProvider) {
        return new ListCardsUseCase(cardRepository, currentUserProvider);
    }

    @Bean
    StartReviewSessionUseCase startReviewSessionUseCase(CardRepository cardRepository,
                                                        ReviewSessionRepository reviewSessionRepository,
                                                        CurrentUserProvider currentUserProvider,
                                                        TodayProvider todayProvider) {
        return new StartReviewSessionUseCase(cardRepository, reviewSessionRepository, currentUserProvider, todayProvider);
    }

    @Bean
    EvaluateMeasureUseCase evaluateMeasureUseCase(CardRepository cardRepository, CurrentUserProvider currentUserProvider) {
        return new EvaluateMeasureUseCase(cardRepository, currentUserProvider);
    }

    @Bean
    SubmitReviewUseCase submitReviewUseCase(CardRepository cardRepository,
                                            ReviewSessionRepository reviewSessionRepository,
                                            CurrentUserProvider currentUserProvider,
                                            TodayProvider todayProvider) {
        return new SubmitReviewUseCase(cardRepository, reviewSessionRepository, currentUserProvider, todayProvider);
    }
}
