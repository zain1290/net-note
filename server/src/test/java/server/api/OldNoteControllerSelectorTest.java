//package server.api;
//
//import commons.Note;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
//import org.springframework.http.ResponseEntity;
//import server.database.NoteRepository;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertNotEquals;
//
//@DataJpaTest(properties = {
//        "spring.datasource.url=jdbc:h2:mem:testdb",
//        "spring.jpa.hibernate.ddl-auto=create-drop"
//})
//
//public class OldNoteControllerSelectorTest {
//
//    private NoteController controller;
//    @Autowired
//    private NoteRepository repo;
//
//    @BeforeEach
//    public void setup(){
//        controller = new NoteController(repo);
//    }
//
//    @Test
//    public void testAdderGetter(){
//        // test first add
//        Note note = new Note("NetNote", "");
//        ResponseEntity<Note> response = controller.add(note);
//        assertEquals(200, response.getStatusCodeValue());
//
//        // test getter
//        ResponseEntity<Note> responseGet = controller.getByName("NetNote");
//        assertEquals(200, responseGet.getStatusCodeValue());
//        assertEquals(responseGet.getBody(), note);
//
//        Note note2 = new Note("NetNote 2", "mazda zoom zoom");
//        ResponseEntity<Note> response2 = controller.add(note2);
//        assertEquals(200, response2.getStatusCodeValue());
//    }
//
//    @Test
//    public void testBadAddGet(){
//        //add first note
//        Note note = new Note("NetNote", "");
//        ResponseEntity<Note> response = controller.add(note);
//        assertEquals(200, response.getStatusCodeValue());
//
//        // add note with the same name (should fail)
//        Note note2 = new Note("NetNote", "belligol");
//        ResponseEntity<Note> response2 = controller.add(note2);
//        assertNotEquals(200, response2.getStatusCodeValue());
//
//        // add note with empty name (should fail)
//        Note noteNoName = new Note("", "");
//        ResponseEntity<Note> response3 = controller.add(noteNoName);
//        assertNotEquals(200, response3.getStatusCodeValue());
//    }
//
//    @Test
//    public void badFind(){
//        // find non-existent note (should fail)
//        ResponseEntity<Note> response4 = controller.getByName("hahaha");
//        assertNotEquals(200, response4.getStatusCodeValue());
//    }
//}
