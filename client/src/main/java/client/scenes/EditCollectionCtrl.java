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

    @FXML
    private Button makeDefaultButton;
    @FXML
    private Button saveButton;
    @FXML
    private Button exitButton;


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

    /**
     * Refreshes the view!
     */
    public void refresh() {
        backend.refresh();

        titleC.setText("");
        serverC.setText("");
        collectionC.setText("");
        statusC.setText("");

        table.getSelectionModel().clearSelection();
        table.getItems().clear();
        table.setItems(backend.getAllCollections());
        table.refresh();

        table.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if(newValue!=null){
                backend.setCurrentIndex(backend.existsByLocalName(newValue.getLocalName()));
                backend.setCurrentCollectionMD(newValue);
                titleC.setText(newValue.getLocalName());
                serverC.setText(newValue.getServerAddress());
                collectionC.setText(newValue.getServerName());
            }
        });

        titleC.textProperty().addListener(((observableValue, oldValue, newValue) -> {
            String localTitle = titleC.getText();
            statusC.setText(backend.collectionStatusHandler(localTitle, serverC.getText(), collectionC.getText()));
            enablingButtons(localTitle, serverC.getText(), collectionC.getText());
        }));
        serverC.textProperty().addListener(((observableValue, oldValue, newValue) -> {
            String localTitle = titleC.getText();
            statusC.setText(backend.collectionStatusHandler(localTitle, newValue, collectionC.getText()));
            enablingButtons(localTitle, newValue, collectionC.getText());
        }));
        collectionC.textProperty().addListener(((observableValue, oldValue, newValue) -> {
            String localTitle = titleC.getText();
            statusC.setText(backend.collectionStatusHandler(localTitle, serverC.getText(), newValue));
            enablingButtons(localTitle, serverC.getText(), newValue);
        }));


    }

    /**
     * Decides whether the buttons should be unlocked or not.
     * @param localTitle local title of the current collection
     * @param host host address of the current collection
     * @param serverName server name of the current collection
     */
    private void enablingButtons(String localTitle, String host, String serverName) {
        makeDefaultButton.setDisable(!backend.enableMKDF(localTitle, host, serverName));
        saveButton.setDisable(!backend.enableSave(localTitle, host, serverName));
        exitButton.setDisable(!backend.enableExit(localTitle, host, serverName));
    }

    public void addCollection() {
        backend.addCollection();
        refresh();
    }

    /**
     * Actions on clicking "Delete" button.
     */
    public void deleteCollection() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "The reference to the collection will be deleted.\n" +
                        "Do you wish to proceed?");
        alert.showAndWait();
        if(alert.getResult().equals(ButtonType.OK)){
            try{
                backend.deleteCollection();
            }
            catch (Exception e){
                var alert2 = new Alert(Alert.AlertType.ERROR);
                alert2.initModality(Modality.APPLICATION_MODAL);
                alert2.setContentText(e.getMessage()+"\nHowever, this action will be completed at the client side.");
                alert2.showAndWait();
            }
            refresh();
        }
    }

    /**
     * Actions on pressing the "Make Default" button.
     */
    public void makeDefault(){
        backend.makeDefault();
        refresh();
    }

    /**
     * Actions on pressing the "Save" button.
     */
    public void save(){
        try{
            backend.saveCollection(titleC.getText(), serverC.getText(), collectionC.getText());
            refresh();
        }
        catch (ResponseStatusException e) {
            if(e.getStatusCode().value()!=403){
                var alert = new Alert(Alert.AlertType.ERROR);
                alert.initModality(Modality.APPLICATION_MODAL);
                alert.setContentText(e.getReason());
                alert.showAndWait();
            }
            else{
                try{
                    backend.includeCollection(titleC.getText(), serverC.getText(), collectionC.getText());
                    refresh();
                }
                catch (ResponseStatusException ex){
                    var alert = new Alert(Alert.AlertType.ERROR);
                    alert.initModality(Modality.APPLICATION_MODAL);
                    alert.setContentText(ex.getReason());
                    alert.showAndWait();
                }
            }

        }
        catch (IllegalArgumentException e){
            var alert2 = new Alert(Alert.AlertType.ERROR);
            alert2.initModality(Modality.APPLICATION_MODAL);
            alert2.setContentText("Most likely, the URL is very wrong.\nThat's strange, because we wouldn't" +
                    "let you.\nTry a different URL.");
            alert2.showAndWait();
        }

    }

    /**
     * Actions on clicking "Apply & Exit".
     */
    public void ok(){
        if(backend.warningExit()==0){
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                    "There are unsaved collections.\nExiting now means discarding changes.\n" +
                            "Do you wish to proceed?");
            alert.showAndWait();
            if(alert.getResult()==ButtonType.OK)
                mainCtrl.editToOverview(backend.getCollections());
        }
        else
            mainCtrl.editToOverview(backend.getCollections());
    }
}
