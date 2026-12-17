package lv.bootcamp.shelter.task6;

import lv.bootcamp.shelter.model.Animal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Task 7: Mocking a dependency
 *
 * Practice:
 * - @Mock and @InjectMocks
 * - when(...).thenReturn(...)
 * - verify(...) and verify(..., never())
 * - Testing with mocked dependencies
 *
 * Instructions:
 * Write tests for IntakeService. The AnimalRepository is mocked — you control what it returns.
 * Focus on verifying that IntakeService calls the repository correctly.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("IntakeService")
class IntakeServiceTest {

    @Mock
    private AnimalRepository repository;

    @InjectMocks
    private IntakeService service;

    private final Animal buddy = new Animal("Buddy", "Dog", 3, true, LocalDate.of(2026, 1, 15));

    // ==================== intake() ====================

    @Nested
    @DisplayName("intake")
    class Intake {

        @Test
        @DisplayName("saves valid animal and returns it")
        void shouldSaveValidAnimal() {
            when(repository.save(buddy)).thenReturn(buddy);
            Animal result = service.intake(buddy);
            assertThat(result.getName()).isEqualTo("Buddy");
            verify(repository, times(1)).save(buddy);
            // TODO: Stub repository.save(buddy) to return buddy
            //   Hint: when(repository.save(buddy)).thenReturn(buddy);
            // TODO: Call service.intake(buddy)
            // TODO: Assert the returned animal has name "Buddy"
            // TODO: Verify that repository.save(buddy) was called exactly once
        }

        @Test
        @DisplayName("throws for null animal without calling repository")
        void shouldThrowForNullAnimal() {
            assertThrows(NullPointerException.class,
                    () -> service.intake(null));
            verify(repository, times(0)).save(any());
            // TODO: Call service.intake(null)
            // TODO: Assert it throws NullPointerException
            // TODO: Verify that repository.save(any()) was NEVER called
        }

        @Test
        @DisplayName("throws for invalid animal without calling repository")
        void shouldThrowForInvalidAnimal() {
            Animal invalidNameAnimal = new Animal("", "Dog", 3, true, LocalDate.now());
            assertThrows(IllegalArgumentException.class,
                    () -> service.intake(invalidNameAnimal));
            verify(repository, times(0)).save(any());
            // TODO: Create an Animal with blank name
            //   Animal invalid = new Animal("", "Dog", 3, true, LocalDate.now());
            // TODO: Assert that service.intake(invalid) throws IllegalArgumentException
            // TODO: Verify that repository.save(any()) was NEVER called
        }
    }

    // ==================== findByName() ====================

    @Nested
    @DisplayName("findByName")
    class FindByName {

        @Test
        @DisplayName("returns animal when repository finds it")
        void shouldReturnAnimalWhenFound() {
            when(repository.findByName("Buddy")).thenReturn(Optional.of(buddy));
            Animal result = service.findByName("Buddy");
            assertThat(result).extracting(Animal::getName).isEqualTo("Buddy");
            // TODO: Stub repository.findByName("Buddy") to return Optional.of(buddy)
            // TODO: Call service.findByName("Buddy")
            // TODO: Assert result is not null and name equals "Buddy"
        }

        @Test
        @DisplayName("returns null when repository does not find it")
        void shouldReturnNullWhenNotFound() {
            when(repository.findByName("Ghost")).thenReturn(Optional.empty());
            Animal result = service.findByName("Ghost");
            assertThat(result).isNull();
            // TODO: Stub repository.findByName("Ghost") to return Optional.empty()
            // TODO: Call service.findByName("Ghost")
            // TODO: Assert result is null
        }

        @Test
        @DisplayName("throws for blank name without calling repository")
        void shouldThrowForBlankName() {
            assertThrows(IllegalArgumentException.class,
                    () -> service.findByName(""));
            verify(repository, times(0)).findByName(any());
            // TODO: Call service.findByName("")
            // TODO: Assert it throws IllegalArgumentException
            // TODO: Verify repository.findByName(any()) was NEVER called
        }
    }

    // ==================== findBySpecies() ====================

    @Nested
    @DisplayName("findBySpecies")
    class FindBySpecies {

        @Test
        @DisplayName("returns list from repository for valid species")
        void shouldReturnAnimalsForValidSpecies() {
            when(repository.findBySpecies("Dog")).thenReturn(List.of(buddy));
            List<Animal> result = service.findBySpecies("Dog");
            assertThat(result).hasSize(1);
            assertThat(result).contains(buddy);
        }

        @Test
        @DisplayName("returns empty list for blank species without calling repository")
        void shouldReturnEmptyForBlankSpecies() {
            List<Animal> result = service.findBySpecies("");
            assertThat(result).isEmpty();
            verify(repository, times(0)).findBySpecies(any());
        }

        @Test
        @DisplayName("returns empty list for null species without calling repository")
        void shouldReturnEmptyForNullSpecies() {
            List<Animal> result = service.findBySpecies(null);
            assertThat(result).isEmpty();
            verify(repository, times(0)).findBySpecies(any());
        }
    }

    // ==================== count() ====================

    @Nested
    @DisplayName("count")
    class Count {

        @Test
        @DisplayName("returns the size of all animals from repository")
        void shouldReturnCountFromRepository() {
            Animal animal1 = new Animal("Marsel", "dog", 3, true, LocalDate.now());
            Animal animal2 = new Animal("Afanasy", "dog", 7, true, LocalDate.now());
            Animal animal3 = new Animal("Reda", "Cat", 9, true, LocalDate.now());
            when(repository.findAll()).thenReturn(List.of(animal1, animal2, animal3));
            int result = service.count();
            assertThat(result).isEqualTo(3);
        }

        @Test
        @DisplayName("returns 0 when repository is empty")
        void shouldReturnZeroWhenEmpty() {
            when(repository.findAll()).thenReturn(List.of());
            int result = service.count();
            assertThat(result).isEqualTo(0);
        }
    }
}
