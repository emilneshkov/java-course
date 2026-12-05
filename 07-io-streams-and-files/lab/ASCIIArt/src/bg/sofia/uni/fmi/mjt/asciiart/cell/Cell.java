package bg.sofia.uni.fmi.mjt.asciiart.cell;

import bg.sofia.uni.fmi.mjt.asciiart.brightness.BrightnessConverter;
import bg.sofia.uni.fmi.mjt.asciiart.util.RGBUtil;

import java.awt.image.BufferedImage;

public record Cell(int rgb, int brightness) {

    public static Cell fromImage(BufferedImage image, int startX,
                                 int startY, int width, int height,
                                 BrightnessConverter brightnessConverter) {
        int rgb = calculateAverageRgb(image, startX, startY, width, height);

        return new Cell(rgb, brightnessConverter.brightness(rgb));
    }

    private static int calculateAverageRgb(BufferedImage image, int startX, int startY, int width, int height) {
        long redSum = 0;
        long greenSum = 0;
        long blueSum = 0;

        for (int y = startY; y < startY + height; y++) {
            for (int x = startX; x < startX + width; x++) {
                int rgb = image.getRGB(x, y);

                redSum += RGBUtil.getRed(rgb);
                greenSum += RGBUtil.getGreen(rgb);
                blueSum += RGBUtil.getBlue(rgb);
            }
        }

        long pixelCount = (long) width * height;

        return RGBUtil.packRgb(
                (int) (redSum / pixelCount),
                (int) (greenSum / pixelCount),
                (int) (blueSum / pixelCount)
        );
    }

    public Cell withBrightness(int brightness) {
        return new Cell(rgb, brightness);
    }
}