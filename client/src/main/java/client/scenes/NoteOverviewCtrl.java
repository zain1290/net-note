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
package client.scenes;

import client.observer.FiveSecObserver;
import client.scenesBackend.FileCtrlBackend;
import client.scenesBackend.NoteBackend;
import client.subject.FiveSecSubject;
import com.google.inject.Inject;
import commons.CollectionMetadata;
import commons.Note;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.web.WebView;
import javafx.stage.Modality;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class NoteOverviewCtrl implements Initializable, FiveSecObserver {

    private final MainCtrl mainCtrl;
    public final FiveSecSubject scheduler;
    final NoteBackend backend;
    final FileCtrlBackend fileBackend;

    @FXML
    private WebView noteMarkdown;
    @FXML
    private TextArea noteContent;
    @FXML
    private TextField noteName;
    @FXML
    private TableView<Note> table;
    @FXML
    private TableColumn<Note, String> nameCol;
    @FXML
    private TextField searchBar;
    @FXML
    private ChoiceBox<String> collectionChoice;
    @FXML
    public ComboBox<String> languageChoice;
    @FXML
    private ChoiceBox<String> collectionViewEdit;



    @Inject
    public NoteOverviewCtrl(MainCtrl mainCtrl, FiveSecSubject scheduler,
                            NoteBackend backend) {
        this.mainCtrl = mainCtrl;
        this.scheduler = scheduler;
        this.backend = backend;
        this.fileBackend = new FileCtrlBackend();
    }

    /**
     * Initializes the NoteOverview scene, and loads the contents of currentNote.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
    }

    public void setup(){
        readCollections();
        nameCol.setCellValueFactory(backend::namingNotes);
        scheduler.addObserver(this);
        scheduler.start();
        initializeChoiceBoxes();
        refresh();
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

        languageChoice.setStyle("-fx-font-family: 'Arial Unicode MS';");

        ObservableList<String> result = backend.getListNamesCollections();
        collectionViewEdit.getItems().setAll(result);
        collectionChoice.getItems().setAll(result);

        collectionViewEdit.getItems().addFirst(mainCtrl.resources.getString("AllLabel"));
        collectionViewEdit.getItems().add(mainCtrl.resources.getString("EditCollectionsLabel"));
        collectionViewEdit.getSelectionModel().select(mainCtrl.resources.getString("AllLabel"));

//        languageChoice.setCellFactory((ListView<String> item) -> {
//            ListCell<String> cell = new ListCell<>();
//            switch (item) {
//                case "EN":
//                    cell.setGraphic(new ImageView("src/main/resources/country-flags/GB.png"));
//                    cell.setText("EN");
//                default:
//                    cell.setGraphic(new ImageView("src/main/resources/country-flags/GB.png"));
//                    cell.setText("EN");
//            }
//
//            return cell;
//        });

        languageChoice.getItems().add("\uD83C\uDDFA\uD83C\uDDF8"); // English (us)
        languageChoice.getItems().add("\uD83C\uDDF3\uD83C\uDDF1"); // Dutch (nl)
        languageChoice.getItems().add("\uD83C\uDDE9\uD83C\uDDEA"); // German (de)
        languageChoice.getItems().add("\uD83C\uDDEB\uD83C\uDDF7"); // French (fr)
        languageChoice.getItems().add("\uD83C\uDDEA\uD83C\uDDF8"); // Spanish (es)
        languageChoice.getItems().add("\uD83C\uDDF8\uD83C\uDDE6"); // Arabic (sa)

        // Set custom cell factory for language choice
        languageChoice.setCellFactory(listView -> new ListCell<String>() {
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
                        case "\uD83C\uDDFA\uD83C\uDDF8":
                            flagImage.setImage(new Image(getClass().getResource("/country-flags/GB.png").toString()));
                            setText("en");
                            break;
                        case "\uD83C\uDDF3\uD83C\uDDF1": // Dutch
                            flagImage.setImage(new Image(getClass().getResource("/country-flags/NL.png").toString()));
                            setText("nl");
                            break;
                        case "\uD83C\uDDE9\uD83C\uDDEA": // German
                            flagImage.setImage(new Image(getClass().getResource("/country-flags/DE.png").toString()));
                            setText("de");
                            break;
                        case "\uD83C\uDDEB\uD83C\uDDF7": // French
                            flagImage.setImage(new Image(getClass().getResource("/country-flags/FR.png").toString()));
                            setText("fr");
                            break;
                        case "\uD83C\uDDEA\uD83C\uDDF8": // Spanish
                            flagImage.setImage(new Image(getClass().getResource("/country-flags/ES.png").toString()));
                            setText("es");
                            break;
                        case "\uD83C\uDDF8\uD83C\uDDE6": // Arabic
                            flagImage.setImage(new Image(getClass().getResource("/country-flags/AR.png").toString()));
                            setText("sa");
                            break;
                        default:
                            flagImage.setImage(new Image(getClass().getResource("/country-flags/random.png").toString()));
                            setText("?");
                            break;
                    }
                    setGraphic(flagImage);
                }
            }
        });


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
            backend.changeCurrentNoteContent(newValue);
        });
        // Add listener to update current note name when TextField content changes
        noteName.textProperty().addListener((observable, oldValue, newValue) -> {
            backend.changeCurrentNoteName(newValue);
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
                    backend.saveNote();
                    collectionChoice.getSelectionModel().select(-1);
                    backend.setCurrentNote(newSelection);
                    noteContent.setText(backend.getCurrentNote().getContent());
                    noteName.setText(backend.getCurrentNote().getName());
                    noteMarkdown.getEngine().loadContent(parseString(backend.getCurrentNote().getContent()), "text/html");
                    collectionChoice.getSelectionModel().select(
                            backend.findByName(backend.getCurrentNote().getHost(),
                                    backend.getCurrentNote().getCollectionName()).getLocalName());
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
                int code = backend.changeCollectionOfNote(newsel);
                if(code == 404){
                    var alert = new Alert(Alert.AlertType.ERROR);
                    alert.initModality(Modality.APPLICATION_MODAL);
                    alert.setContentText("The server is not accessible. The operation is reversed.");
                    alert.showAndWait();
                    collectionChoice.getSelectionModel().select(
                            backend.findByName(backend.getCurrentNote().getHost(),
                                    backend.getCurrentNote().getCollectionName()).getLocalName());
                }
                if(code == 403){
                    var alert = new Alert(Alert.AlertType.ERROR);
                    alert.initModality(Modality.APPLICATION_MODAL);
                    alert.setContentText("There is a note with the same name in the target collection.\n" +
                            "The operation is reversed.");
                    alert.showAndWait();
                    collectionChoice.getSelectionModel().select(
                            backend.findByName(backend.getCurrentNote().getHost(),
                                    backend.getCurrentNote().getCollectionName()).getLocalName());
                }
                refresh();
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
                    backend.setCurrentMD(null);
                    refresh();
                }
                else{
                    backend.selectCollection(oldValue, newValue);
                    refresh();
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
                backend.selectLanguage(newValue);
                try {
                    writeCollections();
                    mainCtrl.restart.run();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        });
    }

    public void addNote() {
        mainCtrl.showAdd();
    }

    public void deleteNote() {
        fileBackend.setNote(backend.getCurrentNote());
        fileBackend.deleteFilesByNoteId();
        backend.deleteNote();
        refresh();
    }

    public void saveNote(){
        try{
            backend.saveNote();
        }
        catch (ResponseStatusException e) {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(e.getReason());
            alert.showAndWait();
            return;
        }
        refresh();
    }

    /**
     * refresh from Note server
     */
    public void refresh() {
        if(backend.refresh()){
            noDefaultCollection();
            initializeChoiceBoxes();
        }

        //If the note is assigned a collection, then that collection should show up as selected for this note
        collectionChoice.getSelectionModel().select(
                backend.findByName(backend.getCurrentNote().getHost(),
                        backend.getCurrentNote().getCollectionName()).getLocalName());

        noteContent.setText(backend.getCurrentNote().getContent());
        noteName.setText(backend.getCurrentNote().getName());

        table.setItems(backend.getData());
        table.refresh();

        noteMarkdown.getEngine().loadContent(parseString(backend.getCurrentNote().getContent()), "text/html");

        if(mainCtrl.resources != null){
            languageChoice.getSelectionModel().select(mainCtrl.resources.getString("Flag"));
        }
    }

    /**
     * Creates a default collection if no collection is available, and notifies the user.
     */
    public void noDefaultCollection() {

        var alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initModality(Modality.APPLICATION_MODAL);
        alert.setContentText(mainCtrl.resources.getString("NoCollectionError"));
        alert.showAndWait();
    }

    /**
     * Converts the string from Markdown to HTML.
     *
     * @param string the string to be converted
     * @return the HTML representation of the string
     */
    public static String parseString(String string){
        Parser parser = Parser.builder().build();
        Node document = parser.parse(string);
        HtmlRenderer renderer = HtmlRenderer.builder().build();
        return renderer.render(document);
    }

    /**
     * Filters the notes found in the server based on the search string and updates the table view.
     *
     * @param s The search string used to filter the notes. If the string is blank, all notes are displayed.
     */
    public void searchFilterList(String s) {
        saveNote();
        refresh();
        table.setItems(backend.searchFilterList(s));
        table.refresh();
    }

    public void readCollections(){
        try{
            backend.readCollections();
        } catch (IOException e) {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(mainCtrl.resources.getString("ReadCollectionError"));
            alert.showAndWait();
        }
    }

    /**
     * At the close request, writes collections into a file.
     */
    public void writeCollections(){
        try{
            backend.writeCollections();
        }
        catch (IOException e) {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(mainCtrl.resources.getString("WriteCollectionError"));
            alert.showAndWait();
        }
    }

    public void addFiles(){
        fileBackend.setNote(backend.getCurrentNote());
        fileBackend.addFiles();
    }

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
        return backend.onMetadataNotFound();
    }

    /**
     * Saves the note to the server every five seconds.
     */
    @Override
    public void onFiveSec() {
        try {
            backend.onFiveSec();
        }
        catch (ResponseStatusException e) {
            Platform.runLater(()->{
                var alert = new Alert(Alert.AlertType.ERROR);
                alert.initModality(Modality.APPLICATION_MODAL);
                alert.setContentText("Error while autosaving:\n" + e.getReason());
                alert.showAndWait();});
        }
    }

}