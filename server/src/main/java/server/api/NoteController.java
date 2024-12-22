package server.api;

import com.google.inject.Inject;
import commons.Note;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.NoteRepository;

import java.util.List;


@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteRepository repo;
    private final CollectionController collectionController;

    @Inject
    public NoteController(NoteRepository repo, CollectionController collectionController) {
        this.repo = repo;
        this.collectionController = collectionController;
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
        if(id<0)
            return ResponseEntity.badRequest().build();
        if (!repo.existsById(id))
            return ResponseEntity.status(404).build();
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
        if(isNullOrEmpty(name))
            return ResponseEntity.badRequest().build();
        if(!repo.existsByName(name))
            return ResponseEntity.status(404).build();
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
     * @param name name of the collection to save
     * @param note note to save
     * @return saved note
     */
    @PostMapping(path = { "/collection/{name}"})
    public ResponseEntity<Note> add(@PathVariable String name, @RequestBody Note note) {
        if(isNullOrEmpty(note.getName()))
            return ResponseEntity.badRequest().build();
        if (isInDB(note.getName()))
            return ResponseEntity.status(480).build();
        System.out.println("tried looking for a collection");
        Note saved = repo.saveAndFlush(note);
        return ResponseEntity.ok(saved);
    }

    /**
     * Adds a {@code Note} and deletes the older version of it from the database.
     * @param note The {@code Note} that is to be changed.
     * @return The now changed {@code Note}.
     */
    @PutMapping(path = {"/edit/"})
    public ResponseEntity<Note> edit(@RequestBody Note note) {
        var id = note.getId();
        if(id<0 || isNullOrEmpty(note.getName()))
            return ResponseEntity.badRequest().build();
        if (!repo.existsById(id))
            return ResponseEntity.status(404).build();
        repo.saveAndFlush(note);
        return ResponseEntity.ok(note);
    }

    /**
     * Deletes a note (specified by ID) from the server.
     * @param id id of a note to be deleted
     * @return The deleted {@code Note}.
     */
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Note> delete(@PathVariable Long id){
        if(id<0)
            return ResponseEntity.badRequest().build();
        if (!repo.existsById(id))
            return ResponseEntity.status(404).build();
        Note note = repo.findById(id).get();
        repo.delete(note);
        repo.flush();
        return ResponseEntity.ok(note);
    }

    /**
     * Gets all notes in the repository by the collections name
     * @param name name of the repository
     * @return all the names belonging to that repository
     */
    @GetMapping("/getc/{name}")
    public ResponseEntity<List<Note>> get(@PathVariable String name) {
        if(name == null || name.isEmpty())
            return ResponseEntity.badRequest().build();
        if(!collectionController.exists(name))
            return ResponseEntity.status(480).build();
        List<Note> notes = repo.getAllByCollectionName(name);
        System.out.println(notes);
        return ResponseEntity.ok(notes);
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
