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

    CollectionReference cr1 = new CollectionReference("Untitled Collection-1",
            "http://server/",
            "n1");
    CollectionReference cr2 = new CollectionReference("l2",
            "http://serber/",
            "n2");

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
        assertTrue(mainCtrl.config.collectionReferences.contains(new CollectionReference("l3",
                "s3",
                "n3")));
    }

    @Test
    void deleteCollection() {
        sut.saveCollection("l3", "s3", "n3");
        sut.deleteCollection();
        assertEquals(1, mainCtrl.config.collectionReferences.size());
    }

    @Test
    void existsByLocalName() {
        sut.saveCollection("l3", "s3", "n3");
        assertTrue(sut.existsByLocalName("l3") >= 0);
        assertEquals(-1, sut.existsByLocalName("l3", 0));
    }

    @Test
    void existsByURL() {
        sut.saveCollection("l3", "s3", "n3");
        assertTrue(sut.existsByURL("s3", "n3", 1) >= 0);
        assertFalse(sut.existsByURL("s3", "n3", 0) >= 0);
    }

    @Test
    void includeCollection() {
        sut.includeCollection("l3", "s3", "n3");
        assertTrue(mainCtrl.config.collectionReferences.contains(new CollectionReference("l3",
                "s3",
                "n3")));
    }

    @Test
    void enableSave() {
        sut.setCurrentIndex(-1);
        assertFalse(sut.enableSave("l3", "s3", "n3"));
        sut.setCurrentIndex(0);
        assertFalse(sut.enableSave("", "", "n3"));
        assertFalse(sut.enableSave("l3", "s3", "n3"));
        assertTrue(sut.enableSave("l1", "http://server/", "n1"));
    }

    @Test
    void tryAddingUntilSuccess() {
        sut.tryAddingUntilSuccess();
        assertTrue(sut.getUnsavedCollectionReferences()
                .contains(new CollectionReference("Untitled Collection-2", "", "")));
    }

    @Test
    void collectionStatusHandler() {
        assertEquals("", sut.
                collectionStatusHandler("Untitled Collection-1","http://server/","n1"));
        assertEquals("Illegal address", sut
                .collectionStatusHandler("asdad","http://server/",""));
        assertEquals("Illegal address", sut.
                collectionStatusHandler("Untitled Collection-1","htp://server/","n1"));
        assertEquals("Collection with this local title already exists", sut.
                collectionStatusHandler("l2","http://server/","n2"));
        assertEquals("", sut.
                collectionStatusHandler("Untitle","http://server/","n1"));
        assertEquals("You have a collection pointing at the same URL", sut.
                collectionStatusHandler("waaa","http://serber/","n2"));
        assertEquals("Server name \"default\" is reserved", sut.
                collectionStatusHandler("deft","http://server/","default"));

        sut.setCurrentIndex(-1);
        assertEquals("No collection is selected", sut.
                collectionStatusHandler("", "", ""));

    }

}