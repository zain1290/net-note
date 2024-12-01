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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ConnectException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

import commons.Note;
import org.glassfish.jersey.client.ClientConfig;

import commons.Quote;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.GenericType;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.web.client.RestTemplate;

public class ServerUtils {

	private static final String SERVER = "http://localhost:8080/";
	Selector selector = new Selector();

	/**
	 * REFERENCE CODE, FOR REMOVAL
	 * Getting quotes through the native Java means rather than via Jakarta.
	 * @throws IOException exception thrown by Reader in case of an error
	 * @throws URISyntaxException exception thrown when URI is malformed
	 */
	public void getQuotesTheHardWay() throws IOException, URISyntaxException {
		var url = new URI("http://localhost:8080/api/quotes").toURL();
		var is = url.openConnection().getInputStream();
		var br = new BufferedReader(new InputStreamReader(is));
		String line;
		while ((line = br.readLine()) != null) {
			System.out.println(line);
		}
	}

	/**
	 * REFERENCE CODE, FOR REMOVAL
	 * Getting quotes using Jakarta.
	 * @return list of all the quotes.
	 */
	public List<Quote> getQuotes() {
		return ClientBuilder.newClient(new ClientConfig()) //
				.target(SERVER).path("api/quotes") //
				.request(APPLICATION_JSON) //
				.get(new GenericType<>() {});
	}

	/**
	 * REFERENCE CODE, FOR REMOVAL
	 * Creates a request to the server to add a note to the server.
	 * @param quote a quote to add
	 * @return in case of success, returns the added quote.
	 */
	public Quote addQuote(Quote quote) {
		return ClientBuilder.newClient(new ClientConfig()) //
				.target(SERVER).path("api/quotes") //
				.request(APPLICATION_JSON) //
				.post(Entity.entity(quote, APPLICATION_JSON), Quote.class);
	}

	public List<Note> getNotes() {
		return ClientBuilder.newClient(new ClientConfig()) //
				.target(SERVER).path("api/notes") //
				.request(APPLICATION_JSON) //
				.get(new GenericType<>() {});
	}

	/**
	 * Creates a request to the server to add a note to the server.
	 * @param note the specified note
	 * @return in case of success, returns the returned added note.
	 */
	public Note addNote(Note note){
		Note returnNote = ClientBuilder.newClient(new ClientConfig())
				.target(SERVER).path("api/notes")
				.request(APPLICATION_JSON)
				.post(Entity.entity(note, APPLICATION_JSON), Note.class);
		selector.addNote(returnNote);
		return returnNote;
	}

	/**
	 * Creates a request to the server to delete the selected notes, one by one.
	 * Instead of Jakarta, uses Spring client frameworks.
	 */
	public void deleteSelected() {
		List<Note> toDelete = selector.getBatch();
		for(Note note : toDelete){
			RestTemplate restTemplate = new RestTemplate();
			HttpEntity<Note> request = new HttpEntity<>(note);
			restTemplate.exchange("http://localhost:8080/api/notes/delete",
					HttpMethod.DELETE, request, Note.class);
		}
		selector.deleteSelected();

//			ClientBuilder.newClient(new ClientConfig())
//					.target(SERVER).path("api/quotes/delete")
//					.request(APPLICATION_JSON)
//					.delete(Entity.entity(toDelete, APPLICATION_JSON));
	}


	/**
	 * Deletes a {@code Note} that is already in the database with a new version of it.
	 * @param note A {@code Note} that is already in the database.
	 */
	public void deleteNote(Note note) {
		ClientBuilder.newClient(new ClientConfig())
				.target(SERVER).path("api/notes/delete/")
				.request(APPLICATION_JSON)
				.post(Entity.entity(note, APPLICATION_JSON), Note.class);
	}

	/**
	 * Replaces a {@code Note} that is already in the database with a new version of it.
	 * @param note A {@code Note} that is already in the database.
	 * @return the new version of the {@code Note}.
	 */
	public Note saveNote(Note note) {
		Note newNote = ClientBuilder.newClient(new ClientConfig())
				.target(SERVER).path("api/notes/edit/")
				.request(APPLICATION_JSON)
				.post(Entity.entity(note, APPLICATION_JSON), Note.class);
		// selector.replaceNote(note, newNote);
		return newNote;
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