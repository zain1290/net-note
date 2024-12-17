package client.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import commons.Collection;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

public class FileHandler {

    ObjectMapper om;

    FileHandler(ObjectMapper om){
        om = new ObjectMapper();
    }

    public void write(List<Collection> collections) throws IOException {
        if(!FileUtils.directoryContains(new File("/resources/"), new File("files")))
            FileUtils.forceMkdir(new File("/resources/files"));
        FileUtils.touch(new File("resources/files/saved_collections.json"));
        String json = om.writeValueAsString(collections);
        System.out.println(json);
        FileUtils.writeStringToFile(new File("resources/files/saved_collections.json"),
                json, "UTF-16");
    }

    public List<Collection> read() throws IOException {
        List<Collection> collections = List.of();
        if(!FileUtils.directoryContains(new File("/resources/"), new File("files"))
        || !FileUtils.directoryContains(new File("/resources/files/"),
                new File("saved_collections.json")))
            return collections;
        String json = FileUtils.readFileToString(
                new File ("/resources/files/saved_collections.json"), "UTF-16");
        collections = om.readValue(json, new TypeReference<List<Collection>>() {});
        return collections;
    }

}
