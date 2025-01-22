package client.utils;

import commons.CollectionReference;
import commons.Note;
import javafx.util.Pair;

import java.util.ArrayList;
import java.util.List;

public class ServerUtilsMock extends ServerUtils {

    public List<String> log = new ArrayList<>();
    public List<Note> repo = new ArrayList<>();

    private void log(String s) {
        log.add(s);
    }

    public ServerUtilsMock() {
        super();
    }

    @Override
    public List<Note> getNotesCollection(CollectionReference collectionReference) {
        log("getNotesCollection");
        return repo;
    }

    @Override
    public Note addNote(Note note, CollectionReference collectionReference) {
        log("addNote");
        repo.add(note);
        return note;
    }

    @Override
    public void deleteNote(Note note, String server) {
        super.deleteNote(note, server);
    }

    @Override
    public Note saveNote(Note note, String server) throws Exception {
        return super.saveNote(note, server);
    }

    @Override
    public Pair<Note, Integer> changeNoteCollection(Note note, CollectionReference oldCollection, CollectionReference newCollection) {
        return super.changeNoteCollection(note, oldCollection, newCollection);
    }

    @Override
    public List<Note> getAllNotes(List<CollectionReference> collectionReferenceList) {
        return super.getAllNotes(collectionReferenceList);
    }

    @Override
    public boolean isServerAvailable(String server) {
        return super.isServerAvailable(server);
    }

    @Override
    public void addCollection(CollectionReference collectionReference) {
        super.addCollection(collectionReference);
    }

    @Override
    public void deleteCollection(CollectionReference collectionReference) {
        super.deleteCollection(collectionReference);
    }

    @Override
    public boolean checkCollection(CollectionReference collectionReference) {
        return super.checkCollection(collectionReference);
    }

    @Override
    public void editCollection(CollectionReference collectionReference, List<Note> notes) {
        super.editCollection(collectionReference, notes);
    }
}
