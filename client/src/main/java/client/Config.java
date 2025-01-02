package client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import commons.CollectionMetadata;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.apache.commons.io.FileUtils;
import org.springframework.context.annotation.Configuration;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Configuration
public class Config {

    ObjectMapper om;

    @Inject
    public Config(ObjectMapper om){
        this.om = om;
    }

    public Config(){
        this.om = new ObjectMapper();
    }


    public void write(List<CollectionMetadata> metadata) throws IOException {
        File file = FileUtils.getFile("src/main/resources/files/saved_collections.json");
        if(!FileUtils.directoryContains(FileUtils.current(), file))
            FileUtils.forceMkdir(new File("src/main/resources/files"));
        FileUtils.touch(file);
        String json = om.writeValueAsString(metadata);
        FileUtils.writeStringToFile(file, json, "UTF-16");
    }

    public ObservableList<CollectionMetadata> read() throws IOException {
        List<CollectionMetadata> metadata = List.of();
        File file = FileUtils.getFile("src/main/resources/files/saved_collections.json");
        if(!FileUtils.directoryContains(FileUtils.current(), file))
            return FXCollections.observableArrayList();
        String json = FileUtils.readFileToString(
                file, "UTF-16");
        metadata = om.readValue(json, new TypeReference<List<CollectionMetadata>>() {});
        return FXCollections.observableArrayList(metadata);
    }

}
