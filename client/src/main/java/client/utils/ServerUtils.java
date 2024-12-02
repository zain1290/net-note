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

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

import java.net.ConnectException;
import java.util.List;

import commons.Note;
import org.glassfish.jersey.client.ClientConfig;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientBuilder;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

public class ServerUtils {

	private static final String SERVER = "http://localhost:8080/";
	Selector selector = new Selector();
	RestClient client = RestClient.create(SERVER);

	/**
	 * Creates a GET request for all the notes on the server.
	 * @return list of notes from the server
	 */
	public List<Note> getNotes() {
		return client.get()
				.uri(SERVER+"api/notes/")
				.accept(MediaType.APPLICATION_JSON)
				.retrieve()
				.onStatus(httpStatusCode -> httpStatusCode.value()==400,
						((request, response) -> {
							throw new ResponseStatusException(HttpStatusCode.valueOf(400),
									"message to be implemented");
						}))
				.body(new ParameterizedTypeReference<>() {});
	}

	/**
	 * Creates a request to the server to add a note to the server.
	 * @param note the specified note
	 * @return in case of success, returns the returned added note.
	 */
	public Note addNote(Note note){
		Note returnNote =client.post()
						.uri(SERVER+"api/notes/")
						.accept(MediaType.APPLICATION_JSON)
						.body(note)
						.retrieve()
						.onStatus(httpStatusCode -> httpStatusCode.value()==400,
								((request, response) -> {
									throw new ResponseStatusException(HttpStatusCode.valueOf(400),
											"message to be implemented");
								}))
						.body(Note.class);

		selector.addNote(returnNote);
		return returnNote;
	}

	/**
	 * Creates a request to the server to delete the selected notes, one by one.
	 */
	public void deleteSelected() {
		List<Note> toDelete = selector.getBatch();
		for(Note note : toDelete)
			deleteNote(note);
		selector.deleteSelected();
	}


	/**
	 * Deletes a {@code Note} that is already in the database with a new version of it.
	 * @param note A {@code Note} that is already in the database.
	 */
	public void deleteNote(Note note) {
		Long id = note.getId();
		ResponseEntity<Void> ignore = client.delete()
				.uri(SERVER+"api/notes/delete/"+id)
				.accept(MediaType.APPLICATION_JSON)
				.retrieve()
				.onStatus(httpStatusCode -> httpStatusCode.value()==400,
						((request, response) -> {
							throw new ResponseStatusException(HttpStatusCode.valueOf(400),
									"message to be implemented");
						}))
				.toBodilessEntity();
	}

	/**
	 * Replaces a {@code Note} that is already in the database with a new version of it.
	 * @param note A {@code Note} that is already in the database.
	 * @return the new version of the {@code Note}.
	 */
	public Note saveNote(Note note) {
		ResponseEntity<Void> ignore = client.put()
				.uri(SERVER+"api/notes/edit/")
				.contentType(MediaType.APPLICATION_JSON)
				.body(note)
				.retrieve()
				.onStatus(httpStatusCode -> httpStatusCode.value()==400,
						((request, response) -> {
							throw new ResponseStatusException(HttpStatusCode.valueOf(400),
									"message to be implemented");
						}))
				.toBodilessEntity();
		// selector.replaceNote(note, newNote);
		return note;
	}

	public boolean isServerAvailable() {
		try {
			ClientBuilder.newClient(new ClientConfig()) //
					.target(SERVER) //
					.request(APPLICATION_JSON) //
					.get();
		} catch (ProcessingException e) {
			if (e.getCause() instanceof ConnectException) {
				return false;
			}
		}
		return true;
	}
}