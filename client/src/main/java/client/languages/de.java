package client.languages;

import java.util.ListResourceBundle;

public class de extends ListResourceBundle {
    protected Object[][] getContents() {
        return new Object[][] {
                // LOCALIZE THE SECOND STRING OF EACH ARRAY (e.g., "OK")
                {"Flag", "\uD83C\uDDE9\uD83C\uDDEA"},

                {"NotesLabel", "Notizen"},
                {"CollectionsLabel", "Kollektionen"},
                {"DefaultCollectionLabel", "Standardkollektion"},
                {"EditCollectionsLabel", "Kollektionen bearbeiten"},
                {"TitleLabel", "Titel"},
                {"ServerLabel", "Server"},
                {"CollectionLabel", "Kollektion"},
                {"MakeDefaultLabel", "Standard machen"},
                {"SaveLabel", "Speichern"},
                {"ApplyExitLabel", "Speichern & Schließen"},
                {"AllLabel", "Alle"},
                {"NameOfNoteLabel", "Name der Notiz"},
                {"CancelLabel", "Stornieren"},
                {"OKLabel", "OK"},
                {"AddedFilesLabel", "Hinzugefügte Dateien:"},

                // MARKERS
                {"CollectionUnavailableMarker", "Einige Sammlungen nicht verfügbar"},
                {"DeleteNoteMarker", "Gelöschte Notiz"},
                {"AddNoteMarker", "Hinzugefügt Notiz"},
                {"ChangedNoteCollectionMarker", "Geänderte Sammlung der Notiz"},

                //ERRORS
                {"NoCollectionError", "Sie haben keine Kollektionen.\nEs wurde eine Standardkollektion erstellt."},
                {"MetaDataNotFoundError", "Die Kollektion, mit der Sie arbeiten, ist auf mysteriöse Weise von unserem Radar verschwunden.\nMal sehen, ob wir das Problem lösen können. Vielleicht kann Ihre Standardkollektion helfen"},
                {"ReadConfigError", "Beim Abrufen Ihrer Konfiguration ist ein Fehler aufgetreten.\nWir wissen nicht genau, warum."},
                {"WriteConfigError", "Beim Speichern Ihrer Konfiguration ist ein Fehler aufgetreten.\nWir wissen nicht genau, warum."},
                {"DeleteCollectionAlert", "Der Verweis auf die Kollektion wird entfernt.\nMöchten Sie fortfahren?"},
                {"DeleteCollectionError", "\nDiese Aktion wird jedoch auf der Client-Seite durchgeführt."},
                {"SaveCollectionError", "Wahrscheinlich ist die URL völlig falsch.\nDas ist seltsam, denn das würden wir nicht zulassen.\nVersuchen Sie eine andere URL."},
                {"CloseCollectionsAlert", "Es gibt ungesicherte Kollektionen.\nWenn Sie jetzt beenden, werden die Änderungen gelöscht.\nMöchten Sie fortfahren?"},
                {"DeleteNoteConfirmation", "Sind Sie sicher, dass Sie diese Notiz löschen wollen?"},
                {"400 BAD_REQUEST \"The note has an empty name\"", "Eine Notiz kann keinen leeren Namen haben"},
                {"403 FORBIDDEN \"A note with the specified name already exists\"", "Eine Notiz mit diesem Namen besteht bereits"},
                {"ConnectionError", "Der Server ist zur Zeit nicht erreichbar."},
                {"ConnectionErrorShort", "Server Nicht Erreichbar"}

                // END OF MATERIAL TO LOCALIZE
        };
    }
}