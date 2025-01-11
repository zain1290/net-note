package commons;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FileEntityTest {

    @Test
    void testFileEntityProperties() {

        FileEntity fileEntity = new FileEntity();

        fileEntity.setId(1L);
        fileEntity.setNoteId("note123");
        fileEntity.setFileName("example.txt");
        fileEntity.setFilePath("/path/to/example.txt");
        fileEntity.setFileType("text/plain");

        assertEquals(1L, fileEntity.getId());
        assertEquals("note123", fileEntity.getNoteId());
        assertEquals("example.txt", fileEntity.getFileName());
        assertEquals("/path/to/example.txt", fileEntity.getFilePath());
        assertEquals("text/plain", fileEntity.getFileType());
    }

    @Test
    void testDefaultConstructor() {
        FileEntity fileEntity = new FileEntity();

        assertNull(fileEntity.getId());
        assertNull(fileEntity.getNoteId());
        assertNull(fileEntity.getFileName());
        assertNull(fileEntity.getFilePath());
        assertNull(fileEntity.getFileType());
    }

    @Test
    void testEquality() {
        FileEntity fileEntity1 = new FileEntity();
        fileEntity1.setId(1L);
        fileEntity1.setNoteId("note123");
        fileEntity1.setFileName("example.txt");
        fileEntity1.setFilePath("/path/to/example.txt");
        fileEntity1.setFileType("text/plain");

        FileEntity fileEntity2 = new FileEntity();
        fileEntity2.setId(1L);
        fileEntity2.setNoteId("note123");
        fileEntity2.setFileName("example.txt");
        fileEntity2.setFilePath("/path/to/example.txt");
        fileEntity2.setFileType("text/plain");

        assertEquals(fileEntity1, fileEntity2);
    }

    @Test
    void testHashCode() {
        FileEntity fileEntity1 = new FileEntity();
        fileEntity1.setId(1L);
        fileEntity1.setNoteId("note123");
        fileEntity1.setFileName("example.txt");
        fileEntity1.setFilePath("/path/to/example.txt");
        fileEntity1.setFileType("text/plain");

        FileEntity fileEntity2 = new FileEntity();
        fileEntity2.setId(1L);
        fileEntity2.setNoteId("note123");
        fileEntity2.setFileName("example.txt");
        fileEntity2.setFilePath("/path/to/example.txt");
        fileEntity2.setFileType("text/plain");

        assertEquals(fileEntity1.hashCode(), fileEntity2.hashCode());
    }

    @Test
    void testToString() {
        FileEntity fileEntity = new FileEntity();
        fileEntity.setId(1L);
        fileEntity.setNoteId("note123");
        fileEntity.setFileName("example.txt");
        fileEntity.setFilePath("/path/to/example.txt");
        fileEntity.setFileType("text/plain");

        String expected = "FileEntity{id=1, noteId='note123', fileName='example.txt', filePath='/path/to/example.txt', fileType='text/plain'}";

        assertEquals(expected, fileEntity.toString());
    }

    @Test
    void testInequality() {
        FileEntity fileEntity1 = new FileEntity();
        fileEntity1.setId(1L);
        fileEntity1.setNoteId("note123");
        fileEntity1.setFileName("example.txt");
        fileEntity1.setFilePath("/path/to/example.txt");
        fileEntity1.setFileType("text/plain");

        FileEntity fileEntity2 = new FileEntity();
        fileEntity2.setId(2L);
        fileEntity2.setNoteId("note456");
        fileEntity2.setFileName("anotherFile.txt");
        fileEntity2.setFilePath("/path/to/anotherFile.txt");
        fileEntity2.setFileType("text/html");

        assertNotEquals(fileEntity1, fileEntity2);
    }

    @Test
    void testNullEquality() {
        FileEntity fileEntity = new FileEntity();
        fileEntity.setId(1L);
        fileEntity.setNoteId("note123");
        fileEntity.setFileName("example.txt");
        fileEntity.setFilePath("/path/to/example.txt");
        fileEntity.setFileType("text/plain");

        assertNotEquals(fileEntity, null);
    }

}
