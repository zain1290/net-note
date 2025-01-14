package client.scenesBackend;

import client.Config;
import client.subject.FiveSecSubject;
import client.utils.ServerUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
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

import java.io.File;
import java.io.IOException;
import java.util.*;

@Service
public class NoteBackend {

    private final ServerUtils server;
    private final FiveSecSubject scheduler;
    private final Config handler;

    private List<Note> availableNotes = List.of();
    private Note currentNote;
    private int index;

    private ObservableList<CollectionMetadata> collectionMD = FXCollections.observableArrayList();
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

    public void setCollectionMD(ObservableList<CollectionMetadata> collectionMD) {
        this.collectionMD = FXCollections.observableArrayList(collectionMD);
    }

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

    public CollectionMetadata getAddMD() {
        return (currentMD == null ? defaultMD : currentMD);
    }


    //// FINDER METHODS

    /**
     * Finds metadata of some collection by its host address and server name.
     * It turns out that simply server name is not enough.
     * @param host host address of the collection
     * @param serverName server name of the collection
     * @return on success, return metadata
     */
    public CollectionMetadata findByName(String host, String serverName){
        Optional<CollectionMetadata> res = collectionMD.stream().
                filter(md -> md.getServerAddress().equals(host) && md.getServerName().equals(serverName)).
                findFirst();
        return res.orElseGet(this::onMetadataNotFound);
    }

    /**
     * Finds the collection by its local title.
     * @param name local title of a collection
     * @return the collection metadata, or (most probably) null if not found.
     */
    private CollectionMetadata findByLocalName(String name) {
        Optional<CollectionMetadata> res = collectionMD.stream().
                filter(md -> md.getLocalName().equals(name)).
                findFirst();
        return res.orElseGet(this::onMetadataNotFound);
    }

