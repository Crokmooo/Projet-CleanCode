package fr.cleancode.backend.domain.metric;

public enum Comparison {
    AT_LEAST {
        @Override
        public boolean isRespectedBy(Measure measure, Threshold threshold) {
            return measure.value().compareTo(threshold.value()) >= 0;
        }
    },
    AT_MOST {
        @Override
        public boolean isRespectedBy(Measure measure, Threshold threshold) {
            return measure.value().compareTo(threshold.value()) <= 0;
        }
    };

    public abstract boolean isRespectedBy(Measure measure, Threshold threshold);
}
