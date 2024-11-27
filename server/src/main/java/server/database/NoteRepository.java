package server.database;

import org.springframework.data.jpa.repository.JpaRepository;
import commons.Note;

public interface NoteRepository extends JpaRepository<Note, Long> {
    // Method to check if a note with a given name exists
    boolean existsByName(String name);
}