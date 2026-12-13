package fr.cleancode.backend.domain.card;

import fr.cleancode.backend.domain.metric.MetricCode;
import fr.cleancode.backend.domain.metric.Threshold;
import fr.cleancode.backend.domain.shared.InvalidValueException;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public record CardDefinition(ModulePath module, MetricCode metric, Threshold threshold, Set<Tag> tags) {

    public CardDefinition {
        if (module == null) {
            throw new InvalidValueException("Le module est obligatoire");
        }
        if (metric == null) {
            throw new InvalidValueException("La métrique est obligatoire");
        }
        if (threshold == null) {
            throw new InvalidValueException("Le seuil est obligatoire");
        }
        tags = tags == null ? Set.of() : Collections.unmodifiableSet(new LinkedHashSet<>(tags));
    }
}
