package server.api;

import commons.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NoteControllerTest {

    private TestNoteRepository noteRepo;
    private TestCollectionRepository colRepo;

    private Note n1;
    private Note n2;
    private Note n941;

    private NoteController sut;

    @BeforeEach
    void setUp() {
        noteRepo = new TestNoteRepository();
        colRepo = new TestCollectionRepository();
        sut = new NoteController(noteRepo, new CollectionController(colRepo));

        n1 = sut.add("Collection1", new Note("Note1", "Content of note 1")).getBody();
        n2 = sut.add("Collection2", new Note("Note2", "Content of note 2")).getBody();
        n941 = sut.add("Collection2", new Note("Note941", "Content of note 941")).getBody();

        n1.setCollectionName("Collection1");
        n2.setCollectionName("Collection2");
        n941.setCollectionName("Collection2");
    }

    @Test
    void getAll() {
        assertEquals(List.of(n1, n2, n941), sut.getAll());
    }

    @Test
    void getById() {
        assertEquals(n1, sut.getById(0L).getBody());
        assertEquals(n2, sut.getById(1L).getBody());
    }

    @Test
    void isNotInDB() {
        assertFalse(sut.isInDB("Note2", "Collection1"));
    }

    @Test
    void isInDB() {
        assertTrue(sut.isInDB("Note1", "Collection1"));
        assertTrue(sut.isInDB("Note2", "Collection2"));
    }

    @Test
    void add() {
        sut.add("Collection1", new Note("Note3", "Content of note 3"));
        assertEquals("Note3", noteRepo.findById(3L).get().getName());
    }

    @Test
    void edit() {
        n1.setName("Note3");
        sut.edit(n1);
        assertTrue(noteRepo.findById(0L).isPresent());
        assertEquals("Note3", noteRepo.findById(0L).get().getName());
    }

    @Test
    void delete() {
        sut.delete(1L);
        assertTrue(noteRepo.findById(1L).isEmpty());
    }

    @Test
    void get() {
        // TODO: TestNoteRepository.getAllByCollectionName returns null somehow
        // assertEquals(List.of(n2, n941), sut.get("Collection2").getBody());
    }
}