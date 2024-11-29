
package client.scenes;

import client.utils.NoteServerUtils;
import com.google.inject.Inject;
import commons.Note;
import jakarta.ws.rs.WebApplicationException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.stage.Modality;

@SuppressWarnings("unused")
public class AddNoteCtrl {

    private final NoteServerUtils server;
    private final MainCtrl mainCtrl;

    @FXML
    private TextField noteName;

    @Inject
    public AddNoteCtrl(NoteServerUtils server, MainCtrl mainCtrl) {
        this.mainCtrl = mainCtrl;
        this.server = server;

    }

    public void cancel() {
        clearFields();
        mainCtrl.showOverview();
    }

    public void ok() {
        try {
            server.addNote(getNote());
        } catch (WebApplicationException e) {

            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
            return;
        }

        clearFields();
        mainCtrl.showOverview();
    }

    private Note getNote() {
        var n = noteName.getText();
        return new Note(n, "");
    }

    private void clearFields() {
        noteName.clear();
    }

    public void keyPressed(KeyEvent e) {
        switch (e.getCode()) {
            case ENTER:
                ok();
                break;
            case ESCAPE:
                cancel();
                break;
            default:
                break;
        }
    }
}