    /**
     * IT SHOULD NEVER COME TO THIS!
     * A method "handling" the case when the correct collection was not found.
     * Was also supposed to get an error message to the user, but it was decided unnecessary.
     * @return null
     */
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
        handler.write(collectionMD);
    }


    //// "BUTTON" METHODS (buttons and choicebox methods)

    /**
     * refresh from Note server
     * @return if the default collection was created (used for notifying the user)
     */
    public boolean refresh() {
        if(currentNote == null || findByName(currentNote.getHost(),
                currentNote.getCollectionName())==null){
            currentMD = null;
            currentNote = null;
        }
        boolean result = false;
        //Get notes from server and open the first, if the server's empty, add an Untitled Note automatically and open that
        if(currentMD == null)
            availableNotes = FXCollections.observableArrayList(server.getAllNotes(collectionMD));
        else
            availableNotes = FXCollections.observableArrayList(server.getNotesCollection(currentMD));

        if(!collectionMD.isEmpty()){
            for(CollectionMetadata md: collectionMD)
                if(md.isDefault())
                    defaultMD = md;
        }
        else{
            noDefaultCollection();
            result = true;
        }

        if (availableNotes == null || availableNotes.isEmpty()) {
            try {
                if(currentMD == null){
                    server.addNote(new Note("Untitled Note"), defaultMD);
                }
                else
                    server.addNote(new Note("Untitled Note"), currentMD);
            }
            // Since we deal with an empty collection, I believe this block will never be used.
            // This should be (re)moved because it's frontend inside a logic class.
            catch (ResponseStatusException e) {
                var alert = new Alert(Alert.AlertType.ERROR);
                alert.initModality(Modality.APPLICATION_MODAL);
                alert.setContentText(e.getMessage());
                alert.showAndWait();
                return result;
            }
            if(currentMD == null){
                availableNotes = FXCollections.observableArrayList(server.getAllNotes(collectionMD));
            }
            else{
                availableNotes = FXCollections.observableArrayList(server.getNotesCollection(currentMD));
            }
        }
        if(currentNote == null || !availableNotes.contains(currentNote)) {
            currentNote = availableNotes.getFirst();
        }
        data = FXCollections.observableArrayList(availableNotes);

        return result;
    }

    /**
     * Deletes the current Note.
     */
    public void deleteNote() {
        server.deleteNote(currentNote, findByName(currentNote.getHost(), currentNote.getCollectionName()).getServerAddress());
    }

    /**
     * Changes collection of the current note.
     * @param newCollectionString local name of the new collection
     * @return on successful change, true is returned, otherwise false is returned.
     */
    public int changeCollectionOfNote(String newCollectionString) {
        CollectionMetadata oldCollection = findByName(currentNote.getHost(), currentNote.getCollectionName());
        CollectionMetadata newCollection = findByLocalName(newCollectionString);
        //Change the note's collection to the selected collection
        Pair<Note, Integer> pair = server.changeNoteCollection(currentNote, oldCollection, newCollection);
        currentNote = pair.getKey();
        refresh();
        return pair.getValue();
    }


    public void saveNote(){
        currentNote = server.saveNote(currentNote, currentNote.getHost());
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
                    .filter(note -> note.getName().toLowerCase().contains(s.toLowerCase())
                            || note.getContent().toLowerCase().contains(s.toLowerCase())).toList());
        }
        return data;
    }

    /**
     * Selects a given collection of notes in CollectionViewEdit choicebox.
     * @param oldValue old collection
     * @param newValue new collection
     */
    public void selectCollection(String oldValue, String newValue) {
        if(newValue.equals("All") && !oldValue.equals(newValue))
            currentMD = null;
        else
            currentMD = findByLocalName(newValue);
        currentNote = server.saveNote(currentNote, findByName(currentNote.getHost(), currentNote.getCollectionName()).getServerAddress());
    }

    //// CREATE UNTIL SUCCESSFUL

    /**
     * Tries to create a default collection under different names,
     * until it succeeds.
     */
    private void tryDefaultCollectionUntilSuccess() {
        int iterator = 1;
        while(true){
            // TODO what if the "main" host is not localhost:8080 anymore?
            CollectionMetadata newCollection = new CollectionMetadata("Default Collection-"+iterator,
                    "http://localhost:8080/", "default-"+iterator);
            if(findByLocalName("Default Collection-"+iterator)==null){
                try{
                    server.addCollection(newCollection);
                    newCollection.setDefault(true);
                    defaultMD = newCollection;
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
            return new SimpleStringProperty(findByName(note.getHost(), note.getCollectionName()).getLocalName()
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
        CollectionMetadata md = findByName(currentNote.getHost(), currentNote.getCollectionName());
        if(md!=null)
            currentNote = server.saveNote(currentNote, md.getServerAddress());
    }

    /**
     * Creates a default collection if no collection is available, and notifies the user.
     */
    private void noDefaultCollection() {
        // TODO what if the "main" host is not localhost:8080 anymore?
        CollectionMetadata newCollection = new CollectionMetadata("Default Collection", "http://localhost:8080/",
                "default");
        if(findByLocalName("Default Collection")==null){
            try{
                server.addCollection(newCollection);
                newCollection.setDefault(true);
                defaultMD = newCollection;
                collectionMD.add(newCollection);
            }
            catch (ResponseStatusException e){
                tryDefaultCollectionUntilSuccess();
            }
        }
        else
            tryDefaultCollectionUntilSuccess();
    }

    public void selectLanguage(String newValue) {
        Dictionary<String, String> flagToCountry = new Hashtable<>();
        flagToCountry.put("\uD83C\uDDFA\uD83C\uDDF8", "en");
        flagToCountry.put("\uD83C\uDDF3\uD83C\uDDF1", "nl");
        flagToCountry.put("\uD83C\uDDE9\uD83C\uDDEA", "de");
        flagToCountry.put("\uD83C\uDDEB\uD83C\uDDF7", "fr");
        flagToCountry.put("\uD83C\uDDEA\uD83C\uDDF8", "es");
        flagToCountry.put("\uD83C\uDDF8\uD83C\uDDE6", "sa");


        saveLanguage(flagToCountry.get(newValue));
    }

    private void saveLanguage(String language) {
        //Save to json file
        Map<String, String> language_config = new HashMap<>();
        language_config.put("language", language);

        ObjectMapper objectmapper = new ObjectMapper();

        try {
            File file = new File("src/main/resources/files/saved_language.json");
            objectmapper.writeValue(file, language_config);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
}