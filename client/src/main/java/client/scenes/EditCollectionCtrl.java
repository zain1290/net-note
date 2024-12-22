package client.scenes;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.CollectionMetadata;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Modality;
import org.springframework.web.server.ResponseStatusException;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class EditCollectionCtrl implements Initializable {

    private final ServerUtils server;
    private final MainCtrl mainCtrl;

    private List<CollectionMetadata> localNoteCollections = new ArrayList<>();
    private CollectionMetadata currentCollectionMD;

    private ObservableList<CollectionMetadata> data;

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
    public EditCollectionCtrl(ServerUtils server, MainCtrl mainCtrl) {
        this.mainCtrl = mainCtrl;
        this.server = server;

    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        nameCol.setCellValueFactory(n -> new SimpleStringProperty(n.getValue().getLocalName()));
    }

    public void initializeCollections(ObservableList<CollectionMetadata> collectionMD){
        System.out.println(mainCtrl.overviewCtrl.collectionMD);
        data = FXCollections.observableArrayList();
        data.setAll(mainCtrl.overviewCtrl.collectionMD);
        table.setItems(data);
    }


    public void addCollection() {
        //needs to be implemented
    }

    public void deleteCollection() {
        server.deleteCollection(currentCollectionMD);
    }

    public void refresh() {

    }

    public void save(){
        try{
            for(CollectionMetadata md : localNoteCollections)
                server.addCollection(md);
            mainCtrl.showOverview();
        }
        catch (ResponseStatusException e) {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(e.getReason());
            alert.showAndWait();
            return;
        }
    }

}
