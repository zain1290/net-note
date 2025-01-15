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

import client.scenesBackend.NoteBackend;
import client.subject.FiveSecSubject;
import com.google.inject.Inject;
import commons.Note;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.web.WebView;

import java.net.URL;
import java.util.ResourceBundle;

public class NoteOverviewCtrl implements Initializable {

    private final MainCtrl mainCtrl;
    public final FiveSecSubject scheduler;
    public final NoteBackend backend;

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
    public ChoiceBox<String> languageChoice;
    @FXML
    private ChoiceBox<String> collectionViewEdit;



    @Inject
    public NoteOverviewCtrl(MainCtrl mainCtrl, FiveSecSubject scheduler,
                            NoteBackend backend) {
        this.mainCtrl = mainCtrl;
        this.scheduler = scheduler;
        this.backend = backend;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        backend.noteMarkdown = noteMarkdown;
        backend.noteContent = noteContent;
        backend.noteName = noteName;
        backend.table = table;
        backend.nameCol = nameCol;
        backend.searchBar = searchBar;
        backend.collectionChoice = collectionChoice;
        backend.languageChoice = languageChoice;
        backend.collectionViewEdit = collectionViewEdit;
    }

    public void addNote() {
        mainCtrl.showAdd();
    }

    public void deleteNote() { backend.deleteNoteRoutine(); }

    public void refresh() { backend.refreshRoutine(); }

    public void saveNote(){ backend.saveNoteRoutine(); }

    public void addFiles(){ backend.addFilesRoutine(); }

}