package client.utils;

import client.Config;
import com.fasterxml.jackson.databind.ObjectMapper;
import commons.Collection;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConfigTest {

    Config config;
    ObjectMapper om;

    @BeforeEach
    void setup(){
        om = new ObjectMapper();
        config = new Config(om);
    }

    @AfterAll
    static void recover() throws IOException {
        ObjectMapper o = new ObjectMapper();
        Config config = new Config(o);
        List<Collection> collections = List.of(new Collection("kek"), new Collection("cheburek"));
        config.write(collections);
    }

    @Test
    void testWrite() throws IOException {
        List<Collection> collections = List.of(new Collection("kek"), new Collection("cheburek"));
        config.write(collections);
        List<Collection> collections1 =  config.read();
        assertEquals(collections, collections1);

    }

    @Test
    void testWriteNoDir() throws IOException{
        FileUtils.deleteDirectory(FileUtils.getFile("src/main/resources/files"));
        List<Collection> collections = List.of(new Collection("kek"), new Collection("cheburek"));
        config.write(collections);
        List<Collection> collections1 =  config.read();
        assertEquals(collections, collections1);
    }

    @Test
    void testReadEmpty() throws IOException {
        FileUtils.deleteDirectory(FileUtils.getFile("src/main/resources/files"));
        assertEquals(List.of(), config.read());
    }
}