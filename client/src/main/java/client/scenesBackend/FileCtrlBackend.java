package client.scenesBackend;

import client.utils.FileSelector;
import commons.FileEntity;

import commons.Note;
import javafx.stage.Stage;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class FileCtrlBackend {


    private final String serverUrl = "http://localhost:8080/api/files";

    private Note note;

    private List<File> files;

    public FileCtrlBackend() {
        files = new ArrayList<>();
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
            System.err.println("Error fetching file metadata: " + e.getMessage());
            return null;
        }
    }

//    public List<FileEntity> getFilesMetadata() {
//        try {
//            String noteId = Long.toString(note.getId());
//            RestTemplate restTemplate = new RestTemplate();
//            ResponseEntity<List<FileEntity>> response = restTemplate.exchange(serverUrl
//                    + File.separator + noteId, HttpMethod.GET, null,
//                    new ParameterizedTypeReference<List<FileEntity>>() {});
//
//            if (response.getStatusCode() == HttpStatus.OK) {
//                return response.getBody();
//            } else {
//                System.out.println("Error fetching files metadata or no files available: " + response.getStatusCode());
//                return null;
//            }
//        } catch (Exception e) {
//            System.err.println("Error fetching files metadata: " + e.getMessage());
//            return null;
//        }
//    }

    /**
     * Add files of a specific Note to the server
     */
    public void addFiles(){
        List<File> files = FileSelector.selectFiles(new Stage());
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
                    serverUrl + "/deleteByNoteId/" + noteId,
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
            System.err.println("Error deleting files: " + e.getMessage());
        }
    }

    public void editFileName(String fileName, String newFileName) {
        // TODO: implement this method
    }

//    private List<File> getAllFilesNote(){
//        List<FileEntity> fileEntities = getFilesMetadata();
//        List<File> files = new ArrayList<>();
//        for(FileEntity fileEntity : fileEntities){
//                File file = getFile(fileEntity.getFileName());
//                if (file != null) {
//                    files.add(file);
//                }
//        }
//        return null;
//    }

//    private File getFile(String fileName) {
//        try{
//            String noteId = Long.toString(note.getId());
//            RestTemplate restTemplate = new RestTemplate();
//            ResponseEntity<byte[]> response = restTemplate.exchange(
//                    serverUrl + "/get/" + noteId + File.separator + fileName,
//                    HttpMethod.GET,
//                    null,
//                    byte[].class;
//        }
//    }
}