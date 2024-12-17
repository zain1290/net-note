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
import client.subject.FiveSecSubject;
import client.utils.FileHandler;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Collection;
import commons.Note;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.web.WebView;
import javafx.stage.Modality;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class NoteOverviewCtrl implements Initializable, FiveSecObserver {

    private final ServerUtils server;
    private final MainCtrl mainCtrl;
    private final FiveSecSubject scheduler;
    private final FileHandler handler;

    private List<Note> localNotes;
    private Note currentNote;
    private Collection selectedCollection;

    private List<Collection> localCollections = new ArrayList<>();

    private ObservableList<Note> data;

    private FiveSecSubject syncEventGenerator;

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
    private ChoiceBox<String> collectionViewEdit;


    @Inject
    public NoteOverviewCtrl(ServerUtils server, MainCtrl mainCtrl, FiveSecSubject scheduler,
                            FileHandler handler) {
        this.server = server;
        this.mainCtrl = mainCtrl;
        this.scheduler = scheduler;
        this.handler = handler;
    }

    /**
     * Initializes the NoteOverview scene, and loads the contents of currentNote.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        readCollections();
        nameCol.setCellValueFactory(n -> new SimpleStringProperty(n.getValue().getName()));

        scheduler.addObserver(this);
        scheduler.start();
        refresh();
        editNoteFunctionality();
    }

    public void addNote() {
        mainCtrl.showAdd();
    }

    public void deleteNote() {
        server.deleteNote(currentNote);

        refresh();
    }

    /**
     * refresh from Note server
     */
    public void refresh() {
        //Get notes from server and open the first, if the server's empty, add an Untitled Note automatically and open that
        localNotes = server.getNotes();
        if (localNotes == null || localNotes.isEmpty()) {
            try {
                server.addNote(new Note("Untitled Note"));
            } catch (ResponseStatusException e) {
                var alert = new Alert(Alert.AlertType.ERROR);
                alert.initModality(Modality.APPLICATION_MODAL);
                alert.setContentText(e.getMessage());
                alert.showAndWait();
                return;
            }

            localNotes = server.getNotes();
        }
        if(!localNotes.contains(currentNote) || currentNote == null) {
            currentNote = localNotes.getFirst();
        }
        
        noteContent.setText(currentNote.getContent());
        noteName.setText(currentNote.getName());

        data = FXCollections.observableList(localNotes);
        table.setItems(data);
        table.refresh();

        //localCollections = server.getCollections(); Doesn't seem to work right now.

        collectionChoice.getItems().clear();
        collectionChoice.getItems().add("All");

        collectionViewEdit.getItems().clear();
        collectionViewEdit.getItems().add("All");

        for (Collection collection : localCollections) {
            collectionChoice.getItems().add(collection.getName());
            collectionViewEdit.getItems().add(collection.getName());
        }
        collectionViewEdit.getItems().add("Edit Collections");
        collectionViewEdit.getSelectionModel().select("All");

        //If the note is assigned a collection, then that collection should show up as selected for this note
        if(currentNote.getCollection() != null) {
            collectionChoice.getSelectionModel().select(currentNote.getCollection().getName());
        }
        else{ //If the currentNote is unassigned, default to All
            collectionChoice.getSelectionModel().select("All");
        }

        if (Thread.currentThread().getName().equals("main")) {
            noteMarkdown.getEngine().loadContent(parseString(currentNote.getContent()), "text/html");
        }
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
     * Adds listeners to observe changes in the note content and name fields.
     * Updates the WebView and the current note's content and name whenever the text changes.
     */
    public void editNoteFunctionality() {
        // Add listener to update WebView and current note content when TextArea content changes
        noteContent.textProperty().addListener((observable, oldValue, newValue) -> {
            noteMarkdown.getEngine().loadContent(parseString(newValue), "text/html");
            currentNote.setContent(newValue);
        });

        // Add listener to update current note name when TextField content changes
        noteName.textProperty().addListener((observable, oldValue, newValue) -> {
            currentNote.setName(newValue);
        });

        searchBar.textProperty().addListener((observable, oldValue, newValue) -> {
            searchFilterList(newValue);
        });

        // Add a listener to the TableView's selection model to handle changes in the selected item
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                currentNote = newSelection;
                noteContent.setText(currentNote.getContent());
                noteName.setText(currentNote.getName());
                noteMarkdown.getEngine().loadContent(parseString(currentNote.getContent()), "text/html");
            }
        });

        //Add listener to the ChoiceBox of the currentNote's collection, so if the user changes it, it gets updated.
        collectionChoice.setOnAction((event) -> {
            int selectedIndex = collectionChoice.getSelectionModel().getSelectedIndex();
            int selectedCollectionIndex = selectedIndex - 1; //Since the ChoiceBox has one extra option on the top: All, and then lists all the collections in localCollections

            //Safeguard for if the event really is a valid click
            if(selectedCollectionIndex >= 0 && selectedCollectionIndex < localCollections.size()) {
                Collection selectedCollection = localCollections.get(selectedCollectionIndex);

                //Change the note's collection to the selected collection
                changeCollectionOfNote(currentNote, selectedCollection);

                //Save the note
                server.saveNote(currentNote);
            }

        });

        collectionViewEdit.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if(newValue != null) {
                if (newValue.equals("Edit Collections")) {
                    mainCtrl.showEdit();
                }
            }
        });
    }

    /**
     * Saves the note to the server every five seconds.
     */
    @Override
    public void onFiveSec() {
        try {
            server.saveNote(currentNote);
        }
        catch (ResponseStatusException e) {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(e.getReason());
            alert.showAndWait();
        }
    }

    public void save(){
        try{
            for(Note note : localNotes)
                note = server.saveNote(note);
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
     * Filters the notes found in the server based on the search string and updates the table view.
     *
     * @param s The search string used to filter the notes. If the string is blank, all notes are displayed.
     */
    public void searchFilterList(String s) {
        refresh();
        if (!s.isBlank()) {
            localNotes = localNotes.stream()
                    .filter(note -> note.getName().contains(s)
                            || note.getContent().contains(s)).toList();
            data = FXCollections.observableList(localNotes);
            table.setItems(data);
        }
    }

    /**
     * Change the collection of a note
     * @param note The note to change the collection of
     * @param newCollection The collection to add the note to
     */
    public void changeCollectionOfNote(Note note, Collection newCollection){
        //Get the old collection of the note
        Collection oldCollection = note.getCollection();

        //Set the new collection of the note
        note.setCollection(newCollection);

        //Remove the note from the old collection's note list
        List<Note> oldCollectionList = oldCollection.getNotes();

        oldCollectionList.remove(note);
        oldCollection.setNotes(oldCollectionList);

        //Add the note to the new collection's note list
        List<Note> newCollectionList = newCollection.getNotes();

        newCollectionList.add(note);
        newCollection.setNotes(newCollectionList);
    }

    public void readCollections(){
        try{
            localCollections = handler.read();
        } catch (IOException e) {
            System.out.println(e.getMessage());
            System.out.println(e.getStackTrace());
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText("Error encountered while fetching the collection database." +
                    "We do not know exactly why.");
            alert.showAndWait();
        }
        if(localCollections.isEmpty()){
            var alert = new Alert(Alert.AlertType.INFORMATION);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText("There were no collections to fetch.");
            alert.showAndWait();
        }
    }

    public void mockCollections(){
        localCollections = List.of(new Collection("kek"), new Collection("cheburek"));
    }

    public void saveCollections() {
        mockCollections();//for testing purposes only!
        try{
            handler.write(localCollections);
        } catch (IOException e) {
            System.out.println(e.getMessage());
            System.out.println(e.getStackTrace());
        }
    }

}