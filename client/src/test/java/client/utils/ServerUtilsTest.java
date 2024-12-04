package client.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.client.AutoConfigureMockRestServiceServer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.client.MockRestServiceServer;

@SpringBootTest(classes = ServerUtils.class)
@AutoConfigureMockRestServiceServer
class ServerUtilsTest {

    @Autowired
    private MockRestServiceServer server;

    @Autowired
    private ServerUtils client;

    private ObjectMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ObjectMapper();
    }

    @Test
    void getNotes() {

    }

    @Test
    void addNote() {
    }
}