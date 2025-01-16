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

                // ERRORS
                {"NoCollectionError", "Vous n'avez aucune collection.\nUne collection par défaut a été créée."},
                {"MetaDataNotFoundError", "La collection avec laquelle vous travaillez a mystérieusement disparu de notre radar.\nVoyons si nous pouvons résoudre le problème. Peut-être que votre collection par défaut pourra aider."},
                {"ReadCollectionError", "Une erreur s'est produite lors de la récupération de vos collections.\nNous ne savons pas exactement pourquoi."},
                {"WriteCollectionError", "Une erreur s'est produite lors de l'enregistrement de vos collections.\nNous ne savons pas exactement pourquoi."},
                {"DeleteCollectionAlert", "La référence à la collection sera supprimée.\nVoulez-vous continuer ?"},
                {"DeleteCollectionError", "\nCependant, cette action sera effectuée côté client."},
                {"SaveCollectionError", "L'URL est probablement complètement incorrecte.\nC'est étrange, car nous ne permettrions pas cela.\nEssayez une autre URL."},
                {"CloseCollectionsAlert", "Il y a des collections non sauvegardées.\nSi vous quittez maintenant, les modifications seront perdues.\nVoulez-vous continuer ?"}

                // END OF MATERIAL TO LOCALIZE
        };
    }
}
