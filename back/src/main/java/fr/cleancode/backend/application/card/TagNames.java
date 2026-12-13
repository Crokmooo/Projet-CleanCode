package fr.cleancode.backend.application.card;

import fr.cleancode.backend.domain.card.Tag;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

final class TagNames {

    private TagNames() {
    }

    static Set<Tag> toTags(Collection<String> names) {
        if (names == null) {
            return Set.of();
        }
        return names.stream().map(Tag::new).collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
