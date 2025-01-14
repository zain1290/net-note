package client.languages;

import java.util.ListResourceBundle;

public class es extends ListResourceBundle {
    protected Object[][] getContents() {
        return new Object[][] {
                // LOCALIZE THE SECOND STRING OF EACH ARRAY (e.g., "OK")
                {"Flag", "\uD83C\uDDEA\uD83C\uDDF8"}, // Spain 🇪🇸

                {"NotesLabel", "Notas"},
                {"CollectionsLabel", "Colecciones"},
                {"DefaultCollectionLabel", "Colección predeterminada"},
                {"EditCollectionsLabel", "Editar colecciones"},
                {"TitleLabel", "Título"},
                {"ServerLabel", "Servidor"},
                {"CollectionLabel", "Colección"},
                {"MakeDefaultLabel", "Establecer como predeterminado"},
                {"SaveLabel", "Guardar"},
                {"ApplyExitLabel", "Guardar y salir"},
                {"AllLabel", "Todos"},
                {"NameOfNoteLabel", "Nombre de la nota"},
                {"CancelLabel", "Cancelar"},
                {"OKLabel", "OK"},
                {"AddedFilesLabel", "Archivos añadidos:"},

                // ERRORS
                {"NoCollectionError", "No tienes colecciones.\nSe ha creado una colección predeterminada."},
                {"MetaDataNotFoundError", "La colección con la que estás trabajando ha desaparecido misteriosamente de nuestro radar.\nVeamos si podemos resolver el problema. Tal vez tu colección predeterminada pueda ayudar."},
                {"ReadCollectionError", "Se produjo un error al recuperar tus colecciones.\nNo sabemos exactamente por qué."},
                {"WriteCollectionError", "Se produjo un error al guardar tus colecciones.\nNo sabemos exactamente por qué."},
                {"DeleteCollectionAlert", "Se eliminará la referencia a la colección.\n¿Deseas continuar?"},
                {"DeleteCollectionError", "\nSin embargo, esta acción se realizará en el lado del cliente."},
                {"SaveCollectionError", "Probablemente la URL sea completamente incorrecta.\nEso es extraño, ya que no lo permitiríamos.\nIntenta con otra URL."},
                {"CloseCollectionsAlert", "Hay colecciones no guardadas.\nSi sales ahora, se perderán los cambios.\n¿Deseas continuar?"}

                // END OF MATERIAL TO LOCALIZE
        };
    }
}
