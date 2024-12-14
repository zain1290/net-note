package server.database;

import commons.Collection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CollectionRepository extends JpaRepository<Collection, Long> {
    /**
     * Should check whether a {@code Collection} with the given name exists in the database.
     * @param name The name of the collection
     * @return A boolean that is true iff a collection with the given name exists in the database
     */
    boolean existsByName(String name);

    /**
     * Attempts to find a {@code Collection} with a given name.
     * @param name The given name
     * @return An {@code Optional<Collection>} with the collection from the repository, if it exists
     */
    Optional<Collection> findByName(String name);

    /**
     * Deletes a batch of {@code Collections} from the database.
     * @param collections An iterable with all collections that should be deleted.
     */
    @SuppressWarnings("Unused")
    void deleteAllInBatch(Iterable<Collection> collections);
}
