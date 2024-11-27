package commons;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NoteTest {

    @Test
    public void checkConstructor() {
        var n = new Note("MyNotes", "Hello world!");
        assertEquals("MyNotes", n.getName());
        assertEquals("Hello world!", n.getContent());
    }

    @Test
    public void checkSetters() {
        var n = new Note("MyNotes", "Hello world!");
        n.setContent("Bye!");
        n.setName("OldNotes");
        assertEquals(n, n);
    }

    @Test
    public void checkNotEquals() {
        var n1 = new Note("Note1", "Monday:");
        var n2 = new Note("Note2", "Tuesday:");
        assertNotEquals(n1, n2);
    }

    @Test
    public void equalsHashcode() {
        var n1 = new Note("Note1", "Monday:");
        var n2 = new Note("Note1", "Monday:");
        assertEquals(n1.hashCode(), n2.hashCode());
    }

    @Test
    public void notEqualsHashcode() {
        var n1 = new Note("Note1", "Monday:");
        var n2 = new Note("Note2", "Tuesday:");
        assertNotEquals(n1.hashCode(), n2.hashCode());
    }

    @Test
    public void hasToString() {
        var actual =  new Note("Note1", "Monday:").toString();
        assertTrue(actual.contains(Note.class.getSimpleName()));
        assertTrue(actual.contains("\n"));
        assertTrue(actual.contains("name"));
        assertTrue(actual.contains("content"));
    }
}
