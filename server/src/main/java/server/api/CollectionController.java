package server.api;

import commons.Collection;
import commons.Note;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.CollectionRepository;

import java.util.List;

@RestController
@RequestMapping("/api/collections")
public class CollectionController {

    private final CollectionRepository repo;

    /**
     * Constructor for {@code CollectionController}.
     * @param repo An instance of a {@code CollectionRepository}
     */
    public CollectionController(CollectionRepository repo) {
        this.repo = repo;
    }

    /**
     * Fetches a {@code Collection} from the database by its name.
     * @param name The name of the collection. Throws 404 if
     *             no collection with that name is in the database
     * @return The collection
     */
    @GetMapping("/get/{name}")
    public ResponseEntity<List<Note>> get(@PathVariable String name) {
        if(name == null || name.isEmpty())
            return ResponseEntity.badRequest().build();
        if(!repo.existsByName(name))
            return ResponseEntity.status(404).build();
        return ResponseEntity.ok(repo.findByName(name).get().getNotes());
    }

    @GetMapping("get/collection/{name}")
    public ResponseEntity<Collection> getCollection(@PathVariable String name){
        if(name == null || name.isEmpty())
            return ResponseEntity.badRequest().build();
        if(!repo.existsByName(name))
            return ResponseEntity.status(404).build();
        return ResponseEntity.ok(repo.findByName(name).get());
    }

    /**
     * Checks if a {@code Collection} with a certain name exists in the database.
     * @param name The name of the collection
     * @return True iff the collection exists. False otherwise.
     */
    @GetMapping("/exists/{name}")
    public boolean exists(@PathVariable String name) {
        return repo.existsByName(name);
    }

    /**
     * Saves a {@code Collection} that is not already in the database to the database.
     * @param name The server name of a new collection.
     * @return The saved collection.
     */
    @PostMapping(path = { "/save_new/{name}"})
    public ResponseEntity<String> saveNew(@PathVariable String name) {
        if(name == null
                || name.isEmpty())
            return ResponseEntity.badRequest().build();
        if (exists(name))
            return ResponseEntity.status(403).build();
        Collection c = new Collection(name);
        repo.saveAndFlush(c);
        return ResponseEntity.ok(name);
    }

    /**
     * Edits the notes of an existing collection.
     * @param name The modified collection
     * @param notes List of notes to update the collection.
     * @return The modified collection.
     */
    @PutMapping(path = {"/edit/{name}"})
    public ResponseEntity<String> edit(@PathVariable String name, @RequestBody List<Note> notes) {
        if(name == null || name.isEmpty())
            return ResponseEntity.badRequest().build();
        if (!repo.existsByName(name))
            return ResponseEntity.status(404).build();
        Collection c = repo.findByName(name).get();
        c.setNotes(notes);
        repo.saveAndFlush(c);
        return ResponseEntity.ok(name);
    }

    /**
     * Deletes a {@code Collection} by its name.
     * @param name The name of the collection
     * @return The deleted collection
     */
    @DeleteMapping("/delete/{name}")
    public ResponseEntity<Collection> delete(@PathVariable String name) {
        if(name == null || name.isEmpty())
            return ResponseEntity.badRequest().build();
        if (!exists(name))
            return ResponseEntity.status(404).build();
        Collection c = repo.findByName(name).get();
        repo.delete(c);
        return ResponseEntity.ok(c);
    }
}
