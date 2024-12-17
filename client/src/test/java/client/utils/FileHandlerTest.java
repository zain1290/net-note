package client.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import commons.Collection;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileHandlerTest {

    FileHandler fileHandler;
    ObjectMapper om;

    @BeforeEach
    void setup(){
        om = new ObjectMapper();
        fileHandler = new FileHandler(om);
    }

    @AfterAll
    static void recover() throws IOException {
        ObjectMapper o = new ObjectMapper();
        FileHandler fileHandler = new FileHandler(o);
        List<Collection> collections = List.of(new Collection("kek"), new Collection("cheburek"));
        fileHandler.write(collections);
    }

    @Test
    void testWrite() throws IOException {
        List<Collection> collections = List.of(new Collection("kek"), new Collection("cheburek"));
        fileHandler.write(collections);
        List<Collection> collections1 =  fileHandler.read();
        assertEquals(collections, collections1);

    }

    @Test
    void testWriteNoDir() throws IOException{
        FileUtils.deleteDirectory(FileUtils.getFile("src/main/resources/files"));
        List<Collection> collections = List.of(new Collection("kek"), new Collection("cheburek"));
        fileHandler.write(collections);
        List<Collection> collections1 =  fileHandler.read();
        assertEquals(collections, collections1);
    }

    @Test
    void testReadEmpty() throws IOException {
        FileUtils.deleteDirectory(FileUtils.getFile("src/main/resources/files"));
        assertEquals(List.of(),fileHandler.read());
    }
}