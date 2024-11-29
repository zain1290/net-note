package server.api;

import commons.Note;
import server.Selector;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.NoteRepository;

import java.util.List;


@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteRepository repo;
    private final Selector selector;

    public NoteController(NoteRepository repo,
                          Selector selector) {
        this.repo = repo;
        this.selector = selector;
        selector.sync(getAll());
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
    @GetMapping("/get/{id}")
    public ResponseEntity<Note> getById(
            @PathVariable("id") long id) {
        if (id < 0 || !repo.existsById(id)) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(repo.findById(id).get());
    }

    /**
     * Getter for a note by name.
     * @param name name of the note to get
     * @return If a note with a certain name exists,
     * returns the response body with a name.
     * Otherwise, returns a bad request.
     */
    @GetMapping("/get/{name}/")
    public ResponseEntity<Note> getByName(
            @PathVariable ("name") String name){
        if(isNullOrEmpty(name) || !repo.existsByName(name))
            return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(repo.findByName(name).get());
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

        if (isNullOrEmpty(note.getName()) ||
                isInDB(note.getName())) {
            return ResponseEntity.badRequest().build();
        }

        Note saved = repo.save(note);
        selector.sync(getAll());
        return ResponseEntity.ok(saved);
    }

    /**
     * Adds a {@code Note} and deletes the older version of it from the database.
     * @param note The {@code Note} that is to be changed.
     * @return The now changed {@code Note}.
     */
    @PostMapping(path = {"/edit/"})
    public ResponseEntity<Note> edit(@RequestBody Note note) {
        var id = note.getId();

        if (id < 0 || !repo.existsById(id)) { // Fails with illegal id or if not in database.
            return ResponseEntity.badRequest().build();
        }

        repo.delete(repo.findById(id).get());
        Note saved = repo.save(note);
        selector.sync(getAll());

        return ResponseEntity.ok(saved);
    }

    /**
     * Deletes selected notes from the server.
     */
    @DeleteMapping("/delete/")
    public void deleteSelected(){
        repo.flush();
        selector.sync(getAll());
        List<Note> toDelete = selector.getBatch();
        repo.deleteAllInBatch(toDelete);
        selector.sync(getAll());
        selector.deselectAll();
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
