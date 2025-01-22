package client.scenesBackend;

import client.scenes.MainCtrl;
import client.utils.FileSelector;
import com.google.inject.Inject;
import commons.FileEntity;

import commons.Note;
import javafx.application.Platform;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.util.List;

public class FileCtrlBackend {


    private final String serverUrl = "http://localhost:8080/api/files";

    private Note note;

    private MainCtrl mainCtrl;

    @Inject
    public FileCtrlBackend(MainCtrl mainCtrl){
        this.mainCtrl = mainCtrl;
    }

    //Upload File
    public void uploadFile(File file, String noteId) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", new FileSystemResource(file));
            body.add("noteId", noteId);

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
            ResponseEntity<FileEntity> response = restTemplate.postForEntity(serverUrl + "/upload", requestEntity, FileEntity.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                System.out.println("File uploaded successfully: " + response.getBody());
            } else {
                System.out.println("Error uploading file: " + response.getStatusCode());
            }
        } catch (Exception e) {
            if(mainCtrl.overviewCtrl.backend.connectionError(e, "")){
                mainCtrl.overviewCtrl.backend.setCurrentNote(null);
                mainCtrl.overviewCtrl.backend.refreshRoutine();
            }
            System.err.println("Error uploading file: " + e.getMessage());
        }
    }

    //Delete File
    public void deleteFile(String fileName) {
        try {
            String noteId = Long.toString(note.getId());
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<String> response = restTemplate.exchange(
                    serverUrl + "/delete/" + noteId + File.separator + fileName,
                    HttpMethod.DELETE,
                    null,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                System.out.println("File deleted successfully: " + response.getBody());
            } else {
                System.out.println("Error deleting file: " + response.getStatusCode());
            }
        } catch (Exception e) {
            if(mainCtrl.overviewCtrl.backend.connectionError(e, "")){
                mainCtrl.overviewCtrl.backend.setCurrentNote(null);
                mainCtrl.overviewCtrl.backend.refreshRoutine();
            }
            System.err.println("Error deleting file: " + e.getMessage());
        }
    }

    //Get File Metadata
    public FileEntity getFileMetadata(String fileName) {
        try {
            String noteId = Long.toString(note.getId());
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<FileEntity> response = restTemplate.getForEntity(serverUrl
                    + File.separator + noteId + File.separator + fileName, FileEntity.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            } else {
                System.out.println("Error fetching file metadata: " + response.getStatusCode());
                return null;
            }
        } catch (Exception e) {
            if(mainCtrl.overviewCtrl.backend.connectionError(e, "")){
                mainCtrl.overviewCtrl.backend.setCurrentNote(null);
                mainCtrl.overviewCtrl.backend.refreshRoutine();
            }
            return null;
        }
    }

    /**
     * Add files of a specific Note to the server
     */
    public void addFiles(){

        Platform.runLater(() -> {
            mainCtrl.overviewCtrl.backend.searchBar.clear();
            mainCtrl.overlay.setVisible(true);
        });
        Platform.runLater(() -> mainCtrl.disableShortcuts());

        Stage fileStage = new Stage();
        fileStage.initModality(Modality.APPLICATION_MODAL);
        List<File> files = FileSelector.selectFiles(fileStage);
        Platform.runLater(() -> mainCtrl.overlay.setVisible(false));
        Platform.runLater(() -> mainCtrl.enableShortcuts());

        mainCtrl.overviewCtrl.backend.noteTableView.requestFocus();

        if (files != null) {
            if(note == null){
                System.err.println("Note not set");
            }
            for (File file : files) {
                uploadFile(file, Long.toString(note.getId()));
            }
        }
    }

    public void setNote (Note note){
        this.note = note;
    }

    /**
     * Delete all files of a specific Note from the server
     */
    public void deleteFilesByNoteId() {
        try {
            String noteId = Long.toString(note.getId());
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<String> response = restTemplate.exchange(
                    serverUrl + "/deletebyNoteId/" + noteId,
                    HttpMethod.DELETE,
                    null,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                System.out.println("Files deleted successfully: " + response.getBody());
            } else {
                System.out.println("Error deleting files: " + response.getStatusCode());
            }
        } catch (Exception e) {
            if(mainCtrl.overviewCtrl.backend.connectionError(e, "")){
                mainCtrl.overviewCtrl.backend.setCurrentNote(null);
                mainCtrl.overviewCtrl.backend.refreshRoutine();
            }
        }
    }

    public void editFileName(String fileName, String newFileName) {
        // TODO: implement this method
    }
}