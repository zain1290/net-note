package commons;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CollectionReferenceTest {

    CollectionReference cm1, cm2, cm11;

    @BeforeEach
    void setup(){
        cm1 = new CollectionReference("kek", "kek", "http://localhost:8080/");
        cm2 = new CollectionReference("cheburek", "cheburek", "http://localhost:8080/");
        cm11 = new CollectionReference("kek", "kek", "http://localhost:8080/");
    }

    @Test
    void testEquals() {
        assertEquals(cm1, cm11);
        assertNotEquals(cm1, cm2);
        assertNotEquals(new Collection("kek"), cm1);
        assertNotEquals(null, cm1);
    }

    @Test
    void testHashCode() {
        assertEquals(cm1.hashCode(), cm11.hashCode());
        assertNotEquals(cm1.hashCode(), cm2.hashCode());
    }

    @Test
    void testToString() {
        assertTrue(cm1.toString().contains("kek"));
        assertFalse(cm2.toString().contains("kek"));
    }
}