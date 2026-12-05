package bg.sofia.uni.fmi.mjt.asciiart.filesystem;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LocalFileSystemImageManagerTest {

    @TempDir
    Path tempDir;

    private FileSystemImageManager manager;

    @BeforeEach
    void setUp() {
        manager = new LocalFileSystemImageManager();
    }

    @Test
    void testLoadImage() throws IOException {
        File file = createImage("image.png", "png");

        BufferedImage image = manager.loadImage(file);

        assertEquals(4, image.getWidth(), "Incorrect width");
        assertEquals(4, image.getHeight(), "Incorrect height");
    }

    @Test
    void testLoadImageNullFile() {
        assertThrows(IllegalArgumentException.class,
                () -> manager.loadImage(null),
                "Null file should be rejected");
    }

    @Test
    void testLoadImageInvalidContent() throws IOException {
        File file = tempDir.resolve("invalid.png").toFile();

        Files.writeString(file.toPath(), "Not an image");

        assertThrows(IOException.class,
                () -> manager.loadImage(file),
                "Invalid image content");
    }

    @Test
    void testLoadImageNonExistingFile() {
        File file = tempDir.resolve("missing.png").toFile();

        assertThrows(IOException.class,
                () -> manager.loadImage(file),
                "Missing file should be rejected");
    }

    @Test
    void testLoadImageUnsupportedFormat() throws IOException {
        File file = createImage("image.gif", "gif");

        assertThrows(IOException.class,
                () -> manager.loadImage(file),
                "Unsupported format should be rejected");
    }

    @Test
    void testLoadImagesFromDirectory() throws IOException {
        createImage("first.png", "png");
        createImage("second.jpg", "jpeg");
        createImage("third.bmp", "bmp");

        List<BufferedImage> images =
                manager.loadImagesFromDirectory(tempDir.toFile());

        assertEquals(3, images.size(), "Incorrect image count");
    }

    @Test
    void testLoadImagesFromDirectoryWithUnsupportedFile()
            throws IOException {
        createImage("image.png", "png");
        Files.createFile(tempDir.resolve("notes.txt"));

        assertThrows(IOException.class,
                () -> manager.loadImagesFromDirectory(tempDir.toFile()),
                "Unsupported file should be rejected");
    }

    @Test
    void testLoadImagesFromInvalidDirectory() {
        File directory = tempDir.resolve("missing").toFile();

        assertThrows(IOException.class,
                () -> manager.loadImagesFromDirectory(directory),
                "Invalid directory should be rejected");
    }

    @Test
    void testLoadImagesFromNullDirectory() {
        assertThrows(IllegalArgumentException.class,
                () -> manager.loadImagesFromDirectory(null),
                "Null directory should be rejected");
    }

    @Test
    void testSaveAsciiArt() throws IOException {
        String asciiArt = "@#*=\n=+:.";
        File file = tempDir.resolve("output.txt").toFile();

        manager.saveAsciiArt(asciiArt, file);

        assertEquals(asciiArt, Files.readString(file.toPath()),
                "Incorrect file content");
    }

    @Test
    void testSaveAsciiArtExistingFile() throws IOException {
        File file = Files.createFile(
                tempDir.resolve("output.txt")).toFile();

        assertThrows(IOException.class,
                () -> manager.saveAsciiArt("@#", file),
                "Existing file should not be overwritten");
    }

    @Test
    void testSaveAsciiArtMissingParentDirectory() {
        File file = tempDir.resolve("missing/output.txt").toFile();

        assertThrows(IOException.class,
                () -> manager.saveAsciiArt("@#", file),
                "Missing parent should be rejected");
    }

    @Test
    void testSaveAsciiArtNullArguments() {
        File file = tempDir.resolve("output.txt").toFile();

        assertThrows(IllegalArgumentException.class,
                () -> manager.saveAsciiArt(null, file),
                "Null text should be rejected");

        assertThrows(IllegalArgumentException.class,
                () -> manager.saveAsciiArt("@#", null),
                "Null file should be rejected");
    }

    private File createImage(String fileName, String format)
            throws IOException {
        BufferedImage image = new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB);

        File file = tempDir.resolve(fileName).toFile();

        ImageIO.write(image, format, file);

        return file;
    }
}