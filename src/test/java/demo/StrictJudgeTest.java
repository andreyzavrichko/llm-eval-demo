package demo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StrictJudgeTest {

    @Test
    void acceptsWrongCapitalIfTheKeyIsWrong() {
        // Искусственная ошибка разметки вне датасета. Судья не видит вопрос.
        var mislabeled = new GoldenCase("Столица Турции?", "Стамбул", null);
        assertTrue(SimpleEval.strictJudge(mislabeled.expectedCapital(), "Стамбул"));
        assertFalse(SimpleEval.strictJudge("Анкара", "Стамбул"));
    }

    @Test
    void acceptsWrongUnitEvenWithACorrectKey() {
        // Как обозначается мегаватт? Из-за equalsIgnoreCase проходит и милливатт.
        assertTrue(SimpleEval.strictJudge("МВт", "мВт"));
    }

    @Test
    void rejectsCorrectCapitalInASentence() {
        assertFalse(SimpleEval.strictJudge("Анкара", "Столица Турции — Анкара, а не Стамбул."));
    }
}
