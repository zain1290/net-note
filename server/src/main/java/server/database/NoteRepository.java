package server.database;

import org.springframework.data.jpa.repository.JpaRepository;
import commons.Note;

import java.util.List;
import java.util.Optional;

public interface NoteRepository extends
        JpaRepository<Note, Long> {
    // Method to check if a note with a given name exists
    boolean existsByName(String name);

    /**
     * Returns a note with a given name.
     * @param name specified name
     * @return note from the repository
     */
    Optional<Note> findByName(String name);

   /**
    * Delete all notes contained in a batch from the repository.
    * @param notes batch of notes for deletion
    */
    void deleteAllInBatch(Iterable<Note> notes);

    Note saveAndFlush(Note note);

    /**
     * Gets all notes with a given name of the collection
     * @param name name of the collection
     * @return List of Notes
     */
    List<Note> getAllByCollectionName(String name);
}