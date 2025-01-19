package server.api;

import commons.FileEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import server.database.FileRepository;

import java.io.*;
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
            fileEntity.setFileName(file.getOriginalFilename());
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
     * @param noteId id of note
     * @param fileName selected file
     * @return response message
     */
    @DeleteMapping("/delete/{noteId}/{fileName}")
    public ResponseEntity<?> deleteFile(@PathVariable String noteId, @PathVariable String fileName) {
        try {
            List<FileEntity> fileEntities = fileRepository.findAllByNoteId(noteId);
            FileEntity fileEntity = fileEntities.stream()
                    .filter(f -> f.getFileName().equals(fileName)).findFirst().orElse(null);
            if (fileEntity == null) {
                return ResponseEntity.status(404).body("File not found in database.");
            }

            File file = new File(fileEntity.getFilePath() + File.separator + fileEntity.getFileName());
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
     * Delete Files by NoteId Endpoint
     * @param noteId id of note
     * @return response message
     */
    @DeleteMapping("/deleteByNoteId/{noteId}")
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

    /**
     * Edit Note ID of all files related to the original file Endpoint
     * @param noteId id of note
     * @param newNoteId new note id
     * @return response message
     */
    @PostMapping("/editNoteId/{noteId}")
    public ResponseEntity<?> editNoteId(@PathVariable String noteId, @RequestParam("newNoteId") String newNoteId) {
        try {
            List<FileEntity> fileEntities = fileRepository.findAllByNoteId(noteId);
            if (fileEntities == null) {
                return ResponseEntity.status(404).body("File repository not found in database.");
            }
            for(FileEntity fileEntity : fileEntities) {
                fileEntity.setNoteId(newNoteId);
                fileEntity.setFilePath(uploadDir + File.separator + newNoteId);
                fileRepository.save(fileEntity);
            }
            File dir = new File(uploadDir + File.separator + noteId);
            File newDir = new File(uploadDir + File.separator + newNoteId);
            if (dir.exists() && !dir.renameTo(newDir)) {
                return ResponseEntity.status(500).body("Error changing note ID in file system.");
            }
            return ResponseEntity.ok("Files note ID was successfully changed to " + newNoteId);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error changing note ID: " + e.getMessage());
        }
    }

    /**
     * Edit File Name Endpoint
     * @param noteId id of note
     * @param fileName selected file
     * @param newFileName new file name
     * @return response message
     */
    @PostMapping("/editFile/{noteId}/{fileName}")
    public ResponseEntity<?> editFileName(@PathVariable String noteId, @PathVariable String fileName,
                                          @RequestParam("fileName") String newFileName) {
        if(newFileName == null || newFileName.contains("/")
                || newFileName.contains("\\") || newFileName.contains(":")
                || newFileName.contains("*") || newFileName.contains("?")
                || newFileName.contains("\"") || newFileName.contains("<")
                || newFileName.contains(">") || newFileName.contains("|")) {
            return ResponseEntity.status(400).body("Invalid file name.");
        }
        try {
            List<FileEntity> fileEntities = fileRepository.findAllByNoteId(noteId);
            FileEntity fileEntity = fileEntities.stream()
                    .filter(f -> f.getFileName().equals(fileName)).findFirst().orElse(null);
            if (fileEntity == null) {
                return ResponseEntity.status(404).body("File not found in database.");
            }
            File file = new File(fileEntity.getFilePath() + File.separator + fileEntity.getFileName());
            File newFile = new File(file.getParent(),
                    newFileName + "." + fileEntity.getFileType().split("/")[1]);
            if (file.exists() && !file.renameTo(newFile)) {
                return ResponseEntity.status(500).body("Error renaming file.");
            }
            fileEntity.setFileName(newFileName);
            fileEntity.setFilePath(newFile.getAbsolutePath());
            fileRepository.save(fileEntity);
            return ResponseEntity.ok("File renamed successfully: " + fileEntity);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error renaming file: " + e.getMessage());
        }
    }


    /**
     * Get File Endpoint
     * @param noteId id of note
     * @param fileName selected file name
     * @return file
     */
    @GetMapping("/get/{noteId}/{fileName}")
    public ResponseEntity<?> getFile(@PathVariable String noteId, @PathVariable String fileName) {
        List<FileEntity> fileEntities = fileRepository.findAllByNoteId(noteId);
        FileEntity fileEntity = fileEntities.stream()
                .filter(f -> f.getFileName().equals(fileName)).findFirst().orElse(null);
        if (fileEntity == null) {
            return ResponseEntity.status(404).body("File not found in database.");
        }
        File file = new File(fileEntity.getFilePath() + File.separator + fileEntity.getFileName());
        try {
            FileInputStream fis = new FileInputStream(file);
            InputStreamResource resource = new InputStreamResource(fis);
            return ResponseEntity.ok()
                    .contentLength(file.length())
                    .contentType(MediaType.parseMediaType(fileEntity.getFileType()))
                    .body(resource);

        } catch (FileNotFoundException e) {
            return ResponseEntity.status(500).body("File not found on disk.");
        }
    }

    /**
     * Get File Metadata Endpoint
     * @param noteId id of note
     * @param fileName selected file
     * @return metadata of the file
     */
    @GetMapping("/{noteId}/{fileName}")
    public ResponseEntity<?> getFileMetadata(@PathVariable String noteId, @PathVariable String fileName) {
        List<FileEntity> fileEntities = fileRepository.findAllByNoteId(noteId);
        FileEntity fileEntity = fileEntities.stream()
                .filter(f -> f.getFileName().equals(fileName)).findFirst().orElse(null);
        if (fileEntity == null) {
            return ResponseEntity.status(404).body("File not found in database.");
        }
        return ResponseEntity.ok(fileEntity);
    }

    /**
     * Get All Files Metadata by NoteId Endpoint
     * @param noteId id of note
     * @return metadata of all files
     */
    @GetMapping("/{noteId}")
    public ResponseEntity<?> getFilesMetadataByNoteId(@PathVariable String noteId) {
        List<FileEntity> fileEntities = fileRepository.findAllByNoteId(noteId);
        return ResponseEntity.ok(fileEntities);
    }

    /**
     * Get All Images Metadata by NoteId Endpoint
     * @param noteId id of note
     * @return metadata of all images
     */
    @GetMapping("/getImagesMetadataByNoteId/{noteId}")
    public ResponseEntity<?> getAllImagesMetadataByNoteId(@PathVariable String noteId) {
        List<FileEntity> fileEntities = fileRepository.findAllByNoteIdAndFileType(noteId, "image/jpeg");
        List<FileEntity> pngFileEntities = fileRepository.findAllByNoteIdAndFileType(noteId, "image/png");
        List<FileEntity> gifFileEntities = fileRepository.findAllByNoteIdAndFileType(noteId, "image/gif");
        fileEntities.addAll(gifFileEntities);
        fileEntities.addAll(pngFileEntities);
        return ResponseEntity.ok(fileEntities);
    }

}
