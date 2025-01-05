package client.scenesBackend;

import commons.FileEntity;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.File;

public class FileCtrlBackend {

    private final String serverUrl = "http://localhost:8080/api/files";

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
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<String> response = restTemplate.exchange(
                    serverUrl + "/delete/" + fileName,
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
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<FileEntity> response = restTemplate.getForEntity(serverUrl + "/" + fileName, FileEntity.class);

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
}