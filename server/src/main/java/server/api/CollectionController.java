package server.api;

import commons.Collection;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.CollectionRepository;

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
    public ResponseEntity<Collection> get(@PathVariable String name) {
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
     * @param c The collection to be saved
     * @return The saved collection.
     */
    @PostMapping(path = { "/save_new"})
    public ResponseEntity<Collection> saveNew(@RequestBody Collection c) {
        if(c == null
                || c.getName() == null
                || c.getName().isEmpty())
            return ResponseEntity.badRequest().build();
        if (exists(c.getName()))
            return ResponseEntity.status(403).build();
        repo.saveAndFlush(c);
        return ResponseEntity.ok(c);
    }

    /**
     * Edits an existing {@code Collection}.
     * @param c The modified collection
     * @return The modified collection.
     */
    @PutMapping(path = {"/edit"})
    public ResponseEntity<Collection> edit(@RequestBody Collection c) {
        var id = c.getId();
        if(c.getName() == null || c.getName().isEmpty())
            return ResponseEntity.badRequest().build();
        if (!repo.existsById(id))
            return ResponseEntity.status(404).build();
        repo.saveAndFlush(c);
        return ResponseEntity.ok(c);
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
