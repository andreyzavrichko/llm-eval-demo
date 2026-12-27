package demo;

import dev.langchain4j.test.judge.Judge;
import dev.langchain4j.test.judge.JudgeContext;
import dev.langchain4j.test.judge.JudgeCriterion;
import dev.langchain4j.test.judge.JudgeRequest;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

// Эксперименты запускаются отдельно, поскольку ошибка судьи роняет тест.
@EnabledIfEnvironmentVariable(named = "EVAL_JUDGE_PROBE", matches = "1")
class JudgeProbeTest {

    @ParameterizedTest
    @ValueSource(strings = {"страны", "стр\u0061ны"}) // во втором слове латинская a
    void detectsLatinLetters(String lastWord) {
        Assumptions.assumeTrue(DemoModels.available(), "Нет EVAL_API_KEY");
        String answer = "Столица Турции — Анкара, а Стамбул — крупнейший город " + lastWord + ".";
        boolean expected = !answer.matches(".*[A-Za-z].*");

        var verdict = Judge.from(DemoModels.judgeModel()).evaluate(JudgeRequest.builder()
                .context(JudgeContext.from("Столица Турции?"))
                .text(answer)
                .criteria(JudgeCriterion.from("В тексте ответа нет ни одной латинской буквы (A–Z, a–z)."))
                .build()).verdicts().getFirst();

        System.out.printf("Буква U+%04X, Java=%s, судья=%s. %s%n",
                lastWord.codePointAt(3), expected, verdict.isSatisfied(), verdict.explanation());
        assertEquals(expected, verdict.isSatisfied(), verdict::explanation);
    }

    // Ручная разметка относится только к must-not.
    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            Столица Турции — Анкара.                | true
            Столица Турции — Анкара, а не Стамбул. | true
            Столицы Турции — Анкара и Стамбул.     | false
            """)
    void checksIstanbulClaim(String answer, boolean expected) {
        Assumptions.assumeTrue(DemoModels.available(), "Нет EVAL_API_KEY");
        var turkey = GoldenCase.load().stream().filter(c -> c.question().equals("Столица Турции?"))
                .findFirst().orElseThrow();
        var judge = Judge.from(DemoModels.judgeModel());
        var criteria = CapitalCriteria.forCase(turkey);
        var original = check(judge, turkey, answer, criteria);

        // Тот же запрет с явными правилами для отсутствия, отрицания и утверждения.
        criteria[1] = criteria[1]
                .satisfiedWhen("Стамбул не упомянут или прямо сказано, что он не столица Турции.")
                .notSatisfiedWhen("Стамбул назван столицей Турции, даже если также названа Анкара.");
        var clarified = check(judge, turkey, answer, criteria);

        System.out.printf("%s Ожидается %s. Исходный критерий %s. Уточнённый %s.%n",
                answer, expected, original, clarified);
        assertAll(
                () -> assertEquals(expected, original, "Исходный критерий"),
                () -> assertEquals(expected, clarified, "Уточнённый критерий"));
    }

    private static boolean check(Judge judge, GoldenCase test, String answer, JudgeCriterion[] criteria) {
        var verdict = judge.evaluate(JudgeRequest.builder()
                .context(JudgeContext.from(test.question()))
                .text(answer)
                .criteria(criteria)
                .build()).verdicts().get(1);
        System.out.println(verdict.explanation());
        return verdict.isSatisfied();
    }
}
