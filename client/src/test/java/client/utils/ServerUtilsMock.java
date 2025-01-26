package client.utils;

import commons.CollectionReference;
import commons.FileEntity;
import commons.Note;
import javafx.util.Pair;

import java.util.ArrayList;
import java.util.List;

public class ServerUtilsMock extends ServerUtils {

    public List<String> log = new ArrayList<>();
    public List<Note> noteRepo = new ArrayList<>();
    public List<CollectionReference> colRepo = new ArrayList<>();


    private void log(String s) {
        log.add(s);
    }

    public ServerUtilsMock() {
        super();
    }

    @Override
    public List<Note> getNotesCollection(CollectionReference collectionReference) {
        log("getNotesCollection");
        return noteRepo;
    }

    @Override
    public Note addNote(Note note, CollectionReference collectionReference) {
        log("addNote");
        noteRepo.add(note);
        return note;
    }

    @Override
    public void deleteNote(Note note, String server) {
        super.deleteNote(note, server);
    }

    @Override
    public Note saveNote(Note note, String server)  {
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
        log("addCollection");
        colRepo.add(collectionReference);
    }

    @Override
    public void deleteCollection(CollectionReference collectionReference) {
        log("deleteCollection");
        colRepo.remove(collectionReference);
    }

    @Override
    public boolean checkCollection(CollectionReference collectionReference) {
        return super.checkCollection(collectionReference);
    }

    @Override
    public void editCollection(CollectionReference collectionReference, List<Note> notes) {
        super.editCollection(collectionReference, notes);
    }

    @Override
    public List<FileEntity> getFilesEntitiesByNoteId(String noteId, String server) {
        return new ArrayList<>();
    }

}
