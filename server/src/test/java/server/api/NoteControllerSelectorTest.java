package server.api;

import commons.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ContextConfiguration;
import server.Selector;
import server.database.NoteRepository;

import java.util.ArrayList;
import java.util.List;

import static com.google.inject.util.Types.arrayOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})

public class NoteControllerSelectorTest {

    private NoteController controller;
    private Selector selector = new Selector();
    @Autowired
    private NoteRepository repo;

    @BeforeEach
    public void setup(){
        controller = new NoteController(repo, selector);
    }

    @Test
    public void testAdderGetter(){
        // test first add
        Note note = new Note("NetNote", "");
        ResponseEntity<Note> response = controller.add(note);
        assertEquals(200, response.getStatusCodeValue());

        // test getter
        ResponseEntity<Note> responseGet = controller.getByName("NetNote");
        assertEquals(200, responseGet.getStatusCodeValue());
        assertEquals(responseGet.getBody(), note);

        Note note2 = new Note("NetNote 2", "mazda zoom zoom");
        ResponseEntity<Note> response2 = controller.add(note2);
        assertEquals(200, response2.getStatusCodeValue());

        List<Note> notes = new ArrayList<>();
        notes.add(note);
        notes.add(note2);
        assertEquals(notes, selector.testGetAllNotes());

    }

    @Test
    public void testBadAddGet(){
        //add first note
        Note note = new Note("NetNote", "");
        ResponseEntity<Note> response = controller.add(note);
        assertEquals(200, response.getStatusCodeValue());

        // add note with the same name (should fail)
        Note note2 = new Note("NetNote", "belligol");
        ResponseEntity<Note> response2 = controller.add(note2);
        assertNotEquals(200, response2.getStatusCodeValue());

        // add note with empty name (should fail)
        Note noteNoName = new Note("", "");
        ResponseEntity<Note> response3 = controller.add(noteNoName);
        assertNotEquals(200, response3.getStatusCodeValue());


    }


    @Test
    public void badFind(){
        // find non-existent note (should fail)
        ResponseEntity<Note> response4 = controller.getByName("hahaha");
        assertNotEquals(200, response4.getStatusCodeValue());
    }

    @Test
    public void testTotalSelect(){
        selector.selectAll();
        List<Note> notes = selector.getBatch();
        assertEquals(notes, controller.getAll());
        selector.deselectAll();
        notes = selector.getBatch();
        assertEquals(notes, new ArrayList<>());

    }

    @Test
    public void testPartialSelect(){
        repo.save(new Note("abababa", ""));
        selector.sync(controller.getAll());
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
    public void deleteAll(){
        Note note = new Note("NetNote", "");
        ResponseEntity<Note> response = controller.add(note);
        Note note2 = new Note("NetNote 2", "mazda zoom zoom");
        ResponseEntity<Note> response2 = controller.add(note2);
        assertEquals(200, response2.getStatusCodeValue());
        selector.selectAll();
        controller.deleteSelected();
        assertEquals(new ArrayList<>(), controller.getAll());


    }



}
