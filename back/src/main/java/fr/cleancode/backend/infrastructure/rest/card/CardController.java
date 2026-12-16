package fr.cleancode.backend.infrastructure.rest.card;

import fr.cleancode.backend.application.card.CreateCardUseCase;
import fr.cleancode.backend.application.card.ListCardsUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/cards")
public class CardController {

    private final ListCardsUseCase listCards;
    private final CreateCardUseCase createCard;

    public CardController(ListCardsUseCase listCards, CreateCardUseCase createCard) {
        this.listCards = listCards;
        this.createCard = createCard;
    }

    @GetMapping
    public List<CardResponse> listCards(@RequestParam(required = false) List<String> tags) {
        return listCards.listTaggedWithAnyOf(tags).stream().map(CardResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CardResponse createCard(@RequestBody CreateCardRequest request) {
        return CardResponse.from(createCard.create(request.toCommand()));
    }
}
