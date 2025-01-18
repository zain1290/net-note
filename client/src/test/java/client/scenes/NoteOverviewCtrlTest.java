package client.scenes;

import client.scenesBackend.NoteOverviewBackend;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NoteOverviewCtrlTest {
    @Test
    public void parseStringWithNoModifiers() {
        String noModifier = "text";
        var backend = new NoteOverviewBackend(null, null, null);
        assertEquals("<p>text</p>\n",
                backend.parseString(noModifier));
    }

    @Test
    public void parseStringWithBoldText() {
        String boldText = "**bold**";
        var backend = new NoteOverviewBackend(null, null, null);
        assertEquals("<p><strong>bold</strong></p>\n",
                backend.parseString(boldText));
    }

    @Test
    public void parseStringWithItalicText() {
        String italicText = "*italic*";
        var backend = new NoteOverviewBackend(null, null, null);
        assertEquals("<p><em>italic</em></p>\n",
                backend.parseString(italicText));
    }

    @Test
    public void parseStringWithEmptyString() {
        String emptyString = "";
        var backend = new NoteOverviewBackend(null, null, null);
        assertEquals("", backend.parseString(emptyString));
    }

    @Test
    public void parseStringWithNull() {
        String nullString = null;
        var backend = new NoteOverviewBackend(null, null, null);
        assertThrows(NullPointerException.class,
                () -> backend.parseString(nullString));
    }

    @Test
    void parseStringWithItalicAndBoldText() {
        String italicAndBoldText = "***italic and bold***";
        var backend = new NoteOverviewBackend(null, null, null);
        assertEquals("<p><em><strong>italic and bold</strong></em></p>\n",
                backend.parseString(italicAndBoldText));
    }
}