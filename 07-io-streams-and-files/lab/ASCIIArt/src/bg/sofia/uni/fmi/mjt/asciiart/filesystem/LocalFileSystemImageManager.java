package bg.sofia.uni.fmi.mjt.asciiart.filesystem;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class LocalFileSystemImageManager implements  FileSystemImageManager {

    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "bmp");

    @Override
    public BufferedImage loadImage(File imageFile) throws IOException {
        if (imageFile == null) {
            throw new IllegalArgumentException("File cannot be null");
        }

        if (!imageFile.isFile()) {
            throw new IOException("Invalid image file");
        }

        validateImageFormat(imageFile);

        BufferedImage image = ImageIO.read(imageFile);

        if (image == null) {
            throw new IOException("Cannot decode image");
        }

        return image;
    }

    @Override
    public List<BufferedImage> loadImagesFromDirectory(File imagesDirectory) throws IOException {
        if (imagesDirectory == null) {
            throw new IllegalArgumentException("Directory cannot be null");
        }

        if (!imagesDirectory.isDirectory()) {
            throw new IOException("Invalid directory");
        }

        File[] files = imagesDirectory.listFiles();

        if (files == null) {
            throw new IOException("Cannot read directory");
        }

        List<BufferedImage> images = new ArrayList<>();

        for (File file : files) {
            if (file.isFile()) {
                images.add(loadImage(file));
            }
        }

        return images;
    }

    @Override
    public void saveAsciiArt(String asciiArt, File textFile) throws IOException {
        if (asciiArt == null || textFile == null) {
            throw new IllegalArgumentException("Arguments cannot be null");
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                textFile.toPath(),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW)) {

            writer.write(asciiArt);
        }
    }

    private void validateImageFormat(File imageFile) throws IOException {
        String fileName = imageFile.getName().toLowerCase(Locale.ROOT);
        int dotIndex = fileName.lastIndexOf('.');

        String extension = fileName.substring(dotIndex + 1);

        if (dotIndex == -1 || !SUPPORTED_EXTENSIONS.contains(extension)) {
            throw new IOException("Unsupported image format");
        }
    }
}
