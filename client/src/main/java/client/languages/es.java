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
                {"MakeDefaultLabel", "Establecer como predeterminada"},
                {"SaveLabel", "Guardar"},
                {"ApplyExitLabel", "Aplicar y salir"},
                {"AllLabel", "Todos"},
                {"NameOfNoteLabel", "Nombre de la nota"},
                {"CancelLabel", "Cancelar"},
                {"OKLabel", "OK"},
                {"AddedFilesLabel", "Archivos añadidos:"},

                // MARKERS
                {"CollectionUnavailableMarker", "Algunas colecciones no están disponibles"},
                {"DeleteNoteMarker", "Nota eliminada"},
                {"AddNoteMarker", "Nota añadida"},
                {"ChangedNoteCollectionMarker", "Colección de notas modificada"},

                // ERRORS
                {"NoCollectionError", "No tienes colecciones.\nSe ha creado una colección predeterminada."},
                {"MetaDataNotFoundError", "La colección con la que estás trabajando ha desaparecido misteriosamente de nuestro radar.\nVeamos si podemos resolver el problema. Tal vez tu colección predeterminada pueda ayudar."},
                {"ReadConfigError", "Se ha producido un error al obtener sus preferencias y configuración.\nNo sabemos exactamente por qué."},
                {"WriteConfigError", "Se ha producido un error al guardar las preferencias y la configuración.\nNo sabemos exactamente por qué."},
                {"DeleteCollectionAlert", "Se eliminará la referencia a la colección.\n¿Deseas continuar?"},
                {"DeleteCollectionError", "\nSin embargo, esta acción se realizará en el lado del cliente."},
                {"SaveCollectionError", "Probablemente la URL sea completamente incorrecta.\nEso es extraño, ya que no lo permitiríamos.\nIntenta con otra URL."},
                {"CloseCollectionsAlert", "Hay colecciones no guardadas.\nSi sales ahora, se perderán los cambios.\n¿Deseas continuar?"},
                {"DeleteNoteConfirmation", "¿Está seguro de eliminar esta nota?"},
                {"400 BAD_REQUEST \"The note has an empty name\"", "Una nota no puede tener un nombre vacío"},
                {"403 FORBIDDEN \"A note with the specified name already exists\"", "Ya existe una nota con este nombre"},
                {"ConnectionError", "El servidor no es accesible en este momento"},
                {"ConnectionErrorShort", "Servidor No Accesible"}

                // END OF MATERIAL TO LOCALIZE
        };
    }
}
