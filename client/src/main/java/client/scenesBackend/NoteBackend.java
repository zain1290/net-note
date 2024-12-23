package client.scenesBackend;

import client.Config;
import client.subject.FiveSecSubject;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.CollectionMetadata;
import commons.Note;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.stage.Modality;
import javafx.util.Pair;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class NoteBackend {

    private final ServerUtils server;
    private final FiveSecSubject scheduler;
    private final Config handler;

    private List<Note> availableNotes = List.of();
    protected Note currentNote;

    protected ObservableList<CollectionMetadata> collectionMD = FXCollections.observableArrayList();
    private CollectionMetadata currentMD = null;
    CollectionMetadata defaultMD = null;

    protected ObservableList<Note> data;

    //// CONSTRUCTORS

    @Inject
    public NoteBackend(ServerUtils server, FiveSecSubject scheduler,
                            Config handler) {
        this.server = server;
        this.scheduler = scheduler;
        this.handler = handler;
    }

    //// CURRENT NOTE GETTERS - SETTERS

    public Note getCurrentNote() {
        return currentNote;
    }

    public void setCurrentNote(Note currentNote) {
        this.currentNote = currentNote;
    }

    public void changeCurrentNoteContent(String newValue) {
        currentNote.setContent(newValue);
    }

    public void changeCurrentNoteName(String newValue) {
        currentNote.setName(newValue);
    }

    //// MISC GETTERS - SETTERS


//    public void setAvailableNotes(List<Note> availableNotes) {
//        this.availableNotes = availableNotes;
//    }

    public ObservableList<CollectionMetadata> getCollectionMD() {
        return collectionMD;
    }

//    public void setCollectionMD(ObservableList<CollectionMetadata> collectionMD) {
//        this.collectionMD = collectionMD;
//    }

    public CollectionMetadata getCurrentMD() {
        return currentMD;
    }

    public void setCurrentMD(CollectionMetadata currentMD) {
        this.currentMD = currentMD;
    }

    public CollectionMetadata getDefaultMD() {
        return defaultMD;
    }

    public void setDefaultMD(CollectionMetadata defaultMD) {
        this.defaultMD = defaultMD;
    }

    public ObservableList<Note> getData() {
        return data;
    }

//    public void setData(ObservableList<Note> data) {
//        this.data = data;
//    }


    //// FINDER METHODS

    /**
     * Finds metadata of some collection by its server name
     * @param name server name of the collection
     * @return on success, return metadata
     */
    public CollectionMetadata findByName(String name){
        Optional<CollectionMetadata> res = collectionMD.stream().
                filter(md -> md.getServerName().equals(name)).
                findFirst();
        return res.orElseGet(this::onMetadataNotFound);
    }

    private CollectionMetadata findByLocalName(String name) {
        Optional<CollectionMetadata> res = collectionMD.stream().
                filter(md -> md.getLocalName().equals(name)).
                findFirst();
        return res.orElseGet(this::onMetadataNotFound);
    }

    public CollectionMetadata onMetadataNotFound() {
//        var alert = new Alert(Alert.AlertType.ERROR);
//        alert.initModality(Modality.APPLICATION_MODAL);
//        alert.setContentText("The collection you were working with somehow disappeared from our radars.\n" +
//                "Let's just pretend we know default directory is always right.");
//        alert.showAndWait();
        return null;
    }

    /**
     * Looks for a note by its title
     * @param name title of the note
     * @return if none is found, returns an empty Optional and false.
     * If one is found, returns an optional with a matching note and false.
     * If more than one found, returns an optional with a matching note and true.
     */
    private Pair<Optional<Note>, Boolean> findNoteByName(String name){
        Optional<Note> firstNote = availableNotes.stream().filter(note -> note.getName().equals(name))
                .findFirst();
        List<Note> duplicate = availableNotes.reversed();
        Optional<Note> lastNote = duplicate.stream().filter(note -> note.getName().equals(name))
                .findFirst();
        if(firstNote.isEmpty())
            return new Pair<>(firstNote, false);
        else if(firstNote.equals(lastNote))
            return new Pair<>(firstNote, false);
        else
            return new Pair<>(firstNote, true);
    }


    //// FILE I/O

    public void readCollections() throws IOException {
        collectionMD = handler.read();
    }

    public void writeCollections() throws IOException {
        System.out.println("tried writing");
        handler.write(collectionMD);
    }


    //// "BUTTON" METHODS (buttons and choicebox methods)

    /**
     * refresh from Note server
     */
    public void refresh() {
        //Get notes from server and open the first, if the server's empty, add an Untitled Note automatically and open that
        System.out.println("tried fetching notes");
        System.out.println(collectionMD);
        if(currentMD == null)
            availableNotes = FXCollections.observableArrayList(server.getAllNotes(collectionMD));
        else
            availableNotes = FXCollections.observableArrayList(server.getNotesCollection(currentMD));

        if(defaultMD == null){
            if(!collectionMD.isEmpty()){
                for(CollectionMetadata md: collectionMD)
                    if(md.isDefault())
                        defaultMD = md;
            }
            else{
                noDefaultCollection();
            }

        }

        if (availableNotes == null || availableNotes.isEmpty()) {
            try {
                System.out.println("tried adding note");
                System.out.println(currentMD);
                System.out.println(defaultMD);
                if(currentMD == null){
                    server.addNote(new Note("Untitled Note"), defaultMD);
                }
                else
                    server.addNote(new Note("Untitled Note"), currentMD);
            } catch (ResponseStatusException e) {
                var alert = new Alert(Alert.AlertType.ERROR);
                alert.initModality(Modality.APPLICATION_MODAL);
                alert.setContentText(e.getMessage());
                alert.showAndWait();
                return;
            }
            System.out.println("tried getting notes again");
            if(currentMD == null){
                System.out.println("no current collection");
                availableNotes = FXCollections.observableArrayList(server.getAllNotes(collectionMD));
            }
            else{
                availableNotes = FXCollections.observableArrayList(server.getNotesCollection(currentMD));
                System.out.println("yes current collection");
            }
        }
        System.out.println("Available Notes:");
        System.out.println(availableNotes);
        if(!availableNotes.contains(currentNote) || currentNote == null) {
            currentNote = availableNotes.getFirst();
        }

        data = FXCollections.observableArrayList(availableNotes);

        //If the note is assigned a collection, then that collection should show up as selected for this note
        System.out.println("tried selecting appropriate collection based on note");
        System.out.println(currentNote);

    }

    /**
     * Deletes the current Note.
     */
    public void deleteNote() {
        server.deleteNote(currentNote, findByName(currentNote.getCollectionName()).getServerAddress());
    }

    /**
     * Changes collection of the current note.
     * @param selectedIndex index of the new selected collection in the list.
     */
    public void changeCollectionOfNote(int selectedIndex) {
        CollectionMetadata oldCollection = findByName(currentNote.getCollectionName());
        if(selectedIndex >= 0 && selectedIndex < collectionMD.size()) {
            CollectionMetadata selectedCollection = collectionMD.get(selectedIndex);
            //Change the note's collection to the selected collection
            currentNote = server.changeNoteCollection(currentNote, oldCollection, selectedCollection);
            //Save the note
            currentNote = server.saveNote(currentNote, findByName(currentNote.getCollectionName()).getServerAddress());
        }
    }

    public void saveNote(){
        for(Note note : availableNotes)
            server.saveNote(note, findByName(currentNote.getCollectionName()).getServerAddress());
    }

    /**
     * Filters the notes found in the server based on the search string (string is shown in both title and content)
     * and updates the table view.
     * @param s The search string used to filter the notes. If the string is blank, all notes are displayed.
     * @return the list of filtered notes.
     */
    public ObservableList<Note> searchFilterList(String s) {
        if (!s.isBlank()) {
            data = FXCollections.observableArrayList(availableNotes.stream()
                    .filter(note -> note.getName().toLowerCase().contains(s)
                            || note.getContent().contains(s.toLowerCase())).toList());
        }
        return data;
    }

    public void selectCollection(String oldValue, String newValue) {
        System.out.println("This the Collection View change");
        System.out.println(oldValue);
        System.out.println(newValue);
        if(newValue.equals("All") && !oldValue.equals(newValue))
            currentMD = null;
        else
            currentMD = findByLocalName(newValue);
        currentNote = server.saveNote(currentNote, findByName(currentNote.getCollectionName()).getServerAddress());
        refresh();
    }

    //// CREATE UNTIL SUCCESSFUL

    /**
     * Tries to create a default collection under different names,
     * until it succeeds.
     */
    private void tryDefaultCollectionUntilSuccess() {
        int iterator = 1;
        while(true){
            // TODO what if the host is not localhost:8080 anymore?
            CollectionMetadata newCollection = new CollectionMetadata("Default Collection-"+iterator,
                    "default-"+iterator, "http://localhost:8080/");
            if(findByLocalName("Default Collection-"+iterator)==null){
                try{
                    server.addCollection(newCollection);
                    newCollection.setDefault(true);
                    defaultMD = newCollection;
                    System.out.println(collectionMD.getClass());
                    collectionMD.add(newCollection);
                    break;
                }
                catch (ResponseStatusException e){
                    iterator++;
                }
            }
            else
                iterator++;
        }
    }

    //// MISC

    /**
     * Creates a condition for naming notes in TableView.
     * @param n table cell
     * @return string property - a rule on how to convert.
     */
    public SimpleStringProperty namingNotes(TableColumn.CellDataFeatures<Note, String> n) {
        Note note = n.getValue();
        if(findNoteByName(note.getName()).getValue())
            return new SimpleStringProperty(findByName(currentNote.getCollectionName()).getLocalName()
                    +"/"+note.getName());
        else
            return new SimpleStringProperty(note.getName());
    }

    public ObservableList<String> getListNamesCollections(){
        return FXCollections.observableArrayList(
                collectionMD.stream().map(CollectionMetadata::getLocalName).toList());
    }

    /**
     * Saves the note to the server every five seconds.
     */
    public void onFiveSec() {
        currentNote = server.saveNote(currentNote, findByName(currentNote.getCollectionName()).getServerAddress());
    }

    /**
     * Creates a default collection if no collection is available, and notifies the user.
     */
    private void noDefaultCollection() {
        // TODO what if the host is not localhost:8080 anymore?
        CollectionMetadata newCollection = new CollectionMetadata("Default Collection", "default",
                "http://localhost:8080/");
        if(findByLocalName("Default Collection")==null){
            try{
                server.addCollection(newCollection);
                newCollection.setDefault(true);
                defaultMD = newCollection;
                System.out.println(collectionMD.getClass());
                collectionMD.add(newCollection);
            }
            catch (ResponseStatusException e){
                tryDefaultCollectionUntilSuccess();
            }
        }
        else
            tryDefaultCollectionUntilSuccess();
    }
}