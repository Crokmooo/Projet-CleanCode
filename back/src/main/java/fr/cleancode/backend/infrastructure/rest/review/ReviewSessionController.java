package fr.cleancode.backend.infrastructure.rest.review;

import fr.cleancode.backend.application.review.StartReviewSessionUseCase;
import fr.cleancode.backend.application.review.StartedReviewSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Optional;

@RestController
@RequestMapping("/review-sessions")
public class ReviewSessionController {

    private final StartReviewSessionUseCase startSession;

    public ReviewSessionController(StartReviewSessionUseCase startSession) {
        this.startSession = startSession;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewSessionResponse startSession(@RequestBody(required = false) ReviewSessionRequest request) {
        StartedReviewSession session = requestedDate(request)
                .map(startSession::startOn)
                .orElseGet(startSession::startToday);
        return ReviewSessionResponse.from(session);
    }

    private static Optional<LocalDate> requestedDate(ReviewSessionRequest request) {
        return Optional.ofNullable(request).map(ReviewSessionRequest::date);
    }
}
