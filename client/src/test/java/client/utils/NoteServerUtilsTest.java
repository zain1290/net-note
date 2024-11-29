/*
 * Copyright 2021 Delft University of Technology
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package client.utils;

import commons.Note;
import jakarta.ws.rs.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;

import static org.junit.jupiter.api.Assertions.*;

public class NoteServerUtilsTest {

    private NoteServerUtils nsu;

    @BeforeEach
    public void setup() {
        nsu = new NoteServerUtils();
    }

    @Test
    public void serverAvailabilityTest() {
        assertTrue(nsu.isServerAvailable());
    }

    @Test
    public void noNotesTest() {
        assertTrue(nsu.getNotes().isEmpty());
    }

    @Test
    public void getNotesHardWayTest() throws IOException, URISyntaxException {
        nsu.getNotesTheHardWay();
        assertTrue(true);
    }


    @Test
    public void AddNotesTest() {
        Note n = new Note("Note1", " ");
        try {
            nsu.addNote(n);
        } catch (BadRequestException e) {
            System.out.println("Error: " + e.getMessage());
        }
        assertFalse(nsu.getNotes().isEmpty());
    }
}