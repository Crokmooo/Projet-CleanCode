package fr.cleancode.backend.domain.metric;

import fr.cleancode.backend.domain.shared.InvalidValueException;

import java.math.BigDecimal;

public record Measure(BigDecimal value) {

    public Measure {
        if (value == null) {
            throw new InvalidValueException("La mesure est obligatoire");
        }
        if (value.signum() < 0) {
            throw new InvalidValueException("La mesure doit être positive ou nulle");
        }
    }
}
