package lv.bootcamp.shelter.task4;

import lv.bootcamp.shelter.model.Animal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
/**
 * Task 4: Collection and sorting tests
 *
 * Practice:
 * - AssertJ list assertions (extracting, containsExactly)
 * - Testing sort order
 * - Testing null/empty input handling
 *
 * Instructions:
 * Write tests for AnimalSorter. Use AssertJ's extracting() and containsExactly()
 * to verify the order of results.
 */
@DisplayName("AnimalSorter")
class AnimalSorterTest {

    private AnimalSorter sorter;

    private Animal buddy;
    private Animal luna;
    private Animal max;
    private Animal bella;

    @BeforeEach
    void setUp() {
        sorter = new AnimalSorter();
        buddy = new Animal("Buddy", "Dog", 3, true, LocalDate.of(2026, 1, 15));
        luna = new Animal("Luna", "Cat", 2, true, LocalDate.of(2026, 1, 10));
        max = new Animal("Max", "Dog", 5, false, LocalDate.of(2026, 1, 20));
        bella = new Animal("Bella", "Cat", 1, true, LocalDate.of(2026, 1, 5));
    }

    // --- sortByAge ---

    @Test
    @DisplayName("sortByAge: returns animals ordered youngest to oldest")
    void shouldSortByAgeAscending() {
        List<Animal> sortByAgeList = List.of(buddy, luna, max, bella);
        List<Animal> result = sorter.sortByAge(sortByAgeList);
        assertThat(result).extracting(Animal::getName).containsExactly("Bella", "Luna", "Buddy", "Max");
    }

    @Test
    @DisplayName("sortByAge: returns empty list for null input")
    void shouldReturnEmptyForNullInput() {
        List<Animal> result = sorter.sortByAge(null);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("sortByAge: returns empty list for empty input")
    void shouldReturnEmptyForEmptyInput() {
        List<Animal> result = sorter.sortByAge(List.of());
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("sortByAge: does not modify the original list")
    void shouldNotModifyOriginalList() {
        List<Animal> animals = new ArrayList<>();
        animals.add(buddy);
        animals.add(luna);
        animals.add(max);
        animals.add(bella);
        sorter.sortByAge(animals);
        assertThat(animals).containsExactly(buddy, luna, max, bella);
    }

    // --- sortByName ---

    @Test
    @DisplayName("sortByName: returns animals in alphabetical order")
    void shouldSortByNameAlphabetically() {
        List<Animal> sortedByName = sorter.sortByName(List.of(buddy, luna, max, bella));
        assertThat(sortedByName).containsExactly(bella, buddy, luna, max);
    }

    @Test
    @DisplayName("sortByName: is case-insensitive")
    void shouldSortNamesCaseInsensitively() {
        Animal animalLowerCase = new Animal("Marsel", "Dog", 3, true, LocalDate.now());
        Animal animalUpperCase = new Animal("afanasy", "dog", 3, true, LocalDate.now());
        List<Animal> sorted = sorter.sortByName(List.of(animalLowerCase, animalUpperCase));
        assertThat(sorted).containsExactly(animalUpperCase, animalLowerCase);
    }

    @Test
    @DisplayName("sortByName: returns empty list for null animals")
    void shouldReturnEmptyListForNullAnimals() {
        List<Animal> result = sorter.sortByName(null);
        assertThat(result).isEmpty();
    }

    // --- sortByIntakeDate ---

    @Test
    @DisplayName("sortByIntakeDate: returns animals from earliest to latest")
    void shouldSortByIntakeDateAscending() {
        List<Animal> sortByDate = sorter.sortByIntakeDate(List.of(buddy, luna, max, bella));
        assertThat(sortByDate).containsExactly(bella, luna, buddy, max);
    }
    @Test
    @DisplayName("sortByIntakeDate: returns empty list for null animals")
    void shouldReturnEmptyList() {
        List<Animal> sortByDate = sorter.sortByIntakeDate(null);
        assertThat(sortByDate).isEmpty();
    }

    // --- sortBySpeciesThenAgeDescending ---

    @Test
    @DisplayName("sortBySpeciesThenAgeDescending: groups by species then orders by age desc")
    void shouldSortBySpeciesThenAgeDesc() {
        List<Animal> sorted = sorter.sortBySpeciesThenAgeDescending(List.of(buddy, luna, max, bella));
        assertThat(sorted).extracting(Animal::getName).containsExactly("Luna", "Bella", "Max", "Buddy");
    }

    @Test
    @DisplayName("sortBySpeciesThenAgeDescending: returns empty list  when animal is null")
    void shouldReturnEmptyListWhenAnimalIsNull() {
        List<Animal> result = sorter.sortBySpeciesThenAgeDescending(null);
        assertThat(result).isEmpty();
    }
}
