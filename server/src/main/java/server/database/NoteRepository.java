package server.database;

import org.springframework.data.jpa.repository.JpaRepository;
import commons.Note;

import java.util.List;
import java.util.Optional;

public interface NoteRepository extends
        JpaRepository<Note, Long> {

    /**
     * Checks if there's a note with the given name and the given collection in the database
     * @param name name of the note
     * @param collectionName name of the collection
     * @return true if exists, false otherwise
     */
    boolean existsByNameAndCollectionName(String name, String collectionName);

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

    @Override
    Note saveAndFlush(Note note);

    /**
     * Gets all notes with a given name of the collection
     * @param name name of the collection
     * @return List of Notes
     */
    List<Note> getAllByCollectionName(String name);
}