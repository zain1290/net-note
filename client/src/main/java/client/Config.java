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

        if(configFile.exists()){
            Config config;
            try {
                config = objectMapper.readValue(configFile, Config.class);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            language = config.language;
            collectionReferences = config.collectionReferences;
        }
    }

    public void dumpConfig() {
        ObjectMapper objectMapper = new ObjectMapper();
        File configFile = new File("src/main/resources/files/config.json");

        try {
            configFile.createNewFile();
            objectMapper.writeValue(configFile, this);
        } catch (IOException e) {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText("Could not create a config file.\nYour preferences will be lost when exiting the program.");
            alert.showAndWait();
        }
    }
}
