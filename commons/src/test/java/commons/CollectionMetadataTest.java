package commons;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CollectionMetadataTest {

    CollectionMetadata cm1, cm2, cm11;

    @BeforeEach
    void setup(){
        cm1 = new CollectionMetadata("kek", "http://localhost:8080/", "kek");
        cm2 = new CollectionMetadata("cheburek", "http://localhost:8080/", "cheburek");
        cm11 = new CollectionMetadata("kek", "http://localhost:8080/", "kek");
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