package commons;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;

import java.util.ArrayList;
import java.util.List;

class CollectionTest {

    Collection collection1;
    Collection collection2;
    List<Note> books;

    @BeforeEach
    public void set(){
        books = new ArrayList<>();
        books.add(new Note("Harry Potter", "Ipso lorem etc."));
        books.add(new Note("Lord of the rings", "You shall not pass!"));
        collection1 = new Collection("Books");
        collection2 = new Collection("Cooking recipes");
    }

    @Test
    public void checkConstructor() {
        assertEquals("Books", collection1.getName());
    }

    @Test
    public void checkSetters() {
        collection2.setName("Books");
        assertEquals(collection1, collection2);
    }

    @Test
    public void checkNotEquals() {
        assertNotEquals(collection1, collection2);
    }

    @Test
    public void equalsHashcode() {
        var n2 = new Collection("Books");
        assertEquals(collection1.hashCode(), n2.hashCode());
    }

    @Test
    public void notEqualsHashcode() {
        assertNotEquals(collection1.hashCode(), collection2.hashCode());
    }

    @Test
    public void hasToString() {
        var actual =  collection1.toString();
        assertTrue(actual.contains("Books"));
    }
}