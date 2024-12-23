package client.utils;

import client.Config;
import com.fasterxml.jackson.databind.ObjectMapper;
import commons.CollectionMetadata;
import javafx.collections.ObservableList;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConfigTest {

    Config config;
    ObjectMapper om;

    static List<CollectionMetadata> toSave = List.of();

    @BeforeEach
    void setup() throws IOException {
        om = new ObjectMapper();
        config = new Config(om);
        if(toSave.isEmpty())
            toSave = config.read();
    }

    @AfterEach
    void teardown() throws IOException {
        om = new ObjectMapper();
        config = new Config(om);
        config.write(toSave);
    }


    @Test
    void testWrite() throws IOException {
        List<CollectionMetadata> collections = List.of(
                new CollectionMetadata("kek", "kek", "http://localhost:8080"),
                new CollectionMetadata("cheburek", "cheburek", "http://localhost:8080"));
        config.write(collections);
        ObservableList<CollectionMetadata> collections1 =  config.read();
        assertEquals(collections, collections1);
    }

    @Test
    void testReadEmpty() throws IOException {
        FileUtils.deleteDirectory(FileUtils.getFile("src/main/resources/files"));
        assertEquals(List.of(), config.read());
    }

    @Test
    void testWriteNoDir() throws IOException{
        FileUtils.deleteDirectory(FileUtils.getFile("src/main/resources/files"));
        List<CollectionMetadata> collections = List.of(
                new CollectionMetadata("kek", "kek", "http://localhost:8080"),
                new CollectionMetadata("cheburek", "cheburek", "http://localhost:8080"));
        config.write(collections);
        ObservableList<CollectionMetadata> collections1 =  config.read();
        assertEquals(collections, collections1);
    }


}