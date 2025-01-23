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

import com.google.inject.Inject;
import commons.CollectionReference;
import commons.FileEntity;
import commons.Note;
import javafx.util.Pair;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.io.File;
import java.io.FileOutputStream;
import java.net.ConnectException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ServerUtils {

    RestClient client;

    @Inject
    StatusHandler statusHandler = new StatusHandler();

    @Inject
    public ServerUtils() {
        client = RestClient.create();
    }

    /**
     * Creates a GET request for all the notes in a specific collection.
     *
     * @param collectionReference metadata of the specified collection.
     * @return list of notes from the server
     */
    public List<Note> getNotesCollection(CollectionReference collectionReference) {
        String server = collectionReference.getServerAddress();
        String name = collectionReference.getServerName();
        try {
            return client.get()
                    .uri(server + "api/notes/getc/" + name)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .onStatus(statusHandler.isBad(),
                            statusHandler.invalidNoteName())
                    .onStatus(statusHandler.isNotFound(),
                            statusHandler.noteNotFound())
                    .onStatus(statusHandler.violatesConstraints(),
                            statusHandler.unknownServerProblem())
                    .body(new ParameterizedTypeReference<>() {
                    });
        } catch(Exception e){}
        return List.of();
    }

    /**
     * Creates a request to the server to add a note to the specified collection.
     *
     * @param note                the specified note
     * @param collectionReference metadata of the specified collection
     * @return in case of success, returns the returned added note.
     */
    public Note addNote(Note note, CollectionReference collectionReference) {
        String server = collectionReference.getServerAddress();
        String name = collectionReference.getServerName();
        note.setCollectionName(name);
        note.setHost(server);
        try {
            return client.post()
                    .uri(server + "api/notes/collection/" + name)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(note)
                    .retrieve()
                    .onStatus(statusHandler.isBad(),
                            statusHandler.invalidNoteName())
                    .onStatus(statusHandler.isNotFound(),
                            statusHandler.noteNotFound())
                    .onStatus(statusHandler.violatesConstraints(),
                            statusHandler.sameNoteName())
                    .body(Note.class);
        } catch(Exception e){
            if (! (e instanceof ResponseStatusException))
                throw statusHandler.failedConnectionException();
            throw e;
        }
    }

    /**
     * Deletes a {@code Note} that is already in the database with a new version of it.
     *
     * @param note   A {@code Note} that is already in the database.
     * @param server Address of the server
     */
    public void deleteNote(Note note, String server) {
        long id = note.getId();
        try {
            ResponseEntity<Void> ignore = client.delete()
                    .uri(server + "api/notes/delete/" + id)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .onStatus(statusHandler.isBad(),
                            statusHandler.invalidNoteName())
                    .onStatus(statusHandler.isNotFound(),
                            statusHandler.noteNotFound())
                    .onStatus(statusHandler.violatesConstraints(),
                            statusHandler.unknownServerProblem())
                    .toBodilessEntity();
        } catch(Exception e){
            if (! (e instanceof ResponseStatusException))
                throw statusHandler.failedConnectionException();
        }

    }

    /**
     * Replaces a {@code Note} that is already in the database with a new version of it.
     *
     * @param note   A {@code Note} that is already in the database.
     * @param server Address of the server
     * @return the new version of the {@code Note}.
     */
    public Note saveNote(Note note, String server) {
        try {
            return client.put()
                    .uri(server + "api/notes/edit/")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(note)
                    .retrieve()
                    .onStatus(statusHandler.isBad(),
                            statusHandler.invalidNoteName())
                    .onStatus(statusHandler.isNotFound(),
                            statusHandler.noteNotFound())
                    .onStatus(statusHandler.violatesConstraints(),
                            statusHandler.sameNoteName())
                    .body(new ParameterizedTypeReference<>() {
                    });
        }  catch(Exception e){
            if (! (e instanceof ResponseStatusException))
                throw statusHandler.failedConnectionException();
            throw new RuntimeException(e.getMessage());
        }
    }

    /**
     * Changes the collection of note from an old collection to a new collection.
     * If something goes wrong, the operation is reversed.
     *
     * @param note          a note to be transferred.
     * @param oldCollection metadata of the old collection
     * @param newCollection metadata of the new collection
     * @return the note (the collection attribute might have changed)
     */
    public Pair<Note, Integer> changeNoteCollection(Note note, CollectionReference oldCollection, CollectionReference newCollection) {
        String oldServer = oldCollection.getServerAddress();
        String newServer = newCollection.getServerAddress();
        Note finalNote = note;
        try {
            deleteNote(note, oldServer);
            finalNote = addNote(note, newCollection);
        } catch (Exception e) {
            if (! (e instanceof ResponseStatusException)){
                throw statusHandler.failedConnectionException();
            }
            try {
                finalNote = addNote(note, oldCollection);
            } catch (Exception _) {
            }
            try {
                deleteNote(note, newServer);
            } catch (Exception _) {
            }
            return new Pair<>(finalNote, 403);
        }
        return new Pair<>(finalNote, 200);
    }

    /**
     * Tests server availability.
     *
     * @param server server to test the availability of.
     * @return true if available, false if otherwise
     */
    public boolean isServerAvailable(String server) {
        try {
            client.get()
                    .uri(server + "api/notes/")
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .onStatus(statusHandler.noConnection(),
                            statusHandler.failedConnection())
                    .body(new ParameterizedTypeReference<>(){});
        } catch (Exception e) {
            if(! (e instanceof ResponseStatusException))
                return false;
        }
        return true;
    }


    /**
     * Creates a GET request for all the notes of all the available collections on the server.
     *
     * @param collectionReferenceList List of all collections (its metadata) that user has access to.
     * @return list of collections from the server
     */
    public List<Note> getAllNotes(List<CollectionReference> collectionReferenceList) {
        ArrayList<Note> notes = new ArrayList<>();
        for (CollectionReference reference : collectionReferenceList) {
            String server = reference.getServerAddress();
            String name = reference.getServerName();
            List<Note> temp;
            try {
                temp = List.of(Objects.requireNonNull(client.get()
                        .uri(server + "api/notes/getc/" + name)
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .onStatus(statusHandler.isBad(),
                                statusHandler.invalidCollectionName())
                        .onStatus(statusHandler.isNotFound(),
                                statusHandler.collectionNotFound())
                        .onStatus(statusHandler.violatesConstraints(),
                                statusHandler.unknownServerProblem())
                        .body(new ParameterizedTypeReference<>() {
                        })));
                notes.addAll(temp);
            }
            catch(Exception e){}
        }
        return notes;
    }

    /**
     * Creates a request to the server to add a collection to the server.
     *
     * @param collectionReference the specified collection
     */
    public void addCollection(CollectionReference collectionReference) {
        try {
            String server = collectionReference.getServerAddress();
            client.post()
                    .uri(server + "api/collections/save_new/" + collectionReference.getServerName())
                    .accept(MediaType.APPLICATION_JSON)
                    .body(collectionReference.getServerName())
                    .retrieve()
                    .onStatus(statusHandler.isBad(),
                            statusHandler.invalidCollectionName())
                    .onStatus(statusHandler.isNotFound(),
                            statusHandler.collectionNotFound())
                    .onStatus(statusHandler.violatesConstraints(),
                            statusHandler.sameCollectionName())
                    .body(String.class);
        }
        catch(Exception e){
            if (! (e instanceof ResponseStatusException))
                throw statusHandler.failedConnectionException();
        }
    }

    /**
     * UNUSED, FOR REMOVAL (we never really delete collections)
     * Deletes a collection that is already in the database with a new version of it.
     *
     * @param collectionReference Metadata of a collection that is already in the database.
     */
    public void deleteCollection(CollectionReference collectionReference) {
        try {
            String server = collectionReference.getServerAddress();
            String name = collectionReference.getServerName();
            ResponseEntity<Void> ignore = client.delete()
                    .uri(server + "api/collections/delete/" + name)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .onStatus(statusHandler.isBad(),
                            statusHandler.invalidNoteName())
                    .onStatus(statusHandler.isNotFound(),
                            statusHandler.collectionNotFound())
                    .onStatus(statusHandler.violatesConstraints(),
                            statusHandler.sameCollectionName())
                    .toBodilessEntity();
        }
        catch(Exception e){
            if (! (e instanceof ResponseStatusException))
                throw statusHandler.failedConnectionException();
        }
    }

    /**
     * Checks if a collection already exists
     *
     * @param collectionReference metadata of the collection
     * @return true if exists, false otherwise
     */
    public boolean checkCollection(CollectionReference collectionReference) {
        try {
            String server = collectionReference.getServerAddress();
            String name = collectionReference.getServerName();
            return client.get()
                    .uri(server + "api/collections/exists/" + name)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .onStatus(statusHandler.isBad(),
                            statusHandler.invalidNoteName())
                    .onStatus(statusHandler.isNotFound(),
                            statusHandler.collectionNotFound())
                    .onStatus(statusHandler.violatesConstraints(),
                            statusHandler.unknownServerProblem())
                    .body(Boolean.class);
        }
        catch(Exception e){
            if (! (e instanceof ResponseStatusException))
                throw statusHandler.failedConnectionException();
        }
        return false;
    }

	/**
	 * UNUSED, FOR REMOVAL (collection's path should not change, and it has no other parameters)
	 * Replaces a {@code Collection} that is already in the database with a new version of it.
	 * @param collectionReference Metadata of the collection to be edited.
	 * @param notes Notes to be edited in the collection.
	 */
	public void editCollection(CollectionReference collectionReference, List<Note> notes) {
		try{
			String server = collectionReference.getServerAddress();
			String name = collectionReference.getServerName();
			ResponseEntity<Void> ignore = client.put()
					.uri(server+"api/collections/edit/"+name)
					.contentType(MediaType.APPLICATION_JSON)
					.body(notes)
					.retrieve()
					.onStatus(statusHandler.isBad(),
							statusHandler.invalidNoteName())
					.onStatus(statusHandler.isNotFound(),
							statusHandler.collectionNotFound())
					.onStatus(statusHandler.violatesConstraints(),
							statusHandler.sameCollectionName())
					.toBodilessEntity();
		}
		catch (ProcessingException e) {
			if (e.getCause() instanceof ConnectException)
				throw statusHandler.failedConnectionException();
		}
	}


	// EMBEDDED FILES

	/**
	 * Upload a file to the server
	 * @param file file to upload
	 * @param noteId noteId to associate the file with
	 * @param server server address
	 */
	public void uploadFile(File file, String noteId, String server) {
		try {
			RestTemplate restTemplate = new RestTemplate();
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.MULTIPART_FORM_DATA);

			MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
			body.add("file", new FileSystemResource(file));
			body.add("noteId", noteId);

			HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
			ResponseEntity<FileEntity> response = restTemplate.postForEntity(server + "api/files/upload", requestEntity, FileEntity.class);

			if (response.getStatusCode() == HttpStatus.OK) {
				System.out.println("File uploaded successfully: " + response.getBody());
			} else {
				System.out.println("Error uploading file: " + response.getStatusCode());
			}
		} catch (Exception e) {
			System.err.println("Error uploading file: " + e.getMessage());
		}
	}

	/**
	 * Deletes all files associated with a note
	 * @param path path to the local files to delete
	 * @param noteId noteId to delete files for
	 * @param server server address
	 */
	public void deleteFilesByNoteId(String path, String noteId, String server) {
		try {
			RestTemplate restTemplate = new RestTemplate();
			ResponseEntity<String> response = restTemplate.exchange(
					server + "api/files/deleteByNoteId/" + noteId,
					HttpMethod.DELETE,
					null,
					String.class
			);

			if (response.getStatusCode() == HttpStatus.OK) {
				System.out.println("Files deleted successfully: " + response.getBody());
				for(File file : new File(path + File.separator + noteId).listFiles()){
					if(file.delete()){
						System.out.println("File deleted from local storage: " + file.getAbsolutePath());
					} else {
						System.out.println("Error deleting file from local storage: " + file.getAbsolutePath());
					}
				}
			} else {
				System.out.println("Error deleting files: " + response.getStatusCode());
			}
		} catch (Exception e) {
			System.err.println("Error deleting files: " + e.getMessage());
		}
	}

	/**
	 * Update the noteId of all files associated with a note
	 * @param path path to the files
	 * @param oldNoteId noteId to update
	 * @param newNoteId new noteId
	 * @param server server address
	 */
	public void updateFilesNoteId(String path, String oldNoteId, String newNoteId, String server) {
		try {
			RestTemplate restTemplate = new RestTemplate();
			ResponseEntity<String> response = restTemplate.exchange(
					server + "api/files/editNoteId/" + oldNoteId + "?newNoteId=" + newNoteId,
					HttpMethod.POST,
					null,
					String.class
			);

			if (response.getStatusCode() == HttpStatus.OK) {
				System.out.println("Files updated successfully: " + response.getBody());
				File oldDir = new File(path + File.separator + oldNoteId);
				File newDir = new File(path + File.separator + newNoteId);
				if (oldDir.renameTo(newDir)) {
					System.out.println("Files moved to new directory: " + newDir.getAbsolutePath());
				} else {
					System.out.println("Error moving files to new directory: " + newDir.getAbsolutePath());
				}
			} else {
				System.out.println("Error updating files: " + response.getStatusCode());
			}
		} catch (Exception e) {
			System.err.println("Error updating files: " + e.getMessage());
		}
	}

	/**
	 * Delete a file from the server
	 * @param fileName file to delete
	 * @param path path to the file
	 * @param noteId noteId to delete the file from
	 * @param server server address
	 */
	public void deleteFile(String fileName, String path, String noteId, String server) {
		try {
			RestTemplate restTemplate = new RestTemplate();
			String url = server + "api/files/delete/" + noteId + "/" + fileName;
			ResponseEntity<String> response = restTemplate.exchange(url,
					HttpMethod.DELETE,
					null,
					String.class
			);

			if (response.getStatusCode() == HttpStatus.OK) {
				System.out.println("File deleted successfully: " + response.getBody());
				File file = new File(path + File.separator + noteId + File.separator + fileName);
				if (file.delete()) {
					System.out.println("File deleted from local storage: " + file.getAbsolutePath());
				} else {
					System.out.println("Error deleting file from local storage: " + file.getAbsolutePath());
				}
			} else {
				System.out.println("Error deleting file: " + response.getStatusCode());
			}
		} catch (Exception e) {
			System.err.println("Error deleting file: " + e.getMessage());
		}
	}

	/**
	 * Edit the name of a file
	 * @param path path to the file
	 * @param fileName file to edit
	 * @param newFileName new file name
	 * @param noteId noteId to edit the file for
	 * @param server server address
	 */
	public void editFileName(String path, String fileName, String newFileName, String noteId, String server) {
		try {
			RestTemplate restTemplate = new RestTemplate();
			ResponseEntity<String> response = restTemplate.exchange(
					server + "api/files/editFile/" + noteId + "/" + fileName + "?fileName=" + newFileName,
					HttpMethod.POST,
					null,
					String.class);
			if (response.getStatusCode() == HttpStatus.OK) {
				System.out.println("File name edited successfully: " + response.getBody());
				File file = new File(path + File.separator + noteId + File.separator + fileName);
				if (file.renameTo(new File(path + File.separator + noteId + File.separator + newFileName))) {
					System.out.println("File name edited locally: " + file.getAbsolutePath());
				} else {
					System.out.println("Error editing file name locally: " + file.getAbsolutePath());
				}

			} else {
				System.out.println("Error editing file name: " + response.getStatusCode());
			}
		} catch (Exception e) {
			System.err.println("Error editing file name: " + e.getMessage());
		}
	}

	/**
	 * Download a file from the server, save it to the specified path and return the file
	 * @param fileName file to download
	 * @param path path to save the file to
	 * @param noteId noteId to download the file from
	 * @param server server address
	 * @return the downloaded file
	 */
	public File downloadFile(String fileName, String path, String noteId, String server) {
		try{
			RestTemplate restTemplate = new RestTemplate();
			String url = server + "api/files/get/" + noteId + "/" + fileName;
			ResponseEntity<Resource> response = restTemplate.getForEntity(
					url,
					Resource.class);
			if (response.getStatusCode() == HttpStatus.OK) {
				File file = new File(path + File.separator + fileName);
				if(!file.getParentFile().exists()){
					file.getParentFile().mkdirs();
				}
				try (FileOutputStream fos = new FileOutputStream(file)) {
					fos.write(response.getBody().getInputStream().readAllBytes());
					return file;
				} catch (Exception e) {
					System.err.println("Error writing file: " + e.getMessage());
				}
				System.out.println("File downloaded successfully: " + file.getAbsolutePath());
			} else {
				System.out.println("Error downloading file: " + response.getStatusCode());
			}
		} catch (Exception e) {
			System.err.println("Error downloading file: " + e.getMessage());
		}
		return null;
	}

	public List<FileEntity> getFilesEntitiesByNoteId(String noteId, String server) {
		try {
			RestTemplate restTemplate = new RestTemplate();
			ResponseEntity<List<FileEntity>> response = restTemplate.exchange(
					server + "api/files/" + noteId,
					HttpMethod.GET,
					null,
					new ParameterizedTypeReference<>() {
					}
			);

			if (response.getStatusCode() == HttpStatus.OK) {
				System.out.println("Files retrieved successfully: " + response.getBody());
				return response.getBody();
			} else {
				System.out.println("Error retrieving files: " + response.getStatusCode());
			}
		} catch (Exception e) {
			System.err.println("Error retrieving files: " + e.getMessage());
		}
		return null;
	}
    /**
     * UNUSED, FOR REMOVAL (collection's path should not change, and it has no other parameters)
     * Replaces a {@code Collection} that is already in the database with a new version of it.
     *
     * @param collectionReference Metadata of the collection to be edited.
     * @param notes               Notes to be edited in the collection.
     */
    public void editCollection(CollectionReference collectionReference, List<Note> notes) {
        try {
            String server = collectionReference.getServerAddress();
            String name = collectionReference.getServerName();
            ResponseEntity<Void> ignore = client.put()
                    .uri(server + "api/collections/edit/" + name)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(notes)
                    .retrieve()
                    .onStatus(statusHandler.isBad(),
                            statusHandler.invalidNoteName())
                    .onStatus(statusHandler.isNotFound(),
                            statusHandler.collectionNotFound())
                    .onStatus(statusHandler.violatesConstraints(),
                            statusHandler.sameCollectionName())
                    .toBodilessEntity();
        }
        catch(Exception e){
            if (! (e instanceof ResponseStatusException))
                throw statusHandler.failedConnectionException();
        }
    }
}