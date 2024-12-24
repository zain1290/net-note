package client.scenes;

import client.scenesBackend.EditCollectionBackend;
import com.google.inject.Inject;
import commons.CollectionMetadata;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Modality;
import org.springframework.web.server.ResponseStatusException;

import java.net.URL;
import java.util.ResourceBundle;

public class EditCollectionCtrl implements Initializable {
    private final MainCtrl mainCtrl;
    private final EditCollectionBackend backend;

    @FXML
    private TableView<CollectionMetadata> table;
    @FXML
    private TextField titleC;
    @FXML
    private TextField serverC;
    @FXML
    private TextField collectionC;
    @FXML
    private Label statusC;
    @FXML
    private TableColumn<CollectionMetadata, String> nameCol;


    @Inject
    public EditCollectionCtrl(MainCtrl mainCtrl, EditCollectionBackend backend) {
        this.mainCtrl = mainCtrl;
        this.backend = backend;

    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        nameCol.setCellValueFactory(n -> new SimpleStringProperty(n.getValue().getLocalName()));
    }

    public void initializeCollections(ObservableList<CollectionMetadata> collectionMD){
        backend.setCollections(collectionMD);
        refresh();
    }

    public void refresh() {

        serverC.textProperty().addListener(((observableValue, oldValue, newValue) -> {
            String url = newValue + collectionC.getText();
            statusC.setText(backend.collectionStatusHandler(url));
        }));
        collectionC.textProperty().addListener(((observableValue, oldValue, newValue) -> {
            String url = serverC.getText() + newValue;
            backend.collectionStatusHandler(url);
        }));

        table.setItems(backend.getCollections());
        table.refresh();
    }

    public void addCollection() {
        //needs to be implemented
    }

    public void deleteCollection() {
        // to be implemented
    }

    public void save(){
        try{
            // to be implemented
            mainCtrl.showOverview();
        }
        catch (ResponseStatusException e) {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(e.getReason());
            alert.showAndWait();
        }
    }

}
