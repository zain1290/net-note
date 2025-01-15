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

import commons.CollectionMetadata;
import javafx.collections.ObservableList;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;

import java.util.ResourceBundle;

public class MainCtrl {

    public static Stage primaryStage;

    public NoteOverviewCtrl overviewCtrl;
    private Scene overview;

    private AddNoteCtrl addCtrl;
    private Scene add;

    EditCollectionCtrl editCollectionCtrl;
    private Scene editCollection;

    public ResourceBundle resources;
    public Runnable restart;

    public void initialize(Stage primaryStage, Pair<NoteOverviewCtrl, Parent> overview,
            Pair<AddNoteCtrl, Parent> add, Pair<EditCollectionCtrl, Parent> editCollection) {
        MainCtrl.primaryStage = primaryStage;
        this.overviewCtrl = overview.getKey();
        this.overview = new Scene(overview.getValue());
        addStyleSheetOverview();
        writeCollectionsOnClose();
        overviewCtrl.backend.setup();

        this.addCtrl = add.getKey();
        this.add = new Scene(add.getValue());

        this.editCollectionCtrl = editCollection.getKey();
        this.editCollection = new Scene(editCollection.getValue());
        addStyleSheetEditCollection();

        showOverview();
        primaryStage.show();
    }

    public void showOverview() {
        primaryStage.setTitle("NetNote");
        primaryStage.setScene(overview);
        primaryStage.setResizable(true);
        overviewCtrl.backend.setup();
        overviewCtrl.backend.refreshRoutine();
    }

    /**
     * Transfers data from EditCollection to NoteOverview.
     * @param collectionMD the list of "stable" collections.
     */
    public void editToOverview(ObservableList<CollectionMetadata> collectionMD){
        primaryStage.setTitle("NetNote");
        primaryStage.setScene(overview);
        primaryStage.setResizable(true);
        overviewCtrl.backend.setCollectionMD(collectionMD);
        overviewCtrl.backend.initializeChoiceBoxes();
        overviewCtrl.backend.refreshRoutine();

    }

    public void showAdd() {
        primaryStage.setTitle("New Note");
        primaryStage.setScene(add);
        primaryStage.setResizable(false);
        addCtrl.backend.setCollection(overviewCtrl.backend.getAddMD());
        add.setOnKeyPressed(e -> addCtrl.keyPressed(e));
    }

    public void showEdit() {
        primaryStage.setTitle("Edit Collection");
        primaryStage.setScene(editCollection);
        primaryStage.setResizable(false);
        editCollectionCtrl.initializeCollections(overviewCtrl.backend.getCollectionMD());
    }

    /**
     * Writes the collections to the server when the application is closed.
     */
    private void writeCollectionsOnClose() {
        primaryStage.setOnCloseRequest(_ -> this.overviewCtrl.backend.writeCollectionsRoutine());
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

}