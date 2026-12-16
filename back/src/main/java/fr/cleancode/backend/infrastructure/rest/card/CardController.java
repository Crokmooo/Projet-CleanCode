package fr.cleancode.backend.infrastructure.rest.card;

import fr.cleancode.backend.application.card.ListCardsUseCase;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/cards")
public class CardController {

    private final ListCardsUseCase listCards;

    public CardController(ListCardsUseCase listCards) {
        this.listCards = listCards;
    }

    @GetMapping
    public List<CardResponse> listCards(@RequestParam(required = false) List<String> tags) {
        return listCards.listTaggedWithAnyOf(tags).stream().map(CardResponse::from).toList();
    }
}
