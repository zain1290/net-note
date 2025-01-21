package client.scenesBackend;

import client.scenes.MainCtrl;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.CollectionReference;
import commons.Note;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.stage.Modality;
import org.springframework.web.server.ResponseStatusException;

public class AddNoteBackend {

    private final ServerUtils server;
    private final MainCtrl mainCtrl;

    private CollectionReference collectionReferenceForAdd;

    public TextField name;

    @Inject
    public AddNoteBackend(MainCtrl mainCtrl, ServerUtils server){
        this.mainCtrl = mainCtrl;
        this.server = server;
    }

    public void setCollection(CollectionReference collection){
        this.collectionReferenceForAdd = collection;
    }

    public void addNote(String title){
        server.addNote(new Note(title), collectionReferenceForAdd);
    }

    // UI LOGIC

    public void cancelRoutine() {
        clearFields();
        mainCtrl.hideAdd(1);
    }

    private void clearFields() {
        name.clear();
    }

    public void okRoutine() {
        try {
            addNote(name.getText());
        } catch (ResponseStatusException e) {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(e.getReason());
            alert.showAndWait();
            return;
        } catch (Exception e) {
            if(mainCtrl.overviewCtrl.backend.connectionError(e, "")){
                clearFields();
                mainCtrl.hideAdd(0);
            }

        }

        clearFields();
        mainCtrl.hideAdd(0);
    }

    public void keyPressedRoutine(KeyEvent e) {
        switch (e.getCode()) {
            case ENTER:
                okRoutine();
                break;
            case ESCAPE:
                cancelRoutine();
                break;
            default:
                break;
        }
    }
}
