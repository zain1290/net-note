package client.utils;

import client.Config;
import com.fasterxml.jackson.databind.ObjectMapper;
import commons.CollectionReference;
import org.junit.jupiter.api.BeforeEach;

import java.io.IOException;
import java.util.List;

class ConfigTest {

    Config config;
    ObjectMapper om;

    static List<CollectionReference> toSave = List.of();

    @BeforeEach
    void setup() throws IOException {
        om = new ObjectMapper();
        config = new Config();
    }

//    @Test
//    void testWrite() throws IOException {
//        List<CollectionReference> collections = List.of(
//                new CollectionReference("kek", "kek", "http://localhost:8080"),
//                new CollectionReference("cheburek", "cheburek", "http://localhost:8080"));
//
//        config.collectionReferences.addAll(collections);
//        ObservableList<CollectionReference> collections1 =  config.read();
//        assertEquals(collections, collections1);
//    }
//
//    @Test
//    void testReadEmpty() throws IOException {
//        FileUtils.deleteDirectory(FileUtils.getFile("src/main/resources/files"));
//        assertEquals(List.of(), config.read());
//    }
//
//    @Test
//    void testWriteNoDir() throws IOException{
//        FileUtils.deleteDirectory(FileUtils.getFile("src/main/resources/files"));
//        List<CollectionReference> collections = List.of(
//                new CollectionReference("kek", "kek", "http://localhost:8080"),
//                new CollectionReference("cheburek", "cheburek", "http://localhost:8080"));
//        config.write(collections);
//        ObservableList<CollectionReference> collections1 =  config.read();
//        assertEquals(collections, collections1);
//    }


}