package bg.sofia.uni.fmi.mjt.asciiart.brightness;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LuminanceBrightnessTest {

    private BrightnessConverter converter;

    @BeforeEach
    void setUp() {
        converter = new LuminanceBrightness();
    }

    @Test
    void testBrightnessBlack() {
        assertEquals(0, converter.brightness(0x000000),
                "Incorrect black brightness");
    }

    @Test
    void testBrightnessWhite() {
        assertEquals(255, converter.brightness(0xFFFFFF),
                "Incorrect white brightness");
    }

    @Test
    void testBrightnessPrimaryColors() {
        assertEquals(76, converter.brightness(0xFF0000),
                "Incorrect red brightness");

        assertEquals(150, converter.brightness(0x00FF00),
                "Incorrect green brightness");

        assertEquals(29, converter.brightness(0x0000FF),
                "Incorrect blue brightness");
    }

    @Test
    void testBrightnessMixedColor() {
        assertEquals(141, converter.brightness(0x6496C8),
                "Incorrect mixed color brightness");
    }

    @Test
    void testBrightnessIgnoresAlpha() {
        assertEquals(141, converter.brightness(0xFF6496C8),
                "Alpha should not affect brightness");
    }
}