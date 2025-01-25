package client.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.client.MockRestServiceServer;


class ServerUtilsTest {

    private MockRestServiceServer server;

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