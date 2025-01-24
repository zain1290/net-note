package client.utils;

import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.util.List;
import javafx.stage.DirectoryChooser;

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

    /**
     * Select a directory from DirectoryChooser (File Explorer)
     * @param stage stage
     * @return selected directory
     */
    public static File selectDirectory(Stage stage) {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Select Directory");
        directoryChooser.setInitialDirectory(new File(System.getProperty("user.home")));
        return directoryChooser.showDialog(stage);
    }
}
