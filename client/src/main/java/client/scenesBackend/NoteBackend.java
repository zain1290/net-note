package client.scenesBackend;

import client.Config;
import client.scenes.MainCtrl;
import client.utils.ServerUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import commons.CollectionMetadata;
import commons.Note;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.web.WebView;
import javafx.stage.Modality;
import javafx.util.Pair;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.File;
import java.io.IOException;
import java.util.*;

@Service
public class NoteBackend {

    private final MainCtrl mainCtrl;
    private final ServerUtils server;
    private final FileCtrlBackend fileBackend = new FileCtrlBackend();
    private final Config handler;

    private List<Note> availableNotes = List.of();
    private Note currentNote;

    private ObservableList<CollectionMetadata> collectionMD = FXCollections.observableArrayList();
    private CollectionMetadata currentMD = null;
    CollectionMetadata defaultMD = null;

    protected ObservableList<Note> data;

    public WebView noteMarkdown;
    public TextArea noteContent;
    public TextField noteName;
    public TableView<Note> table;
    public TableColumn<Note, String> nameCol;
    public TextField searchBar;
    public ChoiceBox<String> collectionChoice;
    public ChoiceBox<String> languageChoice;
    public ChoiceBox<String> collectionViewEdit;

    //// CONSTRUCTORS

    @Inject
    public NoteBackend(MainCtrl mainCtrl, ServerUtils server,
                       Config handler) {
        this.mainCtrl = mainCtrl;
        this.server = server;
        this.handler = handler;
    }

    //// UI LOGIC


    public void setup(){
        readCollectionsRoutine();
        nameCol.setCellValueFactory(this::namingNotes);
        initializeChoiceBoxes();
        refreshRoutine();
        editNoteFunctionality();
        searchBarFunctionality();
        selectNoteFunctionality();
        setCollectionChoiceFunctionality();
        viewEditCollectionFunctionality();
        languageFunctionality();
    }

    void initializeChoiceBoxes(){
        collectionChoice.getItems().clear();
        collectionViewEdit.getItems().clear();
        languageChoice.getItems().clear();

        ObservableList<String> result = getListNamesCollections();
        collectionViewEdit.getItems().setAll(result);
        collectionChoice.getItems().setAll(result);

        collectionViewEdit.getItems().addFirst(mainCtrl.resources.getString("AllLabel"));
        collectionViewEdit.getItems().add(mainCtrl.resources.getString("EditCollectionsLabel"));
        collectionViewEdit.getSelectionModel().select(mainCtrl.resources.getString("AllLabel"));

        languageChoice.getItems().add("\uD83C\uDDFA\uD83C\uDDF8"); // English (us)
        languageChoice.getItems().add("\uD83C\uDDF3\uD83C\uDDF1"); // Dutch (nl)
        languageChoice.getItems().add("\uD83C\uDDE9\uD83C\uDDEA"); // German (de)
        languageChoice.getSelectionModel().select(mainCtrl.resources.getString("Flag"));
    }
    /**
     * Adds listeners to observe changes in the note content and name fields.
     * Updates the WebView and the current note's content and name whenever the text changes.
     */
    public void editNoteFunctionality() {
        // Add listener to update WebView and current note content when TextArea content changes
        noteContent.textProperty().addListener((observable, oldValue, newValue) -> {
            noteMarkdown.getEngine().loadContent(parseString(newValue), "text/html");
            changeCurrentNoteContent(newValue);
        });
        // Add listener to update current note name when TextField content changes
        noteName.textProperty().addListener((observable, oldValue, newValue) -> {
            changeCurrentNoteName(newValue);
            saveNote();
        });
    }

    /**
     * Adds a listener to the search bar to filter the notes based on the search string.
     */
    public void searchBarFunctionality(){
        searchBar.textProperty().addListener((observable, oldValue, newValue) -> {
            searchFilterList(newValue);
        });
    }

