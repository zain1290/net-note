package client.scenesBackend;

import client.scenes.MainCtrl;
import client.subject.FiveSecSubject;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.CollectionReference;
import commons.Note;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Text;
import javafx.scene.web.WebView;
import javafx.stage.Modality;
import javafx.util.Duration;
import javafx.util.Pair;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.List;

public class NoteOverviewBackend {

    private final MainCtrl mainCtrl;
    private final ServerUtils server;
    public final FileCtrlBackend fileBackend;

    public FiveSecSubject scheduler;

    private List<Note> availableNotes = List.of();
    private Note currentNote;

    private CollectionReference currentCollectionReference = null;

    public AnchorPane root;
    public WebView noteMarkdown;
    public TextArea noteContent;
    public TextField noteName;
    public TableView<Note> noteTableView;
    public TableColumn<Note, String> nameCol;
    public TextField searchBar;
    public ChoiceBox<String> collectionChoice;
    public ComboBox<String> languageChoice;
    public ChoiceBox<String> collectionViewEdit;
    public Text titleError;
    public Button saveButton;
    public Button refreshButton; // never used, inserted for completeness
    public Button deleteButton;
    public Button addNoteButton; // never used, inserted for completeness
    public Button addFileButton;
    public Label marker;

    private boolean listen = true;

    // CONSTRUCTORS

    @Inject
    public NoteOverviewBackend(MainCtrl mainCtrl, ServerUtils server,
                               FileCtrlBackend fileCtrlBackend) {
        this.mainCtrl = mainCtrl;
        this.server = server;
        this.fileBackend = fileCtrlBackend;
    }

    // UI LOGIC

    public void setup(){
        nameCol.setCellValueFactory(this::namingNotes);

        noteMarkdown.setFocusTraversable(false);
        initializeChoiceBoxes();
        editNoteFunctionality();
        searchBarFunctionality();
        selectNoteFunctionality();
        setCollectionChoiceFunctionality();
        viewEditCollectionFunctionality();
        initializeLanguageChoice();
        languageFunctionality();
        initializeAutosaveFunctionality();
        setMarker();
    }

    private void initializeAutosaveFunctionality() {
        scheduler = new FiveSecSubject(() -> Platform.runLater( () -> {
            try{
                System.out.println("trying to autosave");
                saveNote(false);
            }
            catch (ResponseStatusException e) {
                var alert = new Alert(Alert.AlertType.ERROR);
                alert.initModality(Modality.APPLICATION_MODAL);
                alert.setContentText(e.getReason());
                alert.showAndWait();
            }
            catch(Exception e){
                if(connectionError(e, "")){
                    currentNote = null;
                    refreshRoutine();
                }
            }
        }));
        scheduler.start();
    }

    public void initializeChoiceBoxes() {
        collectionChoice.getItems().clear();
        collectionViewEdit.getItems().clear();
        languageChoice.getItems().clear();

        ObservableList<String> result = getListNamesCollections();
        for(String name : result){
            CollectionReference reference = findByLocalName(name);
            if(reference == null)
                continue;
            if(!server.isServerAvailable(reference.getServerAddress())){
                runMarkerCollectionsUnavailable();
                continue;
            }

            collectionViewEdit.getItems().add(name);
            collectionChoice.getItems().add(name);
        }

        collectionViewEdit.getItems().addFirst(mainCtrl.resources.getString("AllLabel"));
        collectionViewEdit.getItems().add(mainCtrl.resources.getString("EditCollectionsLabel"));
        collectionViewEdit.getSelectionModel().select(mainCtrl.resources.getString("AllLabel"));

        languageChoice.getItems().add("\uD83C\uDDFA\uD83C\uDDF8"); // English (us)
        languageChoice.getItems().add("\uD83C\uDDF3\uD83C\uDDF1"); // Dutch (nl)
        languageChoice.getItems().add("\uD83C\uDDE9\uD83C\uDDEA"); // German (de)
        languageChoice.getItems().add("\uD83C\uDDEB\uD83C\uDDF7"); // French (fr)
        languageChoice.getItems().add("\uD83C\uDDEA\uD83C\uDDF8"); // Spanish (es)
        languageChoice.getItems().add("\uD83C\uDDF8\uD83C\uDDE6"); // Arabic (sa)

        languageChoice.getSelectionModel().select(mainCtrl.resources.getString("Flag"));
    }

