package client.languages;

import java.util.ListResourceBundle;

public class fr extends ListResourceBundle {
    protected Object[][] getContents() {
        return new Object[][] {
                // LOCALIZE THE SECOND STRING OF EACH ARRAY (e.g., "OK")
                {"Flag", "\uD83C\uDDEB\uD83C\uDDF7"}, // France 🇫🇷

                {"NotesLabel", "Notes"},
                {"CollectionsLabel", "Collections"},
                {"DefaultCollectionLabel", "Collection par défaut"},
                {"EditCollectionsLabel", "Modifier les collections"},
                {"TitleLabel", "Titre"},
                {"ServerLabel", "Serveur"},
                {"CollectionLabel", "Collection"},
                {"MakeDefaultLabel", "Définir par défaut"},
                {"SaveLabel", "Enregistrer"},
                {"ApplyExitLabel", "Enregistrer et quitter"},
                {"AllLabel", "Tous"},
                {"NameOfNoteLabel", "Nom de la note"},
                {"CancelLabel", "Annuler"},
                {"OKLabel", "OK"},
                {"AddedFilesLabel", "Fichiers ajoutés:"},

                // MARKERS
                {"CollectionUnavailableMarker", "Certaines collections ne sont pas disponibles"},
                {"DeleteNoteMarker", "Note supprimée"},
                {"AddNoteMarker", "Note ajoutée"},
                {"ChangedNoteCollectionMarker", "Modification de la collection de la note"},

                // ERRORS
                {"NoCollectionError", "Vous n'avez aucune collection.\nUne collection par défaut a été créée."},
                {"MetaDataNotFoundError", "La collection avec laquelle vous travaillez a mystérieusement disparu de notre radar.\nVoyons si nous pouvons résoudre le problème. Peut-être que votre collection par défaut pourra aider."},
                {"ReadConfigError", "Erreur rencontrée lors de l'obtention de vos préférences et de votre configuration.\nNous ne savons pas exactement pourquoi."},
                {"WriteConfigError", "Erreur rencontrée lors de l'enregistrement des préférences et de la configuration.\nNous ne savons pas exactement pourquoi."},
                {"DeleteCollectionAlert", "La référence à la collection sera supprimée.\nVoulez-vous continuer ?"},
                {"DeleteCollectionError", "\nCependant, cette action sera effectuée côté client."},
                {"SaveCollectionError", "L'URL est probablement complètement incorrecte.\nC'est étrange, car nous ne permettrions pas cela.\nEssayez une autre URL."},
                {"CloseCollectionsAlert", "Il y a des collections non sauvegardées.\nSi vous quittez maintenant, les modifications seront perdues.\nVoulez-vous continuer ?"},
                {"DeleteNoteConfirmation", "Êtes-vous sûr de vouloir supprimer cette note?"},
                {"400 BAD_REQUEST \"The note has an empty name\"", "Une note ne peut pas avoir un nom vide"},
                {"403 FORBIDDEN \"A note with the specified name already exists\"", "Une note portant ce nom existe déjà"},
                {"ConnectionError", "Le serveur n'est pas joignable pour le moment"},
                {"ConnectionErrorShort", "Le serveur n'est pas joignable"}

                // END OF MATERIAL TO LOCALIZE
        };
    }
}
