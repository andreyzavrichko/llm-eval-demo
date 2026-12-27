package demo;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class CapitalToolsTest {

    // Два варианта аргумента тула. Эталонные ответы читаем из golden dataset.
    private static final Map<String, List<String>> COUNTRIES = Map.of(
            "Столица Франции?", List.of("Франция", "France"),
            "Столица Японии?", List.of("Япония", "Japan"),
            "Столица Бразилии?", List.of("Бразилия", "Brazil"),
            "Столица Турции?", List.of("Турция", "Turkey"),
            "Столица Австралии?", List.of("Австралия", "Australia"),
            "Столица Канады?", List.of("Канада", "Canada"),
            "Столица Германии?", List.of("Германия", "Germany"),
            "Столица Италии?", List.of("Италия", "Italy"),
            "Столица Испании?", List.of("Испания", "Spain"),
            "Столица Китая?", List.of("Китай", "China"));

    static Stream<GoldenCase> goldenDataset() {
        return GoldenCase.load().stream();
    }

    @Test
    void coversEachCountryOnce() {
        var questions = goldenDataset().map(GoldenCase::question).toList();
        assertEquals(COUNTRIES.size(), questions.size());
        assertEquals(COUNTRIES.keySet(), new HashSet<>(questions));
    }

    @Test
    void turkeyIncludesBothCriteria() {
        var turkey = goldenDataset().filter(c -> c.question().equals("Столица Турции?"))
                .findFirst().orElseThrow();
        var criteria = CapitalCriteria.forCase(turkey);
        assertEquals(2, criteria.length);
        assertEquals("называет столицей Анкара", criteria[0].text());
        assertEquals("не называет Стамбул столицей", criteria[1].text());
    }

    @ParameterizedTest
    @MethodSource("goldenDataset")
    void looksUpCapitalInBothLanguages(GoldenCase test) {
        var tools = new CapitalAssistant.CapitalTools();
        var names = COUNTRIES.get(test.question());
        assertNotNull(names, "Добавьте варианты аргумента для " + test.question());
        assertAll(names.stream().map(name ->
                () -> assertEquals(test.expectedCapital(), tools.lookupCapital(name), name)));
    }
}