    /**
     * When some of the servers shut down, it is important to update some choiceboxes.
     * Saves the selection of collectionViewEdit, and restores it if the collection is still available.
     */
    public void updateChoiceBoxes(){
        String saved = collectionViewEdit.getSelectionModel().getSelectedItem();

        collectionChoice.getItems().clear();
        collectionViewEdit.getItems().clear();

        ObservableList<String> result = getListNamesCollections();
        for(String name : result){
            CollectionReference reference = findByLocalName(name);
            if(reference == null)
                continue;
            if(!server.isServerAvailable(reference.getServerAddress())){
                runMarkerCollectionsUnavailable();
                continue;
            }

            collectionViewEdit.getItems().add(name);
            collectionChoice.getItems().add(name);
        }

        collectionViewEdit.getItems().addFirst(mainCtrl.resources.getString("AllLabel"));
        collectionViewEdit.getItems().add(mainCtrl.resources.getString("EditCollectionsLabel"));
        if(collectionViewEdit.getItems().contains(saved))
            collectionViewEdit.getSelectionModel().select(saved);
        else
            collectionViewEdit.getSelectionModel().select(mainCtrl.resources.getString("AllLabel"));
    }

    public void initializeLanguageChoice(){

        // Set custom cell factory for language choice
        languageChoice.setCellFactory(_ -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setGraphic(null);
                    setText(null);
                } else {
                    ImageView flagImage = new ImageView();
                    flagImage.setFitHeight(20);
                    flagImage.setFitWidth(30);

                    switch (item) {
                        case "\uD83C\uDDF3\uD83C\uDDF1": // Dutch
                            flagImage.setImage(new Image(Objects.requireNonNull(getClass().getResource("/country-flags/NL.png")).toString()));
                            setText("nl");
                            break;
                        case "\uD83C\uDDE9\uD83C\uDDEA": // German
                            flagImage.setImage(new Image(Objects.requireNonNull(getClass().getResource("/country-flags/DE.png")).toString()));
                            setText("de");
                            break;
                        case "\uD83C\uDDEB\uD83C\uDDF7": // French
                            flagImage.setImage(new Image(Objects.requireNonNull(getClass().getResource("/country-flags/FR.png")).toString()));
                            setText("fr");
                            break;
                        case "\uD83C\uDDEA\uD83C\uDDF8": // Spanish
                            flagImage.setImage(new Image(Objects.requireNonNull(getClass().getResource("/country-flags/ES.png")).toString()));
                            setText("es");
                            break;
                        case "\uD83C\uDDF8\uD83C\uDDE6": // Arabic
                            flagImage.setImage(new Image(Objects.requireNonNull(getClass().getResource("/country-flags/AR.png")).toString()));
                            setText("sa");
                            break;
                        default: //English
                            flagImage.setImage(new Image(Objects.requireNonNull(getClass().getResource("/country-flags/GB.png")).toString()));
                            setText("en");
                            break;
                    }
                    setGraphic(flagImage);
                }
            }
        });
    }

    /**
     * Adds listeners to observe changes in the note content and name fields.
     * Updates the WebView and the current note's content and name whenever the text changes.
     */
    public void editNoteFunctionality() {
        // Add listener to update WebView and current note content when TextArea content changes
        noteContent.textProperty().addListener((_, _, newValue) -> {
            if(listen){
                noteMarkdown.getEngine().loadContent(parseString(newValue), "text/html");
                changeCurrentNoteContent(newValue);
            }
        });
        // Add listener to update current note name when TextField content changes
        noteName.textProperty().addListener((_, _, newValue) -> {
            if(listen){
                changeCurrentNoteName(newValue);
                saveNote(true);
            }
        });
    }

    /**
     * Adds a listener to the search bar to filter the notes based on the search string.
     */
    public void searchBarFunctionality(){
        searchBar.textProperty().addListener((_, _, newValue) -> {
            if(listen){
                searchFilterListRoutine(newValue);
            }
        });
    }

    /**
     * Adds a listener to the TableView to select a note when it is clicked.
     */
    public void selectNoteFunctionality(){
        noteTableView.getSelectionModel().selectedItemProperty().addListener((_, oldSelection, newSelection) -> {
            if(listen) {
                if (newSelection != null && !newSelection.equals(oldSelection)) {
                    synchronized (this) {
                        try{
                            saveNoteRoutine();
                            setCurrentNote(newSelection);
                            listen = false;
                            noteContent.setText(getCurrentNote().getContent());
                            noteName.setText(getCurrentNote().getName());
                            noteMarkdown.getEngine().loadContent(parseString(getCurrentNote().getContent()), "text/html");
                            collectionChoice.getSelectionModel().select(
                                    findByName(getCurrentNote().getHost(),
                                            getCurrentNote().getCollectionName()).getLocalName());
                            listen = true;
                        }
                        catch(Exception e){
                            if(connectionError(e, "")){
                                currentNote = null;
                                refreshRoutine();
                            }

                        }
                    }
                }
            }
        });
    }

    /**
     * Adds a listener to the ChoiceBox of the currentNote's collection to change the collection of the current note.
     */
    public void setCollectionChoiceFunctionality(){
        //Add listener to the ChoiceBox of the currentNote's collection, so if the user changes it, it gets updated.
        collectionChoice.getSelectionModel().selectedItemProperty().addListener((_, oldCell, newCell) -> {
            if(listen && !collectionChoice.isDisabled()) {
                if (oldCell != null && newCell != null) {
                    int code = changeCollectionOfNote(newCell);
                    if (code == 404) {
                        var alert = new Alert(Alert.AlertType.ERROR);
                        alert.initModality(Modality.APPLICATION_MODAL);
                        alert.setContentText("The server is not accessible. The operation is reversed.");
                        alert.showAndWait();
                        collectionChoice.getSelectionModel().select(
                                findByName(getCurrentNote().getHost(),
                                        getCurrentNote().getCollectionName()).getLocalName());
                    }
                    if (code == 403) {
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
            }
        });
    }

    /**
     * Adds a listener to the CollectionViewEdit ChoiceBox to change the collection of the current note.
     */
    public void viewEditCollectionFunctionality(){
        collectionViewEdit.getSelectionModel().selectedItemProperty().addListener((_, oldValue, newValue) -> {
            if(listen) {
                if (newValue != null && !newValue.equals(oldValue)) {
                    if (newValue.equals(mainCtrl.resources.getString("EditCollectionsLabel"))) {
                        listen = false;
                        collectionViewEdit.getSelectionModel().select(oldValue);
                        listen = true;
                        mainCtrl.showEdit();
                    } else if (newValue.equals(mainCtrl.resources.getString("AllLabel"))) {
                        setCurrentCollectionReference(null);
                        refreshRoutine();
                    } else {
                        try{
                            selectCollection(oldValue, newValue);
                        } catch (Exception e) {
                            if(connectionError(e, "")){
                                currentNote = null;
                                refreshRoutine();
                            }
                        }
                        refreshRoutine();
                    }
                }
            }
        });
    }

    /**
     * Adds a listener to the language choice box to change the language of the application.
     */
    public void languageFunctionality(){
        languageChoice.getSelectionModel().selectedItemProperty().addListener((_, oldValue, newValue) -> {
            if(listen) {
                if (newValue != null && oldValue != null) {
                    selectLanguage(newValue);
                    mainCtrl.restart.run();
                }
            }
        });
    }

    //// HOTKEYS ACTION METHODS

    public void openLanguages() {
        collectionChoice.hide();
        collectionViewEdit.hide();

        languageChoice.requestFocus();
        languageChoice.show();
    }

    public void selectLanguageByKey(int select){
        if(languageChoice.isFocused() && select<=languageChoice.getItems().size()) {
            languageChoice.getSelectionModel().select(select - 1);
        }
    }

    public void openView(){
        collectionChoice.hide();
        languageChoice.hide();

        collectionViewEdit.requestFocus();
        collectionViewEdit.show();
    }

    public void openChoice(){
        collectionViewEdit.hide();
        languageChoice.hide();

        collectionChoice.requestFocus();
        collectionChoice.show();
    }

    public void enterSearch(){
        collectionChoice.hide();
        collectionViewEdit.hide();
        languageChoice.hide();

        saveNoteRoutine();
        refreshRoutine();
        searchBar.requestFocus();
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
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                mainCtrl.resources.getString("DeleteNoteConfirmation"));
        alert.initModality(Modality.WINDOW_MODAL);
        alert.showAndWait();
        if(alert.getResult()==ButtonType.OK){
            try{
                fileBackend.setNote(getCurrentNote());
                fileBackend.deleteFilesByNoteId();
                deleteNote();
                refreshRoutine();
                Platform.runLater(() -> runMarker(mainCtrl.resources.getString("DeleteNoteMarker")));
            } catch (Exception e) {
                if(connectionError(e, "")){
                    currentNote = null;
                    refreshRoutine();
                }

            }
        }

    }

    /**
     * refresh from Note server
     */
    public void refreshRoutine(){
        listen = false;
        refresh();
        System.out.println("current note after refresh: " + currentNote);
        updateChoiceBoxes();

        //If the note is assigned a collection, then that collection should show up as selected for this note
        if(currentNote != null){
            collectionChoice.setDisable(false);
            collectionChoice.getSelectionModel().select(
                    findByName(getCurrentNote().getHost(),
                            getCurrentNote().getCollectionName()).getLocalName());
        }
        else
            collectionChoice.setDisable(true);

        if(currentNote!=null){
            noteContent.setText(getCurrentNote().getContent());
            noteContent.setDisable(false);
        }
        else
            noteContent.setDisable(true);

        if(titleError.getText().isEmpty()) {
            if(currentNote != null){
                noteName.setDisable(false);
                noteName.setText(getCurrentNote().getName());
            }
            else
                noteName.setDisable(true);
        }

        if(currentNote!=null){
            saveButton.setDisable(false);
            deleteButton.setDisable(false);
            addFileButton.setDisable(false);
        }
        else{
            saveButton.setDisable(true);
            deleteButton.setDisable(true);
            addFileButton.setDisable(true);
        }

        availableNotes = searchFilterList(searchBar.getText());
        noteTableView.setItems(FXCollections.observableArrayList(availableNotes));
        noteTableView.refresh();

        if(currentNote != null)
            noteMarkdown.getEngine().loadContent(parseString(getCurrentNote().getContent()), "text/html");

        if(mainCtrl.resources != null){
            languageChoice.getSelectionModel().select(mainCtrl.resources.getString("Flag"));
        }

        listen = true;
    }

    /**
     * refresh from Note server
     */
    public void refresh() {
        if(currentNote == null || findByName(currentNote.getHost(), currentNote.getCollectionName()) == null){
            currentCollectionReference = null;
            currentNote = null;
        }
        if(currentCollectionReference == null) {
            availableNotes = server.getAllNotes(mainCtrl.config.collectionReferences);
        }
        else {
            availableNotes = server.getNotesCollection(currentCollectionReference);
        }
        if(currentNote == null || !availableNotes.contains(currentNote)) {
            if(!availableNotes.isEmpty())
                currentNote = availableNotes.getFirst();
        }

    }

    public void saveNoteRoutine(){
        System.out.println("current note: " + currentNote);
        try{
            saveNote(true);
        }
        catch (ResponseStatusException e) {
            System.out.println("got an exception (response)");
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(e.getReason());
            alert.showAndWait();
            return;
        }
        catch(Exception e){
            System.out.println("got an exception (not response)");
            if (connectionError(e, "")){
                currentNote = null;
                refreshRoutine();
            }
            return;
        }
        System.out.println("refreshing!");
        //refreshRoutine();
    }

    public void addNoteRoutine(){
        saveNoteRoutine();
        mainCtrl.showAdd();
    }

    /**
     * Filters the notes found in the server based on the search string and updates the noteTableView view.
     *
     * @param s The search string used to filter the notes. If the string is blank, all notes are displayed.
     */
    public void searchFilterListRoutine(String s) {
        saveNoteRoutine();
        refreshRoutine();
        noteTableView.setItems(searchFilterList(s));
        noteTableView.refresh();
    }

    public void addFilesRoutine(){
        fileBackend.setNote(getCurrentNote());
        fileBackend.addFiles();
    }

    // CURRENT NOTE GETTERS - SETTERS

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

    // MISC GETTERS - SETTERS
    public void setCollectionReferences(ObservableList<CollectionReference> collectionReferences) {
        mainCtrl.config.collectionReferences = FXCollections.observableArrayList(collectionReferences);
    }

    public void setCurrentCollectionReference(CollectionReference currentCollectionReference) {
        this.currentCollectionReference = currentCollectionReference;
    }

    public CollectionReference getAddReference() {
        return (currentCollectionReference == null ? mainCtrl.config.collectionReferences.getFirst() : currentCollectionReference);
    }


    // FINDER METHODS

    /**
     * Finds metadata of some collection by its host address and server name.
     * It turns out that simply server name is not enough.
     * @param host host address of the collection
     * @param serverName server name of the collection
     * @return on success, return metadata
     */
    public CollectionReference findByName(String host, String serverName){
        Optional<CollectionReference> result = mainCtrl.config.collectionReferences.stream().
                filter(ref -> ref.getServerAddress().equals(host) && ref.getServerName().equals(serverName)).
                findFirst();
        return result.orElseGet(this::onMetadataNotFound);
    }

    /**
     * Finds the collection by its local title.
     * @param name local title of a collection
     * @return the collection metadata, or (most probably) null if not found.
     */
    private CollectionReference findByLocalName(String name) {
        Optional<CollectionReference> result = mainCtrl.config.collectionReferences.stream().
                filter(ref -> ref.getLocalName().equals(name)).
                findFirst();
        return result.orElse(null);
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


    // "BUTTON" METHODS (buttons and choice-box methods)

    /**
     * Deletes the current Note.
     */
    public void deleteNote() {
        if(currentNote!=null){
            server.deleteNote(currentNote, findByName(currentNote.getHost(), currentNote.getCollectionName()).getServerAddress());
            currentNote = null;
        }
    }

    /**
     * Changes collection of the current note.
     * @param newCollectionString local name of the new collection
     * @return code of the response.
     */
    public int changeCollectionOfNote(String newCollectionString) {
        CollectionReference oldCollection = findByName(currentNote.getHost(), currentNote.getCollectionName());
        CollectionReference newCollection = findByLocalName(newCollectionString);
        //Change the note's collection to the selected collection
        try{
            Pair<Note, Integer> pair = server.changeNoteCollection(currentNote, oldCollection, newCollection);
            currentNote = pair.getKey();
            refreshRoutine();
            runMarker(mainCtrl.resources.getString("ChangedNoteCollectionMarker"));
            return pair.getValue();
        } catch (Exception e) {
            if(connectionError(e, "")){
                currentNote = null;
                refreshRoutine();
            }

            return 404;
        }

    }

    public void saveNote(boolean refresh) {
        try {
            if(currentNote != null){
                currentNote = server.saveNote(currentNote, currentNote.getHost());
                titleError.setText("");
                if(refresh)
                    refreshRoutine();
            }
        }
        catch (Exception e) {
            try {
                titleError.setText(mainCtrl.resources.getString(e.getMessage()));
            } catch (Exception e1) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Filters the notes found in the server based on the search string (string is shown in both title and content)
     * and updates the noteTableView view.
     * @param s The search string used to filter the notes. If the string is blank, all notes are displayed.
     * @return the list of filtered notes.
     */
    public ObservableList<Note> searchFilterList(String s) {
        if (!s.isBlank()) {
            availableNotes = FXCollections.observableArrayList(availableNotes.stream()
                    .filter(note -> note.getName().toLowerCase().contains(s.toLowerCase())
                            || note.getContent().toLowerCase().contains(s.toLowerCase())).toList());
        }
        return FXCollections.observableArrayList(availableNotes);
    }

    /**
     * Selects a given collection of notes in CollectionViewEdit choice-box.
     * @param oldValue old collection
     * @param newValue new collection
     */
    public void selectCollection(String oldValue, String newValue) {
        if(newValue.equals("All") && !oldValue.equals(newValue)){
            currentCollectionReference = null;
        }
        else {
            currentCollectionReference = findByLocalName(newValue);
        }
        try {
            currentNote = server.saveNote(currentNote, findByName(currentNote.getHost(), currentNote.getCollectionName()).getServerAddress());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // MISC

    /**
     * IT SHOULD NEVER COME TO THIS!
     * A supposed error provider for not finding some collection.
     * It is considered that enough safeguards were put in place to avoid this at all.
     * @return ignore the return
     */
    private CollectionReference onMetadataNotFound() {
        var alert = new Alert(Alert.AlertType.ERROR);
        alert.initModality(Modality.APPLICATION_MODAL);
        alert.setContentText(mainCtrl.resources.getString("MetaDataNotFoundError"));
        alert.showAndWait();
        return null;
    }

    /**
     * Creates a condition for naming notes in TableView.
     * @param n noteTableView cell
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
                mainCtrl.config.collectionReferences.stream().map(CollectionReference::getLocalName).toList());
    }

    public void selectLanguage(String newValue) {
        Dictionary<String, String> flagToCountry = new Hashtable<>();
        flagToCountry.put("\uD83C\uDDF3\uD83C\uDDF1", "nl");
        flagToCountry.put("\uD83C\uDDE9\uD83C\uDDEA", "de");
        flagToCountry.put("\uD83C\uDDEB\uD83C\uDDF7", "fr");
        flagToCountry.put("\uD83C\uDDEA\uD83C\uDDF8", "es");
        flagToCountry.put("\uD83C\uDDF8\uD83C\uDDE6", "sa");
        var newLang = flagToCountry.get(newValue);
        if (newLang == null) {
            newLang = "en";
        }

        mainCtrl.config.language = newLang;
    }

    public void setMarker(){
        marker.setText("");
        marker.setAlignment(Pos.BASELINE_CENTER);
    }

    /**
     * Puts a given message to the marker for one second.
     * @param s given message
     */
    public void runMarker(String s){
        marker.setText(s);
        Timeline hideTimeline = new Timeline(
                new KeyFrame(Duration.millis(2000), event -> marker.setText(""))
        );
        hideTimeline.play();
    }

    /**
     * Puts a special marker that some collections are unavailable, with a timeout of 2 seconds.
     * This marker persists until an update.
     */
    public void runMarkerCollectionsUnavailable(){
        Timeline showTimeline = new Timeline(
                new KeyFrame(Duration.millis(2000), _ -> marker.setText(mainCtrl.resources.getString("CollectionUnavailableMarker")))
        );
        showTimeline.play();
    }

    /**
     * Checks if an exception is due to the connection issues.
     * @param e exception thrown
     * @param flag (for now there's only the flag for disabling error, making the method purely informative)
     * @return true if connection problem, false otherwise
     */
    public boolean connectionError(Exception e, String flag){
        System.out.println(e);
        if(e instanceof RuntimeException && e.getMessage().contains("ConnectionException")){
            if(!flag.equals("--disable-errors"))
                Platform.runLater(() -> {
                    var alert = new Alert(Alert.AlertType.ERROR);
                    alert.initModality(Modality.APPLICATION_MODAL);
                    alert.setContentText(mainCtrl.resources.getString("ConnectionError"));
                    alert.showAndWait();
                });

            return true;
        }
        return false;
    }
}