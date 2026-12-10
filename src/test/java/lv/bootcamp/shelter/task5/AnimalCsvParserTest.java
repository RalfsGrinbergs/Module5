package lv.bootcamp.shelter.task5;

import lv.bootcamp.shelter.model.Animal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Task 5: Nested test classes for CSV parsing
 * <p>
 * Practice:
 * - @Nested to organize by scenario
 * - @DisplayName for readable output
 * - Testing Optional results (isPresent, isEmpty)
 * - Testing file I/O with temp files
 * <p>
 * Instructions:
 * Write tests for AnimalCsvParser. Use @Nested classes to group tests by scenario.
 * For file-based tests, use Files.createTempFile() and Files.writeString() to create test data.
 */
@DisplayName("AnimalCsvParser")
class AnimalCsvParserTest {

    private AnimalCsvParser parser;

    @BeforeEach
    void setUp() {
        parser = new AnimalCsvParser();
    }

    // ==================== parseRow tests ====================

    @Nested
    @DisplayName("When parsing valid rows")
    class ValidRows {

        @Test
        @DisplayName("parses a complete row into an Animal")
        void shouldParseCompleteRow() {
            var parse = parser.parseRow("Buddy,Dog,3,true,2026-01-15");
            assertThat(parse).isPresent();
            assertThat(parse.get())
                    .extracting(Animal::getName, Animal::getSpecies, Animal::getAge)
                    .contains("Buddy", "Dog", 3);
        }

        @Test
        @DisplayName("trims whitespace from fields")
        void shouldTrimWhitespace() {
            Optional<Animal> parse = parser.parseRow("  Buddy , Dog , 3 , true , 2026-01-15 ");
            assertThat(parse.get()).extracting(Animal::getName).isEqualTo("Buddy");
        }

        @Test
        @DisplayName("parses vaccinated=false correctly")
        void shouldParseFalseVaccination() {
            Optional<Animal> parse = parser.parseRow("Buddy,Dog,3,false,2026-01-15 ");
            assertThat(parse.get()).extracting(Animal::isVaccinated).isEqualTo(false);
        }
    }

    @Nested
    @DisplayName("When parsing malformed rows")
    class MalformedRows {

        @Test
        @DisplayName("returns empty for null input")
        void shouldReturnEmptyForNull() {
            Optional<Animal> parse = parser.parseRow(null);
            assertThat(parse).isEmpty();
        }

        @Test
        @DisplayName("returns empty for blank input")
        void shouldReturnEmptyForBlank() {
            Optional<Animal> parse = parser.parseRow("   ");
            assertThat(parse).isEmpty();
        }

        @Test
        @DisplayName("returns empty when row has fewer than 5 fields")
        void shouldReturnEmptyForTooFewFields() {
            Optional<Animal> parse = parser.parseRow("Buddy,Dog,3");
            assertThat(parse).isEmpty();
        }

        @Test
        @DisplayName("returns empty when name is missing")
        void shouldReturnEmptyForMissingName() {
            Optional<Animal> parse = parser.parseRow(",Dog,3,true,2026-01-15");
            assertThat(parse).isEmpty();
        }
        @Test
        @DisplayName("returns empty when species is missing")
        void shouldReturnEmptyForMissingSpecies() {
            Optional<Animal> parse = parser.parseRow("Max,,3,true,2026-01-15");
            assertThat(parse).isEmpty();
        }

        @Test
        @DisplayName("returns empty when age is not a number")
        void shouldReturnEmptyForBadAge() {
            Optional<Animal> parse = parser.parseRow("Buddy,Dog,old,true,2026-01-15");
            assertThat(parse).isEmpty();
        }

        @Test
        @DisplayName("returns empty when age is negative")
        void shouldReturnEmptyForNegativeAge() {
            Optional<Animal> parse = parser.parseRow("Buddy,Dog,-3,true,2026-01-15");
            assertThat(parse).isEmpty();
        }

        @Test
        @DisplayName("returns empty when date is invalid")
        void shouldReturnEmptyForBadDate() {
            Optional<Animal> parse = parser.parseRow("Buddy,Dog,3,true,not-a-date");
            assertThat(parse).isEmpty();
        }
    }

    @Nested
    @DisplayName("When handling edge cases")
    class EdgeCases {

        @Test
        @DisplayName("handles vaccinated field as any non-true string → false")
        void shouldTreatNonTrueAsFalse() {
            Optional<Animal> parse = parser.parseRow("Buddy,Dog,3,maybe,2026-01-15");
            assertThat(parse.get()).extracting(Animal::isVaccinated).isEqualTo(false);
        }

        @Test
        @DisplayName("handles age 0 as valid")
        void shouldAcceptAgeZero() {
            Optional<Animal> parse = parser.parseRow("Buddy,Dog,0,true,2026-01-15");
            assertThat(parse).isPresent();
            assertThat(parse.get()).extracting(Animal::getAge).isEqualTo(0);
        }
    }

    // ==================== parseFile tests ====================

    @Nested
    @DisplayName("When parsing a CSV file")
    class ParseFile {

        @Test
        @DisplayName("parses valid rows and counts skipped rows")
        void shouldParseFileAndCountSkipped() throws IOException {
            String content = """
                    name,species,age,vaccinated,intakeDate
                    Buddy,Dog,3,true,2026-01-15
                    Luna,Cat,2,true,2026-01-16
                    Lupa,Cat,6,true,2026-01-16
                    Max,Dog,badAge,false,2026-01-18""";
            Path tempFile = Files.createTempFile("test-intake", ".csv");
            Files.writeString(tempFile, content, StandardCharsets.UTF_8);
            var parse = parser.parseFile(tempFile);
            assertThat(parse.animals()).hasSize(3);
            assertThat(parse.skippedRows()).isEqualTo(1);
            Files.deleteIfExists(tempFile);
        }

        @Test
        @DisplayName("returns empty result for file with only a header")
        void shouldReturnEmptyForHeaderOnly() throws IOException {
            Path tempFile = Files.createTempFile("test-intake", ".csv");
            Files.writeString(tempFile, "name,species,age,vaccinated,intakeDate");
            var result = parser.parseFile(tempFile);
            assertThat(result.animals()).isEmpty();
            assertThat(result.skippedRows()).isEqualTo(0);
        }

        @Test
        @DisplayName("throws IOException for non-existent file")
        void shouldThrowForMissingFile() {
            assertThrows(IOException.class, () -> parser.parseFile(Path.of("does-not-exist.csv")));
        }
    }
}