    /**
     * Adds a listener to the TableView to select a note when it is clicked.
     */
    public void selectNoteFunctionality(){
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            synchronized (this){
                if (newSelection != null) {
                    saveNote();
                    collectionChoice.getSelectionModel().select(-1);
                    setCurrentNote(newSelection);
                    noteContent.setText(getCurrentNote().getContent());
                    noteName.setText(getCurrentNote().getName());
                    noteMarkdown.getEngine().loadContent(parseString(getCurrentNote().getContent()), "text/html");
                    collectionChoice.getSelectionModel().select(
                            findByName(getCurrentNote().getHost(),
                                    getCurrentNote().getCollectionName()).getLocalName());
                }
            }
        });
    }

    /**
     * Adds a listener to the ChoiceBox of the currentNote's collection to change the collection of the current note.
     */
    public void setCollectionChoiceFunctionality(){
        //Add listener to the ChoiceBox of the currentNote's collection, so if the user changes it, it gets updated.
        collectionChoice.getSelectionModel().selectedItemProperty().addListener((event, oldsel, newsel) -> {
            if(oldsel!=null && newsel!=null){
                int code = changeCollectionOfNote(newsel);
                if(code == 404){
                    var alert = new Alert(Alert.AlertType.ERROR);
                    alert.initModality(Modality.APPLICATION_MODAL);
                    alert.setContentText("The server is not accessible. The operation is reversed.");
                    alert.showAndWait();
                    collectionChoice.getSelectionModel().select(
                            findByName(getCurrentNote().getHost(),
                                    getCurrentNote().getCollectionName()).getLocalName());
                }
                if(code == 403){
                    var alert = new Alert(Alert.AlertType.ERROR);
                    alert.initModality(Modality.APPLICATION_MODAL);
                    alert.setContentText("There is a note with the same name in the target collection.\n" +
                            "The operation is reversed.");
                    alert.showAndWait();
                    collectionChoice.getSelectionModel().select(
                            findByName(getCurrentNote().getHost(),
                                    getCurrentNote().getCollectionName()).getLocalName());
                }
                refreshRoutine();
            }
        });
    }

    /**
     * Adds a listener to the CollectionViewEdit ChoiceBox to change the collection of the current note.
     */
    public void viewEditCollectionFunctionality(){
        collectionViewEdit.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if(newValue != null && oldValue!=null) {
                if (newValue.equals(mainCtrl.resources.getString("EditCollectionsLabel"))) {
                    mainCtrl.showEdit();
                    collectionViewEdit.getSelectionModel().select(oldValue);
                }
                else if(newValue.equals(mainCtrl.resources.getString("AllLabel"))){
                    setCurrentMD(null);
                    refreshRoutine();
                }
                else{
                    selectCollection(oldValue, newValue);
                    refreshRoutine();
                }
            }
        });
    }

    /**
     * Adds a listener to the language choice box to change the language of the application.
     */
    public void languageFunctionality(){
        languageChoice.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if(newValue != null && oldValue!=null) {
                selectLanguage(newValue);
                try {
                    writeCollections();
                    mainCtrl.restart.run();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        });
    }

    /**
     * Converts the string from Markdown to HTML.
     *
     * @param string the string to be converted
     * @return the HTML representation of the string
     */
    public String parseString(String string){
        Parser parser = Parser.builder().build();
        Node document = parser.parse(string);
        HtmlRenderer renderer = HtmlRenderer.builder().build();
        return renderer.render(document);
    }

    public void deleteNoteRoutine(){
        fileBackend.setNote(getCurrentNote());
        fileBackend.deleteFilesByNoteId();
        deleteNote();
        refreshRoutine();
    }

    /**
     * refresh from Note server
     */
    public void refreshRoutine(){
        if(refresh()){
            noDefaultCollection();
            initializeChoiceBoxes();
        }

        //If the note is assigned a collection, then that collection should show up as selected for this note
        collectionChoice.getSelectionModel().select(
                findByName(getCurrentNote().getHost(),
                        getCurrentNote().getCollectionName()).getLocalName());

        noteContent.setText(getCurrentNote().getContent());
        noteName.setText(getCurrentNote().getName());

        table.setItems(getData());
        table.refresh();

        noteMarkdown.getEngine().loadContent(parseString(getCurrentNote().getContent()), "text/html");

        if(mainCtrl.resources != null){
            languageChoice.getSelectionModel().select(mainCtrl.resources.getString("Flag"));
        }
    }

    public void saveNoteRoutine(){
        try{
            saveNote();
        }
        catch (ResponseStatusException e) {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(e.getReason());
            alert.showAndWait();
            return;
        }
        refreshRoutine();
    }

    /**
     * Filters the notes found in the server based on the search string and updates the table view.
     *
     * @param s The search string used to filter the notes. If the string is blank, all notes are displayed.
     */
    public void searchFilterListRoutine(String s) {
        saveNote();
        refreshRoutine();
        table.setItems(searchFilterList(s));
        table.refresh();
    }

    public void readCollectionsRoutine(){
        try{
            readCollections();
        } catch (IOException e) {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(mainCtrl.resources.getString("ReadConfigError"));
            alert.showAndWait();
        }
    }

    /**
     * At the close request, writes collections into a file.
     */
    public void writeCollectionsRoutine(){
        try{
            writeCollections();
        }
        catch (IOException e) {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(mainCtrl.resources.getString("WriteConfigError"));
            alert.showAndWait();
        }
    }

    public void addFilesRoutine(){
        fileBackend.setNote(getCurrentNote());
        fileBackend.addFiles();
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

    public ObservableList<CollectionMetadata> getCollectionMD() {
        return collectionMD;
    }

    public void setCollectionMD(ObservableList<CollectionMetadata> collectionMD) {
        this.collectionMD = FXCollections.observableArrayList(collectionMD);
    }

    public void setCurrentMD(CollectionMetadata currentMD) {
        this.currentMD = currentMD;
    }

    public ObservableList<Note> getData() {
        return data;
    }

    public CollectionMetadata getAddMD() {
        return (currentMD == null ? defaultMD : currentMD);
    }


    // FINDER METHODS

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


    // "BUTTON" METHODS (buttons and choice-box methods)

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
        refreshRoutine();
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
     * Selects a given collection of notes in CollectionViewEdit choice-box.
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

    // CREATE UNTIL SUCCESSFUL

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

    // MISC

    /**
     * IT SHOULD NEVER COME TO THIS!
     * A supposed error provider for not finding some collection.
     * It is considered that enough safeguards were put in place to avoid this at all.
     * @return ignore the return
     */
    private CollectionMetadata onMetadataNotFound() {
        var alert = new Alert(Alert.AlertType.ERROR);
        alert.initModality(Modality.APPLICATION_MODAL);
        alert.setContentText(mainCtrl.resources.getString("MetaDataNotFoundError"));
        alert.showAndWait();
        return null;
    }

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
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(mainCtrl.resources.getString("WriteConfigError"));
            alert.showAndWait();
        }
    }
}