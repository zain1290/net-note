package client;

import com.fasterxml.jackson.databind.ObjectMapper;
import commons.CollectionReference;
import javafx.scene.control.Alert;
import javafx.stage.Modality;
import org.springframework.context.annotation.Configuration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class Config {
    public String language = "en";
    public List<CollectionReference> collectionReferences = new ArrayList<>();

    public Config(){}

    public void fetchConfig() {
        ObjectMapper objectMapper = new ObjectMapper();
        File configFile = new File("src/main/resources/files/config.json");

        try {
            if(configFile.createNewFile()){
                //File didn't exist yet, is now made
                objectMapper.writeValue(configFile, this);
            }
            else{
                //File already existed
                var config = objectMapper.readValue(configFile, Config.class);
                language = config.language;
                collectionReferences = config.collectionReferences;
            }
        } catch (IOException e) {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText("Could not create a config file.\nYour preferences will be lost when exiting the program.");
            alert.showAndWait();
        }
    }

    public void dumpConfig() {
        ObjectMapper objectMapper = new ObjectMapper();
        File configFile = new File("src/main/resources/files/config.json");

        try {
            objectMapper.writeValue(configFile, this);
        } catch (IOException e) {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText("Could not create a config file.\nYour preferences will be lost when exiting the program.");
            alert.showAndWait();
        }
    }
}
