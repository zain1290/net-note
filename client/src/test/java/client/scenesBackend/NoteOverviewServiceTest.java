package client.scenesBackend;

import client.Config;
import client.scenes.MainCtrlMock;
import client.utils.ServerUtilsMock;
import commons.CollectionReference;
import commons.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class NoteOverviewServiceTest {

    public NoteOverviewService sut;

    public MainCtrlMock mainCtrl = new MainCtrlMock();
    public ServerUtilsMock server = new ServerUtilsMock();

    public Note n1 = new Note("n1", "c1");
    public Note n2 = new Note("n2", "c2");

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
        n1.setHost("http://serber/");
        n1.setCollectionName("n2");
        sut = new NoteOverviewService(mainCtrl, server);
        sut.setCurrentNote(n1);
        sut.setCurrentCollectionReference(null);
    }

    @Test
    void checkFileMarkdown() {
        assertEquals("abc ![image](http://serber/api/files/get/0/image) cba",
                sut.checkFileMarkDown("abc ![image](image) cba"));
    }

    @Test
    void selectLanguage() {
        sut.selectLanguage("en");
        assertEquals("en", mainCtrl.config.language);
    }

    @Test
    public void parseStringWithNoModifiers() {
        String noModifier = "text";
        var backend = new NoteOverviewService(null, null);
        assertEquals("<p>text</p>\n",
                backend.parseString(noModifier));
    }

    @Test
    public void parseStringWithBoldText() {
        String boldText = "**bold**";
        var backend = new NoteOverviewService(null, null);
        assertEquals("<p><strong>bold</strong></p>\n",
                backend.parseString(boldText));
    }

    @Test
    public void parseStringWithItalicText() {
        String italicText = "*italic*";
        var backend = new NoteOverviewService(null, null);
        assertEquals("<p><em>italic</em></p>\n",
                backend.parseString(italicText));
    }

    @Test
    public void parseStringWithEmptyString() {
        String emptyString = "";
        var backend = new NoteOverviewService(null, null);
        assertEquals("", backend.parseString(emptyString));
    }

    @Test
    public void parseStringWithNull() {
        String nullString = null;
        var backend = new NoteOverviewService(null, null);
        assertThrows(NullPointerException.class,
                () -> backend.parseString(nullString));
    }

    @Test
    void parseStringWithItalicAndBoldText() {
        String italicAndBoldText = "***italic and bold***";
        var backend = new NoteOverviewService(null, null);
        assertEquals("<p><em><strong>italic and bold</strong></em></p>\n",
                backend.parseString(italicAndBoldText));
    }
}