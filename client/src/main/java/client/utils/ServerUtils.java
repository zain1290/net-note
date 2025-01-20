/*
 * Copyright 2021 Delft University of Technology
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package client.utils;

import com.google.inject.Inject;
import commons.CollectionReference;
import commons.Note;
import jakarta.ws.rs.ProcessingException;
import javafx.util.Pair;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.net.ConnectException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ServerUtils {

    RestClient client;

    @Inject
    StatusHandler statusHandler = new StatusHandler();

    @Inject
    public ServerUtils() {
        client = RestClient.create();
    }

    /**
     * Creates a GET request for all the notes in a specific collection.
     *
     * @param collectionReference metadata of the specified collection.
     * @return list of notes from the server
     */
    public List<Note> getNotesCollection(CollectionReference collectionReference) {
        String server = collectionReference.getServerAddress();
        String name = collectionReference.getServerName();
        try {
            return client.get()
                    .uri(server + "api/notes/getc/" + name)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .onStatus(statusHandler.isBad(),
                            statusHandler.invalidNoteName())
                    .onStatus(statusHandler.isNotFound(),
                            statusHandler.noteNotFound())
                    .onStatus(statusHandler.violatesConstraints(),
                            statusHandler.unknownServerProblem())
                    .body(new ParameterizedTypeReference<>() {
                    });
        } catch (ProcessingException e) {
            if (e.getCause() instanceof ConnectException)
                statusHandler.failedConnection();
        }
        return List.of();
    }

    /**
     * Creates a request to the server to add a note to the specified collection.
     *
     * @param note                the specified note
     * @param collectionReference metadata of the specified collection
     * @return in case of success, returns the returned added note.
     */
    public Note addNote(Note note, CollectionReference collectionReference) {
        String server = collectionReference.getServerAddress();
        String name = collectionReference.getServerName();
        note.setCollectionName(name);
        note.setHost(server);
        try {
            return client.post()
                    .uri(server + "api/notes/collection/" + name)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(note)
                    .retrieve()
                    .onStatus(statusHandler.isBad(),
                            statusHandler.invalidNoteName())
                    .onStatus(statusHandler.isNotFound(),
                            statusHandler.noteNotFound())
                    .onStatus(statusHandler.violatesConstraints(),
                            statusHandler.sameNoteName())
                    .body(Note.class);
        } catch (ProcessingException e) {
            if (e.getCause() instanceof ConnectException)
                statusHandler.failedConnection();
        }
        return note;
    }

    /**
     * Deletes a {@code Note} that is already in the database with a new version of it.
     *
     * @param note   A {@code Note} that is already in the database.
     * @param server Address of the server
     */
    public void deleteNote(Note note, String server) {
        long id = note.getId();
        try {
            ResponseEntity<Void> ignore = client.delete()
                    .uri(server + "api/notes/delete/" + id)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .onStatus(statusHandler.isBad(),
                            statusHandler.invalidNoteName())
                    .onStatus(statusHandler.isNotFound(),
                            statusHandler.noteNotFound())
                    .onStatus(statusHandler.violatesConstraints(),
                            statusHandler.unknownServerProblem())
                    .toBodilessEntity();
        } catch (ProcessingException e) {
            if (e.getCause() instanceof ConnectException)
                statusHandler.failedConnection();
        }

    }

    /**
     * Replaces a {@code Note} that is already in the database with a new version of it.
     *
     * @param note   A {@code Note} that is already in the database.
     * @param server Address of the server
     * @return the new version of the {@code Note}.
     */
    public Note saveNote(Note note, String server) throws Exception {
        try {
            return client.put()
                    .uri(server + "api/notes/edit/")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(note)
                    .retrieve()
                    .onStatus(statusHandler.isBad(),
                            statusHandler.invalidNoteName())
                    .onStatus(statusHandler.isNotFound(),
                            statusHandler.noteNotFound())
                    .onStatus(statusHandler.violatesConstraints(),
                            statusHandler.sameNoteName())
                    .body(new ParameterizedTypeReference<>() {
                    });
        } catch (ProcessingException e) {
            if (e.getCause() instanceof ConnectException)
                throw statusHandler.failedConnectionException();
        } catch (ResponseStatusException e) {
            throw new Exception(e.getMessage());
        }
        return note;
    }

    /**
     * Changes the collection of note from an old collection to a new collection.
     * If something goes wrong, the operation is reversed.
     *
     * @param note          a note to be transferred.
     * @param oldCollection metadata of the old collection
     * @param newCollection metadata of the new collection
     * @return the note (the collection attribute might have changed)
     */
    public Pair<Note, Integer> changeNoteCollection(Note note, CollectionReference oldCollection, CollectionReference newCollection) {
        String oldServer = oldCollection.getServerAddress();
        String newServer = newCollection.getServerAddress();
        Note finalNote = note;
        try {
            deleteNote(note, oldServer);
            finalNote = addNote(note, newCollection);
        } catch (Exception e) {
            if (e.getCause() instanceof ConnectException)
                return new Pair<>(finalNote, 404);
            try {
                finalNote = addNote(note, oldCollection);
            } catch (Exception _) {
            }
            try {
                deleteNote(note, newServer);
            } catch (Exception _) {
            }
            return new Pair<>(finalNote, 403);
        }
        return new Pair<>(finalNote, 200);
    }

    /**
     * Tests server availability.
     *
     * @param server server to test the availability of.
     * @return true if available, false if otherwise
     */
    public boolean isServerAvailable(String server) {
        try {
            client.get()
                    .uri(server + "api/notes/")
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .onStatus(statusHandler.noConnection(),
                            statusHandler.failedConnection());
        } catch (Exception e) {
            return false;
        }
        return true;
    }


    /**
     * Creates a GET request for all the notes of all the available collections on the server.
     *
     * @param collectionReferenceList List of all collections (its metadata) that user has access to.
     * @return list of collections from the server
     */
    public List<Note> getAllNotes(List<CollectionReference> collectionReferenceList) {
        ArrayList<Note> notes = new ArrayList<>();
        for (CollectionReference reference : collectionReferenceList) {
            String server = reference.getServerAddress();
            String name = reference.getServerName();
            List<Note> temp;
            try {
                temp = List.of(Objects.requireNonNull(client.get()
                        .uri(server + "api/notes/getc/" + name)
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .onStatus(statusHandler.isBad(),
                                statusHandler.invalidCollectionName())
                        .onStatus(statusHandler.isNotFound(),
                                statusHandler.collectionNotFound())
                        .onStatus(statusHandler.violatesConstraints(),
                                statusHandler.unknownServerProblem())
                        .body(new ParameterizedTypeReference<>() {
                        })));
                notes.addAll(temp);
            } catch (ResourceAccessException e) {
                // most probably our server connection broke down
            }
            catch (HttpServerErrorException e){
                // also probably not accessible
            }
        }
        return notes;
    }

    /**
     * Creates a request to the server to add a collection to the server.
     *
     * @param collectionReference the specified collection
     */
    public void addCollection(CollectionReference collectionReference) {
        try {
            String server = collectionReference.getServerAddress();
            client.post()
                    .uri(server + "api/collections/save_new/" + collectionReference.getServerName())
                    .accept(MediaType.APPLICATION_JSON)
                    .body(collectionReference.getServerName())
                    .retrieve()
                    .onStatus(statusHandler.isBad(),
                            statusHandler.invalidCollectionName())
                    .onStatus(statusHandler.isNotFound(),
                            statusHandler.collectionNotFound())
                    .onStatus(statusHandler.violatesConstraints(),
                            statusHandler.sameCollectionName())
                    .body(String.class);
        } catch (ProcessingException e) {
            if (e.getCause() instanceof ConnectException)
                throw statusHandler.failedConnectionException();
        }
    }

    /**
     * UNUSED, FOR REMOVAL (we never really delete collections)
     * Deletes a collection that is already in the database with a new version of it.
     *
     * @param collectionReference Metadata of a collection that is already in the database.
     */
    public void deleteCollection(CollectionReference collectionReference) {
        try {
            String server = collectionReference.getServerAddress();
            String name = collectionReference.getServerName();
            ResponseEntity<Void> ignore = client.delete()
                    .uri(server + "api/collections/delete/" + name)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .onStatus(statusHandler.isBad(),
                            statusHandler.invalidNoteName())
                    .onStatus(statusHandler.isNotFound(),
                            statusHandler.collectionNotFound())
                    .onStatus(statusHandler.violatesConstraints(),
                            statusHandler.sameCollectionName())
                    .toBodilessEntity();
        } catch (ProcessingException e) {
            if (e.getCause() instanceof ConnectException)
                throw statusHandler.failedConnectionException();
        }
    }

    /**
     * Checks if a collection already exists
     *
     * @param collectionReference metadata of the collection
     * @return true if exists, false otherwise
     */
    public boolean checkCollection(CollectionReference collectionReference) {
        try {
            String server = collectionReference.getServerAddress();
            String name = collectionReference.getServerName();
            return client.get()
                    .uri(server + "api/collections/exists/" + name)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .onStatus(statusHandler.isBad(),
                            statusHandler.invalidNoteName())
                    .onStatus(statusHandler.isNotFound(),
                            statusHandler.collectionNotFound())
                    .onStatus(statusHandler.violatesConstraints(),
                            statusHandler.unknownServerProblem())
                    .body(Boolean.class);
        } catch (ProcessingException e) {
            if (e.getCause() instanceof ConnectException)
                throw statusHandler.failedConnectionException();
        }
        return false;
    }

    /**
     * UNUSED, FOR REMOVAL (collection's path should not change, and it has no other parameters)
     * Replaces a {@code Collection} that is already in the database with a new version of it.
     *
     * @param collectionReference Metadata of the collection to be edited.
     * @param notes               Notes to be edited in the collection.
     */
    public void editCollection(CollectionReference collectionReference, List<Note> notes) {
        try {
            String server = collectionReference.getServerAddress();
            String name = collectionReference.getServerName();
            ResponseEntity<Void> ignore = client.put()
                    .uri(server + "api/collections/edit/" + name)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(notes)
                    .retrieve()
                    .onStatus(statusHandler.isBad(),
                            statusHandler.invalidNoteName())
                    .onStatus(statusHandler.isNotFound(),
                            statusHandler.collectionNotFound())
                    .onStatus(statusHandler.violatesConstraints(),
                            statusHandler.sameCollectionName())
                    .toBodilessEntity();
        } catch (ProcessingException e) {
            if (e.getCause() instanceof ConnectException)
                throw statusHandler.failedConnectionException();
        }
    }
}