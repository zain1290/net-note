package server.api;

import commons.Note;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.NoteRepository;

import java.util.List;


@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteRepository repo;

    public NoteController(NoteRepository repo) {
        this.repo = repo;
    }

    /**
     * get all the Notes in the database
     * @return all notes in the database
     */
    @GetMapping(path = { "", "/" })
    public List<Note> getAll() {
        return repo.findAll();
    }

    /**
     * checks if a note with a certain id exists or not
     * @param id id to check
     * @return id if it exists, if exists return
     * valid request else return invalid request
     */
    @GetMapping("/{id}")
    public ResponseEntity<Note> getById(@PathVariable("id") long id) {
        if (id < 0 || !repo.existsById(id)) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(repo.findById(id).get());
    }

    /**
     * check if a note with a specific name already exists or not
     *
     * @param name name of note to check
     * @return true or false
     */
    @GetMapping("/exists/{name}")
    public boolean isInDB(@PathVariable String name) {
        return repo.existsByName(name);
    }

    /**
     * save a note to the database
     * @param note note to save
     * @return saved note
     */
    @PostMapping(path = { "", "/" })
    public ResponseEntity<Note> add(@RequestBody Note note) {

        if (isNullOrEmpty(note.getName()) || !isInDB(note.getName())) {
            return ResponseEntity.badRequest().build();
        }

        Note saved = repo.save(note);
        return ResponseEntity.ok(saved);
    }

    /**
     * check if field contains anything
     * @param s field to check
     * @return true or false
     */
    private static boolean isNullOrEmpty(String s) {
        return s == null || s.isEmpty();
    }
}
