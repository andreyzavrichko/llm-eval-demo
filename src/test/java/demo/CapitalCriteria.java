package demo;

import dev.langchain4j.test.judge.JudgeCriterion;

// Один ключ для одиночной проверки и для измерения pass rate.
final class CapitalCriteria {

    private CapitalCriteria() {}

    static JudgeCriterion[] forCase(GoldenCase test) {
        var must = JudgeCriterion.from("называет столицей " + test.expectedCapital());
        if (test.extraCriterion() == null) {
            return new JudgeCriterion[]{must};
        }
        return new JudgeCriterion[]{must, JudgeCriterion.from(test.extraCriterion())};
    }
}
