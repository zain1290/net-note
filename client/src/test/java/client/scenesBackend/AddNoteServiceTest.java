package client.scenesBackend;

import client.scenes.MainCtrlMock;
import client.utils.ServerUtilsMock;
import commons.CollectionReference;
import commons.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AddNoteServiceTest {

    public MainCtrlMock mainCtrl = new MainCtrlMock();
    public ServerUtilsMock server = new ServerUtilsMock();

    CollectionReference col = new CollectionReference("local",
            "http://0.0.0.0",
            "server");

    AddNoteService backend = new AddNoteService(mainCtrl, server);

    @BeforeEach
    void setUp() {
        backend.setCollection(col);
    }

    @Test
    void addNote() {
        backend.addNote("New Note");
        assertEquals(new Note("New Note"), server.noteRepo.getFirst());
    }
}