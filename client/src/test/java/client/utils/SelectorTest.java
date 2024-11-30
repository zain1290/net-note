package client.utils;

import commons.Note;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


/// TODO add server-dependent tests
class SelectorTest {

    Selector selector = new Selector();

    @Test
    public void testPartialSelect(){
        selector.addNote(new Note("abababa", ""));
        selector.select(selector.testGetAllNotes().get(0));
        List<Note> notes = new ArrayList<>();
        notes.add(selector.testGetAllNotes().get(0));
        Note test = selector.getOne();
        assertEquals(notes, selector.getBatch());
        assertEquals(test, notes.getFirst());

        selector.deselect(selector.testGetAllNotes().getFirst());
        assertEquals(selector.getBatch(), new ArrayList<>());
    }

    @Test
    public void testTotalSelect(){
        selector.selectAll();
        List<Note> notes = selector.getBatch();
        assertEquals(notes, selector.testGetAllNotes());
        selector.deselectAll();
        notes = selector.getBatch();
        assertEquals(notes, new ArrayList<>());

    }

    @Test
    public void deleteAll(){
        Note note = new Note("NetNote", "");
        Note note2 = new Note("NetNote 2", "mazda zoom zoom");
        selector.selectAll();
        selector.deleteSelected();
        assertEquals(new ArrayList<>(), selector.testGetAllNotes());
    }
}