package lv.bootcamp.shelter.animal;

import lv.bootcamp.shelter.model.Animal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
@DisplayName("Animal methods")
public class AnimalTest {

    private final Animal buddy = new Animal("Buddy", "Dog", 3, true, LocalDate.now());
    Animal sameBuddy = new Animal("Buddy", "Dog", 3, true, LocalDate.now());

    @Test
    @DisplayName("equals must return the same object")
    void shouldReturnSameObject() {
        assertEquals(buddy, sameBuddy);
    }

    @Test
    @DisplayName("hashCode: equal animals have same hashCode")
    void shouldReturnSameHashCode() {
        assertEquals(buddy.hashCode(), sameBuddy.hashCode());
    }
}

