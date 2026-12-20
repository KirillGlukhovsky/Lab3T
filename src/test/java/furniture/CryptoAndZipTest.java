package furniture;

import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class CryptoAndZipTest {

    @Test
    void md5HexFormatAndDeterminism() throws Exception {
        String hash1 = Crypto.md5Hex("secret123");
        String hash2 = Crypto.md5Hex("secret123");
        String other = Crypto.md5Hex("secret124");

        assertEquals(32, hash1.length());
        assertEquals(hash1, hash2);
        assertNotEquals(hash1, other);
    }

    @Test
    void aesEncryptAndDecryptRoundTrip(@TempDir Path tempDir) throws Exception {
        Path original = tempDir.resolve("plain.txt");
        Path encrypted = tempDir.resolve("plain.enc");
        Path decrypted = tempDir.resolve("plain_dec.txt");

        String text = "1;Гостиная;Милан;Дуб;5;45000.0;2024-03-15\n";
        Files.writeString(original, text, StandardCharsets.UTF_8);

        Crypto.encrypt(original.toString(), encrypted.toString(), "my-key");
        assertFalse(Arrays.equals(Files.readAllBytes(original), Files.readAllBytes(encrypted)));

        Crypto.decrypt(encrypted.toString(), decrypted.toString(), "my-key");
        assertEquals(text, Files.readString(decrypted, StandardCharsets.UTF_8));
    }

    @Test
    void aesDecryptWithWrongKeyFailsOrChangesData(@TempDir Path tempDir) throws Exception {
        Path original = tempDir.resolve("plain.txt");
        Path encrypted = tempDir.resolve("plain.enc");
        Path decrypted = tempDir.resolve("plain_dec.txt");

        String text = "1;Гостиная;Милан;Дуб;5;45000.0;2024-03-15";
        Files.writeString(original, text, StandardCharsets.UTF_8);
        Crypto.encrypt(original.toString(), encrypted.toString(), "correct-key");

        try {
            Crypto.decrypt(encrypted.toString(), decrypted.toString(), "wrong-key");
            assertFalse(Arrays.equals(Files.readAllBytes(original), Files.readAllBytes(decrypted)));
        } catch (Exception expected) {
            assertNotNull(expected);
        }
    }

    @Test
    void zipPackAndUnpackRoundTrip(@TempDir Path tempDir) throws Exception {
        Path f1 = tempDir.resolve("a.txt");
        Path f2 = tempDir.resolve("b.json");
        Path missing = tempDir.resolve("missing.xml");
        Files.writeString(f1, "Тест 1", StandardCharsets.UTF_8);
        Files.writeString(f2, "[{\"id\":1}]", StandardCharsets.UTF_8);

        Path zip = tempDir.resolve("archive.zip");
        ZipArchive.pack(zip.toString(), f1.toString(), f2.toString(), missing.toString());
        assertTrue(Files.exists(zip));

        Path outDir = tempDir.resolve("unzipped");
        ZipArchive.unpack(zip.toString(), outDir.toString());

        assertEquals("Тест 1", Files.readString(outDir.resolve("a.txt"), StandardCharsets.UTF_8));
        assertEquals("[{\"id\":1}]", Files.readString(outDir.resolve("b.json"), StandardCharsets.UTF_8));
        assertFalse(Files.exists(outDir.resolve("missing.xml")));
    }

    @Test
    void zipUnpackSkipsDirectoryEntries(@TempDir Path tempDir) throws Exception {
        Path zip = tempDir.resolve("with-dir.zip");
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zip.toFile()))) {
            zos.putNextEntry(new ZipEntry("nested/"));
            zos.closeEntry();
            zos.putNextEntry(new ZipEntry("nested/file.txt"));
            zos.write("ok".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }

        Path outDir = tempDir.resolve("out");
        ZipArchive.unpack(zip.toString(), outDir.toString());
        assertEquals("ok", Files.readString(outDir.resolve("file.txt"), StandardCharsets.UTF_8));
    }
}