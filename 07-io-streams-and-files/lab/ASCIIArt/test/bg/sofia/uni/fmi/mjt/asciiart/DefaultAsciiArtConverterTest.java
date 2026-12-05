package bg.sofia.uni.fmi.mjt.asciiart;

import bg.sofia.uni.fmi.mjt.asciiart.brightness.LuminanceBrightness;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.DensityRamp;
import bg.sofia.uni.fmi.mjt.asciiart.render.PlainCellRenderer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DefaultAsciiArtConverterTest {

    private AsciiArtConverter converter;
    private BufferedImage image;

    @BeforeEach
    void setUp() {
        converter = new DefaultAsciiArtConverter(
                new LuminanceBrightness(),
                new DensityRamp(),
                new PlainCellRenderer()
        );

        image = new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB);
    }

    @Test
    void testConstructorNullArguments() {
        assertThrows(IllegalArgumentException.class,
                () -> new DefaultAsciiArtConverter(
                        null, new DensityRamp(), new PlainCellRenderer()),
                "Null brightness converter");

        assertThrows(IllegalArgumentException.class,
                () -> new DefaultAsciiArtConverter(
                        new LuminanceBrightness(), null, new PlainCellRenderer()),
                "Null ramp");

        assertThrows(IllegalArgumentException.class,
                () -> new DefaultAsciiArtConverter(
                        new LuminanceBrightness(), new DensityRamp(), null),
                "Null renderer");
    }

    @Test
    void testConvertNullImage() {
        assertThrows(IllegalArgumentException.class,
                () -> converter.convert(null, 2),
                "Null image should be rejected");
    }

    @Test
    void testConvertNonPositiveWidth() {
        assertThrows(IllegalArgumentException.class,
                () -> converter.convert(image, 0),
                "Invalid width should be rejected");

        assertThrows(IllegalArgumentException.class,
                () -> converter.convert(image, -1),
                "Negative width should be rejected");
    }

    @Test
    void testConvertWidthGreaterThanImageWidth() {
        assertThrows(IllegalArgumentException.class,
                () -> converter.convert(image, 5),
                "Width exceeds image width");
    }

    @Test
    void testConvertBlackImage() {
        assertEquals("@@@@\n@@@@", converter.convert(image, 4),
                "Incorrect black image conversion");
    }

    @Test
    void testConvertWhiteImage() {
        fillImage(0xFFFFFF);

        assertEquals("    \n    ", converter.convert(image, 4),
                "Incorrect white image conversion");
    }

    @Test
    void testConvertNoCompleteCells() {
        BufferedImage smallImage = new BufferedImage(4, 1, BufferedImage.TYPE_INT_RGB);

        assertEquals("", converter.convert(smallImage, 4),
                "Output should be empty");
    }

    @Test
    void testConvertContrastStretch() {
        for (int y = 0; y < image.getHeight(); y++) {
            image.setRGB(0, y, 0x323232);
            image.setRGB(1, y, 0x646464);
            image.setRGB(2, y, 0x969696);
            image.setRGB(3, y, 0xC8C8C8);
        }

        assertEquals("@*-\u0020\n@*-\u0020", converter.convert(image, 4),
                "Incorrect contrast stretch");
    }

    @Test
    void testConvertAverageCellColor() {
        for (int x = 0; x < image.getWidth(); x++) {
            image.setRGB(x, 0, 0xFFFFFF);
            image.setRGB(x, 2, 0xFFFFFF);
        }

        assertEquals("====\n====", converter.convert(image, 4),
                "Incorrect average cell color");
    }

    private void fillImage(int rgb) {
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                image.setRGB(x, y, rgb);
            }
        }
    }
}