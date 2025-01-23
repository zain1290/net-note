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

import client.scenesBackend.NoteOverviewBackend;
import com.google.inject.Inject;
import commons.Note;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import javafx.scene.web.WebView;

import java.net.URL;
import java.util.ResourceBundle;

public class NoteOverviewCtrl implements Initializable {

    public final NoteOverviewBackend backend;

    @FXML
    public AnchorPane root;
    @FXML
    private WebView noteMarkdown;
    @FXML
    private TextArea noteContent;
    @FXML
    private TextField noteName;
    @FXML
    private TableView<Note> noteTable;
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
    @FXML
    private Text titleError;
    @FXML
    private Button saveButton;
    @FXML
    private Button refreshButton;
    @FXML
    private Button deleteButton;
    @FXML
    private Button addNoteButton;
    @FXML
    private Button addFileButton;
    @FXML
    private Label marker;

    @FXML
    private HBox file1Box;
    @FXML
    private HBox file2Box;
    @FXML
    private TextField file1;
    @FXML
    private TextField file2;

    @Inject
    public NoteOverviewCtrl(NoteOverviewBackend backend){this.backend = backend;}

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        backend.root = root;
        backend.noteMarkdown = noteMarkdown;
        backend.noteContent = noteContent;
        backend.noteName = noteName;
        backend.noteTableView = noteTable;
        backend.nameCol = nameCol;
        backend.searchBar = searchBar;
        backend.collectionChoice = collectionChoice;
        backend.languageChoice = languageChoice;
        backend.collectionViewEdit = collectionViewEdit;
        backend.titleError = titleError;
        backend.file1 = file1;
        backend.file2 = file2;
        backend.file1Box = file1Box;
        backend.file2Box = file2Box;
        backend.saveButton = saveButton;
        backend.refreshButton = refreshButton;
        backend.deleteButton = deleteButton;
        backend.addNoteButton = addNoteButton;
        backend.addFileButton = addFileButton;
        backend.marker = marker;

    }

    public void addNote(){backend.addNoteRoutine();}

    public void deleteNote(){backend.deleteNoteRoutine();}

    public void refresh(){backend.refreshRoutine();}

    public void saveNote(){backend.saveNoteRoutine();}

    public void addFiles(){backend.addFilesRoutine();}

    public void download(){backend.downloadRoutine();}

    public void editFile1(){
        backend.editFile1Routine();
    }

    public void editFile2(){
        backend.editFile2Routine();
    }

    public void deleteFile1(){
        backend.deleteFile1Routine();
    }

    public void deleteFile2(){
        backend.deleteFile2Routine();
    }

}