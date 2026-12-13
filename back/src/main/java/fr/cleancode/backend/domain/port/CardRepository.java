package fr.cleancode.backend.domain.port;

import fr.cleancode.backend.domain.card.CardId;
import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.user.OwnerId;

import java.util.List;
import java.util.Optional;

public interface CardRepository {

    void save(ReviewCard card);

    Optional<ReviewCard> findByOwnerAndId(OwnerId owner, CardId id);

    List<ReviewCard> findAllByOwner(OwnerId owner);
}
