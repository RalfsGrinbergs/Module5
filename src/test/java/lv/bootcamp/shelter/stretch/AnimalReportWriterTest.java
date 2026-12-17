package lv.bootcamp.shelter.stretch;

import lv.bootcamp.shelter.model.Animal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.spy;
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
    private final Animal bella = new Animal("Bella", "Dog", 3, true, LocalDate.now());
    private final Animal max = new Animal("Max", "Dog", 5, true, LocalDate.now());
    private final Animal reda = new Animal("Reda", "Cat", 5, true, LocalDate.now());
    private final AnimalReportWriter writer = new AnimalReportWriter();

    @TempDir
    private Path tempFolder;

    private Path outputPath;

    @BeforeEach
    void prepare() throws IOException {
        outputPath = tempFolder.resolve("output-path.txt");
        Files.createFile(outputPath);
    }

    @Test
    @DisplayName("writes report file that contains total count")
    void shouldWriteTotalCount() throws IOException {
        List<Animal> animals = List.of(max, bella, reda);
        writer.writeReport(animals, outputPath);
        String content = Files.readString(outputPath, StandardCharsets.UTF_8);
        assertThat(content).contains("Total animals: 3");
    }

    @Test
    @DisplayName("writes per-species breakdown in alphabetical order")
    void shouldWriteSpeciesBreakdown() throws IOException {
        writer.writeReport(List.of(max, reda), outputPath);
        String content = Files.readString(outputPath, StandardCharsets.UTF_8);
        assertThat(content).containsSubsequence("Cat:", "Dog:")
                .contains("1 vaccinated");
    }

    @Test
    @DisplayName("writes oldest animal per species")
    void shouldWriteOldestPerSpecies() throws IOException {
        writer.writeReport(List.of(bella,max), outputPath);
        String content = Files.readString(outputPath, StandardCharsets.UTF_8);
        assertThat(content).contains("Dog: Max (age 5)");
    }

    @Test
    @DisplayName("Verify write was called once")
    void shouldVerifyThatWriteCalledOnce() throws IOException {
        AnimalReportWriter spyWriter = spy(new AnimalReportWriter());
        spyWriter.writeReport(List.of(max, bella, reda), outputPath);
        verify(spyWriter, times(1)).writeReport(List.of(max, bella, reda), outputPath);
    }

    @Test
    @DisplayName("write grouped report content")
    void shouldWriteGroupedReportContent() throws IOException {
        List<Animal> animals = List.of(max, bella, reda);
        writer.writeReport(animals, outputPath);
        String report = Files.readString(outputPath);
        assertThat(report.lines()
                .filter(line -> line.contains(" total, "))
                .toList())
                .containsExactly(
                        "Cat: 1 total, 1 vaccinated",
                        "Dog: 2 total, 2 vaccinated");
    }
}
