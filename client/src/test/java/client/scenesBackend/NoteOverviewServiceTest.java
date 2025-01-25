package client.scenesBackend;

import client.scenes.MainCtrlMock;
import client.utils.ServerUtilsMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NoteOverviewServiceTest {

    public NoteOverviewService sut;

    public MainCtrlMock mainCtrl = new MainCtrlMock();
    public ServerUtilsMock server = new ServerUtilsMock();

    @BeforeEach
    void setUp() {
        sut = new NoteOverviewService(mainCtrl, server);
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