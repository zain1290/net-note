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
import client.Config;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.CollectionMetadata;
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
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;


public class NoteOverviewCtrl implements Initializable, FiveSecObserver {

    private final ServerUtils server;
    private final MainCtrl mainCtrl;
    private final FiveSecSubject scheduler;
    private final Config handler;

    private List<Note> availableNotes;
    protected Note currentNote;

    protected ObservableList<CollectionMetadata> collectionMD = FXCollections.observableArrayList();
    private CollectionMetadata currentMD = null;
    CollectionMetadata defaultMD = null;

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
                            Config handler) {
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
        initializeCollections();
        scheduler.addObserver(this);
        scheduler.start();
        refresh();
        editNoteFunctionality();
    }

    void initializeCollections(){
        collectionChoice.getItems().clear();
        collectionViewEdit.getItems().clear();
        collectionViewEdit.getItems().add("All");

        for (CollectionMetadata md : collectionMD) {
            collectionChoice.getItems().add(md.getLocalName());
            collectionViewEdit.getItems().add(md.getLocalName());
        }
        collectionViewEdit.getItems().add("Edit Collections");
        collectionViewEdit.getSelectionModel().select("All");
    }

    public void addNote() {
        mainCtrl.showAdd();
    }

    public void deleteNote() {
        server.deleteNote(currentNote, findByName(currentNote.getCollectionName()).getServerAddress());

        refresh();
    }

    /**
     * refresh from Note server
     */
    public void refresh() {
        //Get notes from server and open the first, if the server's empty, add an Untitled Note automatically and open that
        System.out.println("tried fetching notes");
        System.out.println(collectionMD);
        if(currentMD == null)
            availableNotes = server.getAllNotes(collectionMD);
        else
            availableNotes = server.getNotesCollection(currentMD);

        if(defaultMD == null){
           if(!collectionMD.isEmpty()){
               for(CollectionMetadata md: collectionMD)
                   if(md.isDefault())
                       defaultMD = md;
           }
           else
               noDefaultCollection();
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
                availableNotes = server.getAllNotes(collectionMD);
            }
            else{
                availableNotes = server.getNotesCollection(currentMD);
                System.out.println("yes current collection");
            }
        }
        System.out.println("Available Notes:");
        System.out.println(availableNotes);
        if(!availableNotes.contains(currentNote) || currentNote == null) {
            currentNote = availableNotes.getFirst();
        }
        
        noteContent.setText(currentNote.getContent());
        noteName.setText(currentNote.getName());

        data = FXCollections.observableList(availableNotes);
        table.setItems(data);
        table.refresh();



        //If the note is assigned a collection, then that collection should show up as selected for this note
        System.out.println("tried selecting appropriate collection based on note");
        System.out.println(currentNote);
        if(currentNote!=null && currentNote.getCollectionName() != null) {
            collectionChoice.getSelectionModel().select(findByName(currentNote.getCollectionName()).getLocalName());
        }
        else{
            // oops, maybe we should set a default note?
        }
        if (Thread.currentThread().getName().equals("main")) {
            noteMarkdown.getEngine().loadContent(parseString(currentNote.getContent()), "text/html");
        }
    }

    /**
     * Finds metadata of some collection by its server name
     * @param name server name of the collection
     * @return on success, return metadata
     */
    private CollectionMetadata findByName(String name){
        Optional<CollectionMetadata> res = collectionMD.stream().
                filter(md -> md.getServerName().equals(name)).
                findFirst();
        return onMetadataNotFound(res);
    }

    /**
     * Creates a default collection if no collection is available, and notifies the user.
     */
    private void noDefaultCollection() {
        CollectionMetadata newCollection = new CollectionMetadata("Default Collection", "default",
                "http://localhost:8080/");
        newCollection.setDefault(true);
        defaultMD = newCollection;
        System.out.println(collectionMD.getClass());
        collectionMD.add(newCollection);
        try{
            server.addCollection(defaultMD);
        }
        catch (Exception e){

        }

        var alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initModality(Modality.APPLICATION_MODAL);
        alert.setContentText("You have no collections.\n " +
                "A default collection is created");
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
            CollectionMetadata oldCollection = findByName(currentNote.getCollectionName());
            int selectedIndex = collectionChoice.getSelectionModel().getSelectedIndex();
            int selectedCollectionIndex = selectedIndex - 1; //Since the ChoiceBox has one extra option on the top: All, and then lists all the collections in collectionMD

            //Safeguard for if the event really is a valid click
            if(selectedCollectionIndex >= 0 && selectedCollectionIndex < collectionMD.size()) {
                CollectionMetadata selectedCollection = collectionMD.get(selectedCollectionIndex);

                //Change the note's collection to the selected collection
                changeCollectionOfNote(currentNote, oldCollection, selectedCollection);

                //Save the note
                currentNote = server.saveNote(currentNote, findByName(currentNote.getCollectionName()).getServerAddress());
            }

        });

        collectionViewEdit.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            System.out.println("This the Collection View change");
            System.out.println(oldValue);
            System.out.println(newValue);
            if(newValue != null && oldValue!=null) {
                if (newValue.equals("Edit Collections")) {
                    mainCtrl.showEdit();
                    collectionViewEdit.getSelectionModel().select(oldValue);
                }
                else if(newValue.equals("All") && !oldValue.equals(newValue)){
                    currentMD = null;
                    currentNote = server.saveNote(currentNote, findByName(currentNote.getCollectionName()).getServerAddress());
                    refresh();
                }
                else{
                    currentMD = findByLocalName(newValue);
                    currentNote = server.saveNote(currentNote, findByName(currentNote.getCollectionName()).getServerAddress());
                    refresh();
                }
            }
        });
    }

    private CollectionMetadata findByLocalName(String name) {
        Optional<CollectionMetadata> res = collectionMD.stream().
                filter(md -> md.getLocalName().equals(name)).
                findFirst();
        return onMetadataNotFound(res);
    }

    private CollectionMetadata onMetadataNotFound(Optional<CollectionMetadata> res) {
        if(res.isEmpty()){
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText("The collection you were working with somehow disappeared from our radars.\n" +
                    "Let's just pretend we know default directory is always right.");
            alert.showAndWait();
            return defaultMD;
        }
        return res.get();
    }

    /**
     * Saves the note to the server every five seconds.
     */
    @Override
    public void onFiveSec() {
        try {
            //currentNote = server.saveNote(currentNote, findByName(currentNote.getCollectionName()).getServerAddress());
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
            for(Note note : availableNotes)
                server.saveNote(note, findByName(currentNote.getCollectionName()).getServerAddress());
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
            availableNotes = availableNotes.stream()
                    .filter(note -> note.getName().contains(s)
                            || note.getContent().contains(s)).toList();
            data = FXCollections.observableList(availableNotes);
            table.setItems(data);
        }
    }

    /**
     * Change the collection of a note
     * @param note The note to change the collection of
     * @param oldCollection The collection to move the note from (rather, its metadata)
     * @param newCollection The collection to add the note to (rather, its metadata)
     */
    public void changeCollectionOfNote(Note note, CollectionMetadata oldCollection, CollectionMetadata newCollection){
//        //Get the old collection of the note
//        Collection oldCollection = note.getCollectionName();
//
//        //Set the new collection of the note
//        note.setCollectionName(newCollection);
//
//        //Remove the note from the old collection's note list
//        List<Note> oldCollectionList = oldCollection.getNotes();
//
//        oldCollectionList.remove(note);
//        oldCollection.setNotes(oldCollectionList);
//
//        //Add the note to the new collection's note list
//        List<Note> newCollectionList = newCollection.getNotes();
//
//        newCollectionList.add(note);
//        newCollection.setNotes(newCollectionList);
        server.changeNoteCollection(note, oldCollection, newCollection);
    }

    public void readCollections(){
        try{
            collectionMD = handler.read();
        } catch (IOException e) {
            System.out.println(e.getMessage());
            System.out.println(e.getStackTrace());
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText("Error encountered while getting your collections.\n" +
                    "We do not know exactly why.");
            alert.showAndWait();
        }
        if(collectionMD.isEmpty()){
            noDefaultCollection();
        }
    }

    public void saveCollections() {
        try{
            System.out.println("tried writing");
            handler.write(collectionMD);
        } catch (IOException e) {
            System.out.println(e.getMessage());
            System.out.println(e.getStackTrace());
        }
    }

}