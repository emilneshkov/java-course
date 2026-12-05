package bg.sofia.uni.fmi.mjt.asciiart;

import bg.sofia.uni.fmi.mjt.asciiart.brightness.LuminanceBrightness;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.DensityRamp;
import bg.sofia.uni.fmi.mjt.asciiart.render.PlainCellRenderer;
import bg.sofia.uni.fmi.mjt.asciiart.filesystem.LocalFileSystemImageManager;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Main {

    public static void main(String[] args) throws IOException {
        var manager = new LocalFileSystemImageManager();

        BufferedImage image = manager.loadImage(new File("RRG.jpg"));

        var converter = new DefaultAsciiArtConverter(
                new LuminanceBrightness(),
                new DensityRamp(),
                new PlainCellRenderer()
        );

        String result = converter.convert(image, 100);

        System.out.println(result);
        manager.saveAsciiArt(result, new File("output.txt"));
    }
}