package client.utils;

import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.util.List;

public class FileSelector {

    /**
     * Select Files from FileChooser (File Explorer)
     * @param stage stage
     * @return list of files
     */
    public static List<File> selectFiles(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Files");
        fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("All Files", "*.*"),
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.gif")
        );
        return fileChooser.showOpenMultipleDialog(stage);
    }
}
