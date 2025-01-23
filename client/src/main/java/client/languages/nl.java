package client.languages;

import java.util.ListResourceBundle;

public class nl extends ListResourceBundle {
    protected Object[][] getContents() {
        return new Object[][] {
                // LOCALIZE THE SECOND STRING OF EACH ARRAY (e.g., "OK")
                {"Flag", "\uD83C\uDDF3\uD83C\uDDF1"},

                {"NotesLabel", "Notities"},
                {"CollectionsLabel", "Collecties"},
                {"DefaultCollectionLabel", "Standaard Collectie"},
                {"EditCollectionsLabel", "Bewerk Collecties"},
                {"TitleLabel", "Titel"},
                {"ServerLabel", "Server"},
                {"CollectionLabel", "Collectie"},
                {"MakeDefaultLabel", "Maak standaard"},
                {"SaveLabel", "Opslaan"},
                {"ApplyExitLabel", "Opslaan & Sluiten"},
                {"AllLabel", "Alle"},
                {"NameOfNoteLabel", "Naam van Notitie"},
                {"CancelLabel", "Annuleer"},
                {"OKLabel", "OK"},
                {"AddedFilesLabel", "Toegevoegde bestanden:"},

                // MARKERS
                {"CollectionUnavailableMarker", "Sommige Collecties Niet Beschikbaar"},
                {"DeleteNoteMarker", "Notitie Verwijderd"},
                {"AddNoteMarker", "Notitie Toegevoegd"},
                {"ChangedNoteCollectionMarker", "Collectie van Notitie Gewijzigd"},

                //ERRORS & ALERTS
                {"NoCollectionError", "U heeft geen collecties.\nEen standaard collectie is gecreëerd"},
                {"MetaDataNotFoundError", "De collectie waarmee u werkt is mmysterieus verdwenen van onze radar.\nLaten we kijken of we dit op kunnen lossen. Misschien kan uw standaard collectie helpen..."},
                {"ReadConfigError", "Fout opgetreden bij het ophalen van uw voorkeuren en configuratie.\nWe weten niet precies waarom."},
                {"WriteConfigError", "Fout opgetreden bij het opslaan van uw voorkeuren en configuratie.\nWe weten niet precies waarom."},
                {"DeleteCollectionAlert", "De verwijzing naar de collectie zal worden verwijderd.\nWilt u doorgaan?"},
                {"DeleteCollectionError", "\nDeze actie zal echter worden voltooid aan de clientzijde."},
                {"SaveCollectionError", "Waarschijnlijk is de URL erg fout.\nDat is vreemd, want dat zouden we niet toestaan.\nProbeer een andere URL."},
                {"CloseCollectionsAlert", "Er zijn niet-opgeslagen verzamelingen.\nNu afsluiten betekent dat de wijzigingen worden verwijderd.\nWilt u doorgaan?"},
                {"DeleteNoteConfirmation", "Weet je zeker dat je deze notitie wilt verwijderen?"},
                {"400 BAD_REQUEST \"The note has an empty name\"", "Een notitie kan geen lege naam hebben"},
                {"403 FORBIDDEN \"A note with the specified name already exists\"", "Een notitie met deze naam bestaat al"},
                {"ConnectionError", "De server is momenteel niet bereikbaar."},
                {"ConnectionErrorShort", "Server Niet Bereikbaar"}
                
                // END OF MATERIAL TO LOCALIZE
        };
    }
}