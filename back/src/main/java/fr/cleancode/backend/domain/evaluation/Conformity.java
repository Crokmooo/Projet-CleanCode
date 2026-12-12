package fr.cleancode.backend.domain.evaluation;

import fr.cleancode.backend.domain.level.Level;

public enum Conformity {
    CONFORM {
        @Override
        public Level applyTo(Level level) {
            return level.next();
        }
    },
    MINOR_DEVIATION {
        @Override
        public Level applyTo(Level level) {
            return level.previous();
        }
    },
    MAJOR_DEVIATION {
        @Override
        public Level applyTo(Level level) {
            return level.reset();
        }
    };

    public abstract Level applyTo(Level level);
}
