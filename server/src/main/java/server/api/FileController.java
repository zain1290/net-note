package server.api;

import commons.FileEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import server.database.FileRepository;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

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
            if (file == null) {
                return ResponseEntity.status(400).body("No file selected.");
            }
            File dir = new File(uploadDir + File.separator + noteId);
            // Creates the directory if it does not exist
            if (!dir.exists()) {
                if (!dir.mkdirs()) {
                    throw new IOException("Failed to create directory: " + uploadDir + File.separator + noteId);
                }
            }
            File uploadFile = new File(dir, file.getOriginalFilename());
            try (FileOutputStream fos = new FileOutputStream(uploadFile)){
                fos.write(file.getBytes());
            } catch (IOException e) {
                return ResponseEntity.status(500).body("Error saving file: " + e.getMessage());
            }

            FileEntity fileEntity = new FileEntity();
            fileEntity.setNoteId(noteId);
            fileEntity.setFileName(System.currentTimeMillis() + "-" + file.getOriginalFilename());
            fileEntity.setFilePath(dir.getAbsolutePath());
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

    /**
     * Delete Files by NoteId Endpoint
     * @param noteId id of note
     * @return response message
     */
    @DeleteMapping("/deletebyNoteId/{noteId}")
    public ResponseEntity<?> deleteFilesByNoteId(@PathVariable String noteId) {
        try {
            File dir = new File(uploadDir + File.separator + noteId);
            if (!dir.exists()) {
                return ResponseEntity.status(404).body("Directory not found.");
            }
            for (File file : dir.listFiles()) {
                if (!file.delete()) {
                    return ResponseEntity.status(500).body("Error deleting file: " + file.getName());
                }
            }
            if (!dir.delete()) {
                return ResponseEntity.status(500).body("Error deleting directory: " + dir.getName());
            }

            List<FileEntity> fileEntities = fileRepository.findAllByNoteId(noteId);
            fileRepository.deleteAll(fileEntities);
            return ResponseEntity.ok("Files deleted successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error deleting files: " + e.getMessage());
        }
    }
}
