package server.api;

import commons.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CollectionControllerTest {

    private TestCollectionRepository colRepo;

    private CollectionController sut;

    @BeforeEach
    void setUp() {
        colRepo = new TestCollectionRepository();
        sut = new CollectionController(colRepo);
    }

    @Test
    void saveCollection() {
        sut.saveNew("collection");

        var expected = new Collection("collection");
        var actual = colRepo.findAll().getFirst();

        assertEquals(expected, actual);
    }

    @Test
    void saveCollectionNull() {
        var expected = ResponseEntity.badRequest().build();
        var actual = sut.saveNew(null);

        assertEquals(expected, actual);
    }

    @Test
    void saveCollectionAlreadyExisting() {
        sut.saveNew("collection");

        var expected = ResponseEntity.status(403).build();
        var actual = sut.saveNew("collection");

        assertEquals(expected, actual);
    }

    @Test
    void getCollection() {
        sut.saveNew("collection1");

        var expected = new Collection("collection1");
        var actual = sut.getCollection("collection1").getBody();

        assertEquals(expected, actual);
    }

    @Test
    void getCollectionNotInDatabase() {
        sut.saveNew("collection1");

        var expected = ResponseEntity.status(410).build();
        var actual = sut.getCollection("collection2");

        assertEquals(expected, actual);
    }

    @Test
    void getCollectionEmptyName() {
        sut.saveNew("collection1");

        var expected = ResponseEntity.badRequest().build();
        var actual = sut.getCollection("");

        assertEquals(expected, actual);
    }

    @Test
    void getCollectionNullName() {
        sut.saveNew("collection1");

        var expected = ResponseEntity.badRequest().build();
        var actual = sut.getCollection(null);

        assertEquals(expected, actual);
    }

    @Test
    void existsInDatabase() {
        sut.saveNew("collection1");

        var expected = true;
        var actual  = sut.exists("collection1");

        assertEquals(expected, actual);
    }

    @Test
    void existsNotInDatabase() {
        sut.saveNew("collection1");

        var expected = false;
        var actual  = sut.exists("collection2");

        assertEquals(expected, actual);
    }

    @Test
    void existsEmptyName() {
        sut.saveNew("collection1");

        var expected = false;
        var actual  = sut.exists("");

        assertEquals(expected, actual);
    }

    @Test
    void existsNullName() {
        sut.saveNew("collection1");

        var expected = false;
        var actual  = sut.exists(null);

        assertEquals(expected, actual);
    }

    @Test
    void editCollection() {
        sut.saveNew("collection01");
        sut.saveNew("collection2");

        var expected = new Collection("collection1");
        var actual = sut.edit("collection01", "collection1").getBody();

        assertEquals(expected, actual);
    }

    @Test
    void editCollectionEmptyName() {
        sut.saveNew("collection01");
        sut.saveNew("collection2");

        var expected = ResponseEntity.badRequest().build();
        var actual = sut.edit("collection01", "");

        assertEquals(expected, actual);
    }

    @Test
    void editCollectionNullName() {
        sut.saveNew("collection1");
        sut.saveNew("collection2");

        var expected = ResponseEntity.badRequest().build();
        var actual = sut.edit("collection1", null);

        assertEquals(expected, actual);
    }

    @Test
    void editCollectionAlreadyExistingName() {
        sut.saveNew("collection1");
        sut.saveNew("collection2");

        var expected = ResponseEntity.status(403).build();
        var actual = sut.edit("collection1", "collection2");

        assertEquals(expected, actual);
    }

    @Test
    void deleteCollection() {
        sut.saveNew("collection1");
        sut.saveNew("collection2");

        var expected = 1;
        sut.delete("collection1");
        var actual = colRepo.findAll().size();

        assertEquals(expected, actual);
    }

    @Test
    void deleteNullCollection() {
        sut.saveNew("collection1");
        sut.saveNew("collection2");

        var expected = 2;
        sut.delete(null);
        var actual = colRepo.findAll().size();

        assertEquals(expected, actual);
    }

    @Test
    void deleteCollectionEmptyName() {
        sut.saveNew("collection1");
        sut.saveNew("collection2");

        var expected = ResponseEntity.badRequest().build();
        var actual = sut.delete(null);

        assertEquals(expected, actual);
    }
}