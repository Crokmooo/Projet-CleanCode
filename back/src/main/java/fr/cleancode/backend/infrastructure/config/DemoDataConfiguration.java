package fr.cleancode.backend.infrastructure.config;

import fr.cleancode.backend.application.port.CurrentUserProvider;
import fr.cleancode.backend.application.port.TodayProvider;
import fr.cleancode.backend.domain.port.CardRepository;
import fr.cleancode.backend.infrastructure.persistence.InMemoryDemoData;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoDataConfiguration {

    @Bean
    ApplicationRunner demoCardsLoader(CardRepository cardRepository, CurrentUserProvider currentUserProvider,
                                      TodayProvider todayProvider) {
        return arguments -> InMemoryDemoData.cardsOf(currentUserProvider.currentUser(), todayProvider.today())
                .forEach(cardRepository::save);
    }
}
