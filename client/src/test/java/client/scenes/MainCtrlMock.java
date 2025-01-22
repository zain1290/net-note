package client.scenes;

import com.google.inject.Inject;
import commons.CollectionReference;
import javafx.collections.ObservableList;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.util.Pair;

import java.util.ArrayList;
import java.util.List;

public class MainCtrlMock extends MainCtrl {

    public List<String> log = new ArrayList<>();

    @Override
    @Inject
    public void initialize(Stage primaryStage, Stage extraStage, Pair<NoteOverviewCtrl, Parent> overview, Pair<AddNoteCtrl, Parent> add, Pair<EditCollectionCtrl, Parent> editCollection) {
        super.initialize(primaryStage, extraStage, overview, add, editCollection);
    }

    @Override
    public void showOverview() {
        log.add("showOverview");
    }

    @Override
    public void editToOverview(ObservableList<CollectionReference> collectionReferences) {
        super.editToOverview(collectionReferences);
    }

    @Override
    public void showAdd() {
        super.showAdd();
    }

    @Override
    public void showEdit() {
        super.showEdit();
    }
}
