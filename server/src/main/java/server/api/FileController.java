package server.api;

import commons.FileEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import server.database.FileRepository;

import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping("/api/files")
public class FileController {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Autowired
    private FileRepository fileRepository;

    /**
     * Upload File Endpoint
     * @param file file to upload
     * @param noteId id of note
     * @return response message
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file, @RequestParam("noteId") String noteId) {
        try {
            String fileName = System.currentTimeMillis() + "-" + file.getOriginalFilename();
            File destFile = new File(uploadDir + File.separator + fileName);
            file.transferTo(destFile);

            FileEntity fileEntity = new FileEntity();
            fileEntity.setNoteId(noteId);
            fileEntity.setFileName(fileName);
            fileEntity.setFilePath(destFile.getAbsolutePath());
            fileEntity.setFileType(file.getContentType());
            fileRepository.save(fileEntity);

            return ResponseEntity.ok(fileEntity); // Return FileEntity as the response
        } catch (IOException e) {
            return ResponseEntity.status(500).body("Error uploading file: " + e.getMessage());
        }
    }

    /**
     * Delete File Endpoint
     * @param fileName file to delete
     * @return response message
     */
    @DeleteMapping("/delete/{fileName}")
    public ResponseEntity<?> deleteFile(@PathVariable String fileName) {
        try {
            FileEntity fileEntity = fileRepository.findByFileName(fileName);
            if (fileEntity == null) {
                return ResponseEntity.status(404).body("File not found in database.");
            }

            File file = new File(fileEntity.getFilePath());
            if (file.exists() && !file.delete()) {
                return ResponseEntity.status(500).body("Error deleting file from disk.");
            }

            fileRepository.delete(fileEntity);

            return ResponseEntity.ok("File deleted successfully: " + fileEntity);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error deleting file: " + e.getMessage());
        }
    }

    /**
     * Get File Metadata Endpoint
     * @param fileName selected file
     * @return metadata of the file
     */
    @GetMapping("/{fileName}")
    public ResponseEntity<?> getFileMetadata(@PathVariable String fileName) {
        FileEntity fileEntity = fileRepository.findByFileName(fileName);
        if (fileEntity == null) {
            return ResponseEntity.status(404).body("File not found in database.");
        }
        return ResponseEntity.ok(fileEntity);
    }
}
