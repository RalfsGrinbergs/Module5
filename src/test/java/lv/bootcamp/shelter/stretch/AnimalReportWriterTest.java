package lv.bootcamp.shelter.stretch;

import lv.bootcamp.shelter.model.Animal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Stretch goal: Testing file output
 *
 * Practice:
 * - Writing to temp files and reading them back
 * - String content assertions
 * - Cleanup with Files.deleteIfExists
 *
 * Instructions:
 * These tests verify that AnimalReportWriter produces correct output.
 * This task is optional — attempt it after completing tasks 1–6.
 */
@DisplayName("AnimalReportWriter (stretch)")
class AnimalReportWriterTest {

    private final AnimalReportWriter writer = new AnimalReportWriter();

    @Test
    @DisplayName("writes report file that contains total count")
    void shouldWriteTotalCount() throws IOException {
        Animal animal1 = new Animal("Marsel", "Dog", 3, true, LocalDate.now());
        Animal animal2 = new Animal("Afanasy", "Cat", 4, true, LocalDate.now());
        Animal animal3 = new Animal("Reda", "Bird", 5, true, LocalDate.now());
        List<Animal> animals = List.of(animal1, animal2, animal3);
        Path output = Files.createTempFile("report-test", ".txt");
        writer.writeReport(animals, output);
        String content = Files.readString(output, StandardCharsets.UTF_8);
        assertThat(content).contains("Total animals: 3");
        Files.deleteIfExists(output);
    }

    @Test
    @DisplayName("writes per-species breakdown in alphabetical order")
    void shouldWriteSpeciesBreakdown() throws IOException {
        Animal dog = new Animal("Marsel", "dog", 2, true, LocalDate.now());
        Animal cat = new Animal("Persy","cat", 8, false, LocalDate.now());
        Path output = Files.createTempFile("report-test", ".txt");
        writer.writeReport(List.of(dog, cat), output);
        String content = Files.readString(output, StandardCharsets.UTF_8);
        assertThat(content).containsSubsequence("cat:", "dog:")
                .contains("1 vaccinated");
        Files.deleteIfExists(output);
    }

    @Test
    @DisplayName("writes oldest animal per species")
    void shouldWriteOldestPerSpecies() throws IOException {
        Animal bella = new Animal("Bella", "Dog", 3, true, LocalDate.now());
        Animal max = new Animal("Max", "Dog", 5, true, LocalDate.now());
        Path output = Files.createTempFile("report-test", ".txt");
        writer.writeReport(List.of(bella,max), output);
        String content = Files.readString(output, StandardCharsets.UTF_8);
        assertThat(content).contains("Dog: Max (age 5)");
        Files.deleteIfExists(output);
    }
}
