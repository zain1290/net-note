package client.scenesBackend;

import client.Config;
import client.scenes.MainCtrlMock;
import client.utils.ServerUtilsMock;
import commons.CollectionReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class EditCollectionServiceTest {

    public EditCollectionService sut;

    public MainCtrlMock mainCtrl = new MainCtrlMock();
    public ServerUtilsMock server = new ServerUtilsMock();

    CollectionReference cr1 = new CollectionReference("l1","s1","n1");
    CollectionReference cr2 = new CollectionReference("l2", "s2", "n2");

    ArrayList<CollectionReference> l = new ArrayList<>();

    @BeforeEach
    void setUp() {
        l.add(cr1);
        l.add(cr2);
        mainCtrl.config = new Config();
        mainCtrl.config.collectionReferences = l;
        sut = new EditCollectionService(mainCtrl, server);
        sut.setCurrentIndex(0);
        sut.setCurrentCollectionReference(cr1);
    }

    @Test
    void saveCollection() {
        sut.saveCollection("l3", "s3", "n3");
        assertEquals(server.colRepo.getFirst(), new CollectionReference("l3", "s3",
                "n3"));
    }

    @Test
    void deleteCollection() {
        sut.saveCollection("l3", "s3", "n3");
        sut.deleteCollection();
        assertEquals(1, mainCtrl.config.collectionReferences.size());
    }
}