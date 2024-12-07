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
        collection1 = new Collection("Books", books);
        collection2 = new Collection("Cooking recipes");
    }

    @Test
    public void checkConstructor() {
        assertEquals("Books", collection1.getName());
        assertEquals(books, collection1.getNotes());
    }

    @Test
    public void checkSetters() {
        collection2.setName("Books");
        collection2.setNotes(books);
        assertEquals(collection1, collection2);
    }

    @Test
    public void checkNotEquals() {
        assertNotEquals(collection1, collection2);
    }

    @Test
    public void equalsHashcode() {
        var n2 = new Collection("Books", books);
        assertEquals(collection1.hashCode(), n2.hashCode());
    }

    @Test
    public void notEqualsHashcode() {
        assertNotEquals(collection1.hashCode(), collection2.hashCode());
    }

    @Test
    public void hasToString() {
        var actual =  collection1.toString();
        assertTrue(actual.contains(Note.class.getSimpleName()));
        assertTrue(actual.contains("\n"));
        assertTrue(actual.contains("name"));
        assertTrue(actual.contains("notes"));
    }

    @Test
    public void addNote(){
        collection1.addNote(new Note("The Hunger Games", "As long as you can find yourself, you'll never starve"));
        List<Note> list = new ArrayList<>();
        list.add(new Note("Harry Potter", "Ipso lorem etc."));
        list.add(new Note("Lord of the rings", "You shall not pass!"));
        list.add(new Note("The Hunger Games", "As long as you can find yourself, you'll never starve"));
        assertEquals(new Collection("Books", list), collection1);
    }

    @Test
    public void removeNote(){
        collection1.removeNote(new Note("Harry Potter", "Ipso lorem etc."));
        List<Note> list = new ArrayList<>();
        list.add(new Note("Lord of the rings", "You shall not pass!"));
        assertEquals(new Collection("Books", list), collection1);
    }
}