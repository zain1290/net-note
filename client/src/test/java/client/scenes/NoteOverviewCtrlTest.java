package client.scenes;

import commons.Note;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NoteOverviewCtrlTest {
    @Test
    public void parseStringWithNoModifiers() {
        String noModifier = "text";
        assertEquals("<p>text</p>\n",
                NoteOverviewCtrl.parseString(noModifier));
    }

    @Test
    public void parseStringWithBoldText() {
        String boldText = "**bold**";
        assertEquals("<p><strong>bold</strong></p>\n",
                NoteOverviewCtrl.parseString(boldText));
    }

    @Test
    public void parseStringWithItalicText() {
        String italicText = "*italic*";
        assertEquals("<p><em>italic</em></p>\n",
                NoteOverviewCtrl.parseString(italicText));
    }

    @Test
    public void parseStringWithEmptyString() {
        String emptyString = "";
        assertEquals("", NoteOverviewCtrl.parseString(emptyString));
    }

    @Test
    public void parseStringWithNull() {
        String nullString = null;
        assertThrows(NullPointerException.class,
                () -> NoteOverviewCtrl.parseString(nullString));
    }

    @Test
    void parseStringWithItalicAndBoldText() {
        String italicAndBoldText = "***italic and bold***";
        assertEquals("<p><em><strong>italic and bold</strong></em></p>\n",
                NoteOverviewCtrl.parseString(italicAndBoldText));
    }
}