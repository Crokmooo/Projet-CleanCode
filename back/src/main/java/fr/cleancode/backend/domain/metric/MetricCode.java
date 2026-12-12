package fr.cleancode.backend.domain.metric;

public enum MetricCode {
    TEST_COVERAGE("Couverture de test", "%", Comparison.AT_LEAST),
    CYCLOMATIC_COMPLEXITY("Complexité cyclomatique maximale", "", Comparison.AT_MOST),
    FUNCTION_LENGTH("Longueur maximale d'une fonction", "lignes", Comparison.AT_MOST),
    PARAMETER_COUNT("Nombre maximal de paramètres d'une fonction", "", Comparison.AT_MOST),
    DUPLICATION_RATE("Taux de duplication", "%", Comparison.AT_MOST);

    private final String label;
    private final String unit;
    private final Comparison comparison;

    MetricCode(String label, String unit, Comparison comparison) {
        this.label = label;
        this.unit = unit;
        this.comparison = comparison;
    }

    public String label() {
        return label;
    }

    public String unit() {
        return unit;
    }

    public Comparison comparison() {
        return comparison;
    }
}
