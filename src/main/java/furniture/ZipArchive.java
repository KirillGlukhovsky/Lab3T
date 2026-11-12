package furniture;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class ZipArchive {
    public static void pack(String zipPath, String... files) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipPath))) {
            for (String name : files) {
                File file = new File(name);
                if (!file.exists()) {
                    continue;
                }
                zos.putNextEntry(new ZipEntry(file.getName()));
                Files.copy(file.toPath(), zos);
                zos.closeEntry();
            }
        }
    }

    public static void unpack(String zipPath, String dir) throws IOException {
        Files.createDirectories(Paths.get(dir));
        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipPath))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    zis.closeEntry();
                    continue;
                }
                String name = new File(entry.getName()).getName();
                Files.copy(zis, Paths.get(dir, name), StandardCopyOption.REPLACE_EXISTING);
                zis.closeEntry();
            }
        }
    }
}
