package fr.cleancode.backend.infrastructure.persistence;

import fr.cleancode.backend.domain.port.ReviewSessionRepository;
import fr.cleancode.backend.domain.session.ReviewSession;
import fr.cleancode.backend.domain.user.OwnerId;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryReviewSessionRepository implements ReviewSessionRepository {

    private final Map<SessionKey, ReviewSession> sessions = new HashMap<>();

    @Override
    public synchronized void save(ReviewSession session) {
        sessions.put(new SessionKey(session.owner(), session.date()), session);
    }

    @Override
    public synchronized Optional<ReviewSession> findByOwnerAndDate(OwnerId owner, LocalDate date) {
        return Optional.ofNullable(sessions.get(new SessionKey(owner, date)));
    }

    private record SessionKey(OwnerId owner, LocalDate date) {
    }
}
