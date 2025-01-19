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
import javafx.collections.ObservableList;
import javafx.scene.Parent;
import javafx.scene.Scene;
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

    public void initialize(Stage primaryStage, Stage secondaryStage, Pair<NoteOverviewCtrl, Parent> overview,
            Pair<AddNoteCtrl, Parent> add, Pair<EditCollectionCtrl, Parent> editCollection) {
        MainCtrl.primaryStage = primaryStage;
        MainCtrl.secondaryStage = secondaryStage;
        secondaryStage.initStyle(StageStyle.UNDECORATED);
        secondaryStage.initModality(Modality.WINDOW_MODAL);
        secondaryStage.initOwner(primaryStage);

        this.overviewCtrl = overview.getKey();
        this.overview = new Scene(overview.getValue());
        addStyleSheetOverview();
        overviewCtrl.backend.setup();

        this.addCtrl = add.getKey();
        this.add = new Scene(add.getValue());

        this.editCollectionCtrl = editCollection.getKey();
        this.editCollection = new Scene(editCollection.getValue());
        addStyleSheetEditCollection();

        // The idea of a pane (changed to Rectangle) overshadowing search is suggested by ChatGPT.
        overlay = new Rectangle();
        overlay.setFill(Color.BLACK);
        overlay.setOpacity(0.8);
        overlay.setVisible(false);
        overlay.setX(0);
        overlay.setY(0);
        this.overviewCtrl.root.getChildren().add(overlay);

        this.overview.widthProperty().addListener((obs, oldVal, newVal) ->  overlay.setWidth(newVal.doubleValue()));
        this.overview.heightProperty().addListener((obs, oldVal, newVal) -> overlay.setHeight(newVal.doubleValue()));

        showOverview();
        primaryStage.show();
    }

    public void showOverview() {
        overlay.setVisible(false);
        primaryStage.setScene(overview);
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
        overviewCtrl.backend.refreshRoutine();
        restart.run();
    }

    public void showAdd() {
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

        addCtrl.backend.setCollection(overviewCtrl.backend.getAddReference());
        add.setOnKeyPressed(e -> addCtrl.keyPressed(e));
    }

    public void showEdit() {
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

}