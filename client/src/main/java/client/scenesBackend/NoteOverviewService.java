package client.scenesBackend;

import client.scenes.MainCtrl;
import client.subject.FiveSecSubject;
import client.utils.FileSelector;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.CollectionReference;
import commons.FileEntity;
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
import javafx.scene.layout.HBox;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Text;
import javafx.scene.web.WebView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.util.Pair;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.web.server.ResponseStatusException;

import java.io.File;
import java.util.*;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NoteOverviewService {

    private final MainCtrl mainCtrl;
    private final ServerUtils server;

    public FiveSecSubject scheduler;

    private List<Note> availableNotes = List.of();
    private Note currentNote;
    private List<File> currentNoteFiles = new ArrayList<>();

    private final String downloadPath = "src/files/";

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

    // Last 2 uploaded files
    public HBox file1Box;
    public HBox file2Box;
    public TextField file1;
    public TextField file2;

    private boolean listen = true;

    // CONSTRUCTORS

    @Inject
    public NoteOverviewService(MainCtrl mainCtrl, ServerUtils server) {
        this.mainCtrl = mainCtrl;
        this.server = server;
    }

    // UI LOGIC

    public void setup(){
        nameCol.setCellValueFactory(this::namingNotes);
        noteMarkdown.getEngine().setUserStyleSheetLocation(getClass().getResource("/style.css").toString());
        noteMarkdown.setFocusTraversable(false);
        setupFileElements();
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

    private void setupFileElements(){
        file1Box.setVisible(false);
        file2Box.setVisible(false);
        file1.setDisable(false);
        file2.setDisable(false);
    }

    private void initializeAutosaveFunctionality() {
        scheduler = new FiveSecSubject(() -> Platform.runLater( () -> {
            try{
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
                noteMarkdown.getEngine().loadContent(parseString(checkFileMarkDown(newValue)), "text/html");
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
                            noteMarkdown.getEngine().loadContent(parseString(checkFileMarkDown(getCurrentNote().getContent())), "text/html");
                            collectionChoice.getSelectionModel().select(
                                    findByName(getCurrentNote().getHost(),
                                            getCurrentNote().getCollectionName()).getLocalName());
                            initializeRefreshFiles();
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
     * Converts the string from Markdown to HTML and sets a maximum size for images.
     *
     * @param string the string to be converted
     * @return the HTML representation of the string
     */
    public String parseString(String string){
        Parser parser = Parser.builder().build();
        Node document = parser.parse(string);
        HtmlRenderer renderer = HtmlRenderer.builder()
                .attributeProviderFactory(context -> (node, tagName, attributes) -> {
                    if (tagName.equals("img")) {
                        attributes.put("style", "max-width: 200px; max-height: 200px;");
                    }
                })
                .build();
        return renderer.render(document);
    }
    /**
     * Replaces image paths in the given Markdown content with the server URL prefix.
     * This method finds all image paths in the Markdown content and replaces them with
     * the server URL prefix, ensuring that the image paths are correctly formatted for the server.
     *
     * @param content the Markdown content containing image paths to be replaced
     * @return the updated content with image paths replaced by the server URL prefix
     */
    public String checkFileMarkDown(String content){
        Pattern pattern = Pattern.compile("!\\[([^\\]]*)\\]\\(([^)]+)\\)");
        Matcher matcher = pattern.matcher(content);
        StringBuffer builder = new StringBuffer();
        while (matcher.find()) {
            String url = matcher.group(2).replace(" ", "%20");
            String replacement = "![" + matcher.group(1) + "](" + findByName(currentNote.getHost(),
                    currentNote.getCollectionName()).getServerAddress() +
                    "api/files/get/" + Long.toString(currentNote.getId()) + "/" +
                    url +  ")";
            matcher.appendReplacement(builder, replacement);
        }
        matcher.appendTail(builder);
        return builder.toString();
    }

    public void deleteNoteRoutine(){
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                mainCtrl.resources.getString("DeleteNoteConfirmation"));
        alert.initModality(Modality.WINDOW_MODAL);
        alert.showAndWait();
        if(alert.getResult()==ButtonType.OK){
            try{
                if(currentNoteFiles != null && !currentNoteFiles.isEmpty())
                server.deleteFilesByNoteId(downloadPath, Long.toString(currentNote.getId()),
                        findByName(currentNote.getHost(), currentNote.getCollectionName()).getServerAddress());
                deleteNote();
                refreshRoutine();
                Platform.runLater(() -> runMarker(mainCtrl.resources.getString("DeleteNoteMarker")));
            } catch (Exception e) {
                if(connectionError(e, "")){
                    currentNote = null;
                    currentNoteFiles = null;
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

        addNoteButton.setDisable(mainCtrl.config.collectionReferences.isEmpty());

        availableNotes = searchFilterList(searchBar.getText());
        noteTableView.setItems(FXCollections.observableArrayList(availableNotes));
        noteTableView.refresh();

        if(currentNote != null)
            noteMarkdown.getEngine().loadContent(parseString(checkFileMarkDown(getCurrentNote().getContent())), "text/html");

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
        if(currentNote != null) {
            initializeRefreshFiles();
        }
    }

    public void saveNoteRoutine(){
        try{
            saveNote(true);
        }
        catch (ResponseStatusException e) {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(e.getReason());
            alert.showAndWait();
            return;
        }
        catch(Exception e){
            if (connectionError(e, "")){
                currentNote = null;
                currentNoteFiles = null;
                refreshRoutine();
            }
            return;
        }
        //refreshRoutine();
    }

    public void addNoteRoutine(){
        saveNoteRoutine();
        if(!addNoteButton.isDisabled())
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
        String oldNoteId = Long.toString(currentNote.getId());
        CollectionReference oldCollection = findByName(currentNote.getHost(), currentNote.getCollectionName());
        CollectionReference newCollection = findByLocalName(newCollectionString);
        //Change the note's collection to the selected collection
        try{
            Pair<Note, Integer> pair = server.changeNoteCollection(currentNote, oldCollection, newCollection);
            currentNote = pair.getKey();
            updateFilesNoteId(oldNoteId);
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

    // EMBEDDED FILES METHODS

    /**
     * Selects files of a specific Note and uploads them to the server.
     * This method opens a file selector dialog to allow the user to select files.
     * If files are selected and the current note is set, it uploads each file to the server.
     * After uploading, it refreshes the list of files associated with the current note.
     */
    public void addFilesRoutine(){
        List<File> files = FileSelector.selectFiles(new Stage());
        if (files != null) {
            if(currentNote == null){
                System.err.println("Note not set");
            }
            for (File file : files) {
                server.uploadFile(file, Long.toString(currentNote.getId()),
                        findByName(currentNote.getHost(), currentNote.getCollectionName()).getServerAddress());
            }
            initializeRefreshFiles();
        }
    }

    /**
     * Update the noteId of the files associated with the current note
     * @param oldNoteId the old noteId
     */
    public void updateFilesNoteId(String oldNoteId){
        server.updateFilesNoteId(downloadPath, oldNoteId, Long.toString(currentNote.getId()),
                findByName(currentNote.getHost(), currentNote.getCollectionName()).getServerAddress());
    }

    /**
     * Edits the name of a file associated with the current note.
     * This method sends a request to the server to change the file name and changes the file name locally.
     *
     * @param fileName the current name of the file
     * @param newFileName the new name for the file
     */
    public void editFileNameRoutine(String fileName, String newFileName){
        String oldFilePath = downloadPath + Long.toString(currentNote.getId()) + File.separator + fileName;
        String newFilePath = downloadPath + Long.toString(currentNote.getId()) + File.separator + newFileName;
        File oldFile = new File(oldFilePath);
        File newFile = new File(newFilePath);

        if(!currentNoteFiles.contains(newFile) && currentNoteFiles.contains(oldFile)) {
            server.editFileName(downloadPath, fileName, newFileName, Long.toString(currentNote.getId()),
                    findByName(currentNote.getHost(), currentNote.getCollectionName()).getServerAddress());
            currentNoteFiles.remove(oldFile);
            currentNoteFiles.add(newFile);
        }
    }

    /**
     * Deletes a file associated with the current note from the server.
     * This method sends a request to the server to delete the specified file
     * and then refreshes the list of files associated with the current note.
     *
     * @param fileName the name of the file to be deleted
     */
    public void deleteFileRoutine(String fileName){
        server.deleteFile(fileName, downloadPath, Long.toString(currentNote.getId()),
                findByName(currentNote.getHost(), currentNote.getCollectionName()).getServerAddress());
        initializeRefreshFiles();
    }

    /**
     * Downloads a file associated with the current note to a specific path from the server.
     * This method sends a request to the server to download the specified file
     * and saves it to the given path.
     *
     * @param fileName the name of the file to be downloaded
     * @param pathName the path where the file should be saved
     */
    public void downloadFileRoutine(String fileName, String pathName){
        server.downloadFile(fileName, pathName, Long.toString(currentNote.getId()),
                findByName(currentNote.getHost(), currentNote.getCollectionName()).getServerAddress());
    }

    /**
     * Initializes and refreshes the files associated with the current note.
     * This method retrieves the list of file entities associated with the current note from the server,
     * checks if the files exist locally, and downloads them if they do not.
     * It also ensures that the list of current note files is updated with the newly downloaded files.
     */
    public void initializeRefreshFiles(){
        List<FileEntity> fileEntities = server.getFilesEntitiesByNoteId(Long.toString(currentNote.getId()),
                findByName(currentNote.getHost(), currentNote.getCollectionName()).getServerAddress());
        currentNoteFiles.clear();
        for(FileEntity fileEntity : fileEntities){
            File file = new File(downloadPath + Long.toString(currentNote.getId())+
                    File.separator + fileEntity.getFileName());
            if(!currentNoteFiles.contains(file)){
                if(!file.exists()) {
                    downloadFileRoutine(file.getName(), file.getParent());
                }
                currentNoteFiles.add(file);
            }
        }
        setTextFiles();
    }

    /**
     * Sets the text of the file text fields based on the current note files.
     * If there are no files associated with the current note, the text fields are hidden.
     * If there is only one file, the first text field is set to the file name and shown.
     * If there are two files, the first text field is set to the last file name and shown,
     * and the second text field is set to the second-to-last file name and shown.
     */
    public void setTextFiles(){
        file1Box.setVisible(false);
        file2Box.setVisible(false);
        file1.setText("");
        file2.setText("");
        file1.setEditable(false);
        file2.setEditable(false);
        if(!currentNoteFiles.isEmpty()){
            file1.setText(currentNoteFiles.get(currentNoteFiles.size()-1).getName());
            file1Box.setVisible(true);
            if(currentNoteFiles.size() > 1){
                file2.setText(currentNoteFiles.get(currentNoteFiles.size()-2).getName());
                file2Box.setVisible(true);
            }
        }
        file1.setOnMouseClicked(event -> {
            if (!file1.isEditable()) {
                downloadSpecificFileRoutine(file1.getText());
            }
        });
        file2.setOnMouseClicked(event -> {
            if (!file2.isEditable()) {
                downloadSpecificFileRoutine(file2.getText());
            }
        });
    }

    public void editFile1Routine() {
        String oldFileName = file1.getText();
        file1.setEditable(true);
        file1.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue) {
                file1.setEditable(false);
                if (!oldFileName.equals(file1.getText())) {
                    editFileNameRoutine(oldFileName, file1.getText());
                }
            }
        });
    }

    public void editFile2Routine() {
        String oldFileName = file2.getText();
        file2.setEditable(true);
        file2.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue) {
                file2.setEditable(false);
                if(!oldFileName.equals(file2.getText())) {
                    editFileNameRoutine(oldFileName, file2.getText());
                }
            }
        });

    }

    public void deleteFile1Routine() {
        deleteFileRoutine(file1.getText());
    }

    public void deleteFile2Routine() {
        deleteFileRoutine(file2.getText());
    }

    public void downloadRoutine() {
        File downloadDirectory = FileSelector.selectDirectory(new Stage());
        if (downloadDirectory != null) {
            List<FileEntity> fileEntities = server.getFilesEntitiesByNoteId(Long.toString(currentNote.getId()),
                    findByName(currentNote.getHost(), currentNote.getCollectionName()).getServerAddress());
            for(FileEntity fileEntity : fileEntities){
                downloadFileRoutine(fileEntity.getFileName(), downloadDirectory.getAbsolutePath());
            }
        }
    }

    public void downloadSpecificFileRoutine(String fileName) {
        File downloadDirectory = FileSelector.selectDirectory(new Stage());
        if (downloadDirectory != null) {
            downloadFileRoutine(fileName, downloadDirectory.getAbsolutePath());
        }
    }
}