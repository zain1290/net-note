package client.scenes;

import client.scenesBackend.EditCollectionBackend;
import com.google.inject.Inject;
import commons.CollectionReference;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.ResourceBundle;

public class EditCollectionCtrl implements Initializable {

    final EditCollectionBackend backend;

    @FXML
    private TableView<CollectionReference> collectionTable;
    @FXML
    private TextField titleC;
    @FXML
    private TextField serverC;
    @FXML
    private TextField collectionC;
    @FXML
    private Label statusC;
    @FXML
    private TableColumn<CollectionReference, String> nameCol;
    @FXML
    private Button deleteButton;
    @FXML
    private Button addButton;
    @FXML
    private Button makeDefaultButton;
    @FXML
    private Button saveButton;
    @FXML
    private Button exitButton;

    @Inject
    public EditCollectionCtrl(EditCollectionBackend backend){this.backend = backend;}

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        backend.collectionTable = collectionTable;
        backend.titleC = titleC;
        backend.serverC = serverC;
        backend.collectionC = collectionC;
        backend.statusC = statusC;
        backend.nameCol = nameCol;
        backend.makeDefaultButton = makeDefaultButton;
        backend.saveButton = saveButton;
        backend.exitButton = exitButton;
        backend.addButton = addButton;
        backend.deleteButton = deleteButton;
    }

    public void addCollection(){backend.addCollectionRoutine();}

    public void deleteCollection(){backend.deleteCollectionRoutine();}

    public void makeDefault(){backend.makeDefaultRoutine();}

    public void save(){backend.saveRoutine();}

    public void ok(){backend.okRoutine();}
}
