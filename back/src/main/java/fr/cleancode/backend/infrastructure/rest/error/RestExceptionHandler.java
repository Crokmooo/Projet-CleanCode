package fr.cleancode.backend.infrastructure.rest.error;

import fr.cleancode.backend.application.review.ReviewSessionAlreadyStartedException;
import fr.cleancode.backend.domain.shared.DomainException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(DomainException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleBrokenDomainRule(DomainException exception) {
        return new ErrorResponse(exception.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleUnreadableBody() {
        return new ErrorResponse("Le corps de la requête est absent ou invalide");
    }

    @ExceptionHandler(ReviewSessionAlreadyStartedException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleSessionAlreadyStarted(ReviewSessionAlreadyStartedException exception) {
        return new ErrorResponse(exception.getMessage());
    }
}
