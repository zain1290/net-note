package server.database;

import commons.FileEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FileRepository extends JpaRepository<FileEntity, Long> {

    FileEntity findByFileName(String fileName);

    List<FileEntity> findAllByNoteId(String noteId);
}
