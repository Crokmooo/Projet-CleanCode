package fr.cleancode.backend.domain.metric;

import fr.cleancode.backend.domain.shared.InvalidValueException;

import java.math.BigDecimal;

public record Threshold(BigDecimal value) {

    public Threshold {
        if (value == null) {
            throw new InvalidValueException("Le seuil est obligatoire");
        }
        if (value.signum() <= 0) {
            throw new InvalidValueException("Le seuil doit être strictement positif");
        }
    }
}
