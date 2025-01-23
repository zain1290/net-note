package client.languages;

import java.util.ListResourceBundle;

public class en extends ListResourceBundle {
    protected Object[][] getContents() {
        return new Object[][] {
                // LOCALIZE THE SECOND STRING OF EACH ARRAY (e.g., "OK")
                {"Flag", "\uD83C\uDDFA\uD83C\uDDF8"},

                {"NotesLabel", "Notes"},
                {"CollectionsLabel", "Collections"},
                {"DefaultCollectionLabel", "Default Collection"},
                {"EditCollectionsLabel", "Edit Collections"},
                {"TitleLabel", "Title"},
                {"ServerLabel", "Server"},
                {"CollectionLabel", "Collection"},
                {"MakeDefaultLabel", "Make Default"},
                {"SaveLabel", "Save"},
                {"ApplyExitLabel", "Apply & Exit"},
                {"AllLabel", "All"},
                {"NameOfNoteLabel", "Name of Note"},
                {"CancelLabel", "Cancel"},
                {"OKLabel", "OK"},
                {"AddedFilesLabel", "Added files:"},

                // MARKERS
                {"CollectionUnavailableMarker", "Some Collections Not Available"},
                {"DeleteNoteMarker", "Deleted Note"},
                {"AddNoteMarker", "Added Note"},
                {"ChangedNoteCollectionMarker", "Changed Collection of Note"},

                //ERRORS & ALERTS
                {"NoCollectionError", "You have no collections.\nA default collection is created"},
                {"MetaDataNotFoundError", "The collection you were working with somehow disappeared from our radars.\nLet's see if we can fix it. Maybe your default collection can help..."},
                {"ReadConfigError", "Error encountered while getting your preferences and configuration.\nWe do not know exactly why."},
                {"WriteConfigError", "Error encountered while saving your preferences and configuration.\nWe do not know exactly why."},
                {"DeleteCollectionAlert", "The reference to the collection will be deleted.\nDo you wish to proceed?"},
                {"DeleteCollectionError", "\nHowever, this action will be completed at the client side."},
                {"SaveCollectionError", "Most likely, the URL is very wrong.\nThat's strange, because we wouldn't let you.\nTry a different URL."},
                {"CloseCollectionsAlert", "There are unsaved collections.\nExiting now means discarding changes.\nDo you wish to proceed?"},
                {"DeleteNoteConfirmation", "Are you sure to delete this note?"},
                {"400 BAD_REQUEST \"The note has an empty name\"", "A note cannot have an empty name"},
                {"403 FORBIDDEN \"A note with the specified name already exists\"", "A note with this name already exists"},
                {"ConnectionError", "The server is not reachable right now."},
                {"ConnectionErrorShort", "Server Not Reachable"}

                // END OF MATERIAL TO LOCALIZE
        };
    }
}
