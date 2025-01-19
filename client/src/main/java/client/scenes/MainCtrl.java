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

import client.Config;
import commons.CollectionReference;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Pair;

import java.util.ResourceBundle;

public class MainCtrl {

    public static Stage primaryStage;
    public static Stage secondaryStage;

    public NoteOverviewCtrl overviewCtrl;
    private Scene overview;

    private AddNoteCtrl addCtrl;
    private Scene add;

    public Config config;
    public EditCollectionCtrl editCollectionCtrl;
    public Scene editCollection;

    public ResourceBundle resources;
    public Runnable restart;

    public Rectangle overlay;

    ObservableMap<KeyCombination, Runnable> shortcuts;

    public void initialize(Stage primaryStage, Stage secondaryStage, Pair<NoteOverviewCtrl, Parent> overview,
            Pair<AddNoteCtrl, Parent> add, Pair<EditCollectionCtrl, Parent> editCollection) {
        MainCtrl.primaryStage = primaryStage;
        MainCtrl.primaryStage.setTitle("NetNote");
        MainCtrl.secondaryStage = secondaryStage;
        MainCtrl.secondaryStage.initStyle(StageStyle.UNDECORATED);
        MainCtrl.secondaryStage.initModality(Modality.WINDOW_MODAL);
        MainCtrl.secondaryStage.initOwner(primaryStage);

        this.overviewCtrl = overview.getKey();
        this.overview = new Scene(overview.getValue());
        addStyleSheetOverview();
        overviewCtrl.backend.setup();

        this.addCtrl = add.getKey();
        this.add = new Scene(add.getValue());
        addStyleSheetAdd();

        this.editCollectionCtrl = editCollection.getKey();
        this.editCollection = new Scene(editCollection.getValue());
        addStyleSheetEditCollection();

        setHotkeys();

        // The idea of a pane (changed to Rectangle) overshadowing search is suggested by ChatGPT.
        overlay = new Rectangle();
        overlay.setFill(Color.WHITE);
        overlay.setOpacity(0.3);
        overlay.setVisible(false);
        overlay.setX(0);
        overlay.setY(0);
        this.overviewCtrl.root.getChildren().add(overlay);

        this.overview.widthProperty().addListener((obs, oldVal, newVal) ->  overlay.setWidth(newVal.doubleValue()));
        this.overview.heightProperty().addListener((obs, oldVal, newVal) -> overlay.setHeight(newVal.doubleValue()));

        showOverview();
        primaryStage.show();
    }

    private void setHotkeys(){
        // open language menu (Alt + L)
        KeyCombination langKC = new KeyCodeCombination(KeyCode.L, KeyCombination.ALT_DOWN);
        Runnable langAction = () -> overviewCtrl.backend.openLanguages();
        overview.getAccelerators().put(langKC, langAction);

        // language options select hotkeys (done because navigation with arrows is pain)
        for(int i=49; i<58; i++){
            KeyCombination langOptionKC = new KeyCodeCombination(KeyCode.valueOf("DIGIT" + ((Integer)(i-48))));
            int finalI = i;
            Runnable langOptionAction = () -> overviewCtrl.backend.selectLanguageByKey(finalI -48);
            overview.getAccelerators().put(langOptionKC, langOptionAction);
        }

        // view selection (Alt + V)
        KeyCombination viewKC = new KeyCodeCombination(KeyCode.V, KeyCombination.ALT_DOWN);
        Runnable viewAction = () -> overviewCtrl.backend.openView();
        overview.getAccelerators().put(viewKC, viewAction);

        KeyCombination choiceKC = new KeyCodeCombination(KeyCode.C, KeyCombination.ALT_DOWN);
        Runnable choiceAction = () -> overviewCtrl.backend.openChoice();
        overview.getAccelerators().put(choiceKC, choiceAction);

        // new note (Ctrl + N)
        KeyCombination addNoteKC = new KeyCodeCombination(KeyCode.N, KeyCombination.CONTROL_DOWN);
        Runnable addNoteAction = this::showAdd;
        overview.getAccelerators().put(addNoteKC, addNoteAction);

        // edit collections (Ctrl + E)
        KeyCombination editKC = new KeyCodeCombination(KeyCode.E, KeyCombination.CONTROL_DOWN);
        Runnable editAction = this::showEdit;
        overview.getAccelerators().put(editKC, editAction);

        // open file (Ctrl + O)
        KeyCombination fileKC = new KeyCodeCombination(KeyCode.O, KeyCombination.CONTROL_DOWN);
        Runnable fileAction = () -> overviewCtrl.backend.fileBackend.addFiles();
        overview.getAccelerators().put(fileKC, fileAction);

        // go to search
        KeyCombination searchKC = new KeyCodeCombination(KeyCode.ESCAPE);
        Runnable searchAction = () -> overviewCtrl.backend.enterSearch();
        overview.getAccelerators().put(searchKC, searchAction);

        // delete note (del)
        KeyCombination deleteKC = new KeyCodeCombination(KeyCode.DELETE);
        Runnable deleteAction = () -> overviewCtrl.backend.deleteNoteRoutine();
        overview.getAccelerators().put(deleteKC, deleteAction);

        shortcuts = FXCollections.observableHashMap();
        shortcuts.putAll(overview.getAccelerators());

        // [edit collections] leave
        KeyCombination exitKC = new KeyCodeCombination(KeyCode.ENTER);
        Runnable exitAction = () -> editCollectionCtrl.backend.okRoutine();
        this.editCollection.getAccelerators().put(exitKC, exitAction);
    }

    public void disableShortcuts(){
        overview.getAccelerators().clear();
    }

    public void enableShortcuts(){
        overview.getAccelerators().putAll(shortcuts);
    }

    public void showOverview() {
        overlay.setVisible(false);
        primaryStage.setScene(overview);
        overviewCtrl.backend.noteTableView.requestFocus();
        overviewCtrl.backend.refreshRoutine();
    }

    /**
     * Transfers data from EditCollection to NoteOverview.
     * @param collectionReferences the list of "stable" collections.
     */
    public void editToOverview(ObservableList<CollectionReference> collectionReferences){
        hideEdit();
        overviewCtrl.backend.setCollectionReferences(collectionReferences);
        overviewCtrl.backend.initializeChoiceBoxes();
        overviewCtrl.backend.initializeLanguageChoice();
        overviewCtrl.backend.searchBar.clear();
        overviewCtrl.backend.noteTableView.requestFocus();
        overviewCtrl.backend.refreshRoutine();
        restart.run();
    }

    public void showAdd() {
        overviewCtrl.backend.searchBar.clear();

        overlay.setVisible(true);
        Platform.runLater(() -> {
            secondaryStage.setX((2*primaryStage.getX()+ primaryStage.getWidth()- secondaryStage.getWidth())/2);
            secondaryStage.setY((2*primaryStage.getY()+ primaryStage.getHeight() - secondaryStage.getHeight())/2);
        });
        secondaryStage.setTitle("New Note");
        secondaryStage.setScene(add);
        secondaryStage.setResizable(false);
        secondaryStage.toFront();
        secondaryStage.show();

        addCtrl.backend.name.requestFocus();
        addCtrl.backend.setCollection(overviewCtrl.backend.getAddReference());
        add.setOnKeyPressed(e -> addCtrl.keyPressed(e));
    }

    public void showEdit() {
        overviewCtrl.backend.searchBar.clear();

        overlay.setVisible(true);
        Platform.runLater(() -> {
            secondaryStage.setX((2*primaryStage.getX()+ primaryStage.getWidth()- secondaryStage.getWidth())/2);
            secondaryStage.setY((2*primaryStage.getY()+ primaryStage.getHeight() - secondaryStage.getHeight())/2);
        });
        secondaryStage.setTitle("Edit Collection");
        secondaryStage.setScene(editCollection);
        secondaryStage.setResizable(false);
        secondaryStage.toFront();
        secondaryStage.show();

        editCollectionCtrl.backend.setup();
    }

    public void hideEdit(){
        secondaryStage.hide();
        secondaryStage.close();
        overlay.setVisible(false);
    }

    public void hideAdd(){
        secondaryStage.hide();
        secondaryStage.close();
        overlay.setVisible(false);
        overviewCtrl.refresh();
        showOverview();
    }

    /**
     * Adds the stylesheet to the overview scene.
     */
    private void addStyleSheetOverview() {
        overview.getStylesheets().add("style.css");
    }

    /**
     * Adds the stylesheet to the editCollection scene.
     */
    private void addStyleSheetEditCollection() {
        editCollection.getStylesheets().add("style.css");
    }

    /**
     * Adds the stylesheet to the addNote scene.
     */
    private void addStyleSheetAdd() {
        add.getStylesheets().add("style.css");
    }

}