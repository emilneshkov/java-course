package bg.sofia.uni.fmi.mjt.asciiart.ramp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DensityRampTest {

    private CharacterRamp ramp;
    private CharacterRamp invertedRamp;

    @BeforeEach
    void setUp() {
        ramp = new DensityRamp();
        invertedRamp = new DensityRamp(true);
    }

    @Test
    void testCharForDefaultBoundaries() {
        assertEquals('@', ramp.charFor(0), "Incorrect darkest symbol");
        assertEquals(' ', ramp.charFor(255), "Incorrect lightest symbol");
    }

    @Test
    void testCharForInvertedBoundaries() {
        assertEquals(' ', invertedRamp.charFor(0), "Incorrect inverted symbol");
        assertEquals('@', invertedRamp.charFor(255), "Incorrect inverted symbol");
    }

    @Test
    void testCharForIntermediateBrightness() {
        assertEquals('+', ramp.charFor(100), "Incorrect ramp symbol");
    }

    @Test
    void testCharForInvertedIntermediateBrightness() {
        assertEquals('-', invertedRamp.charFor(100), "Incorrect inverted symbol");
    }

    @Test
    void testCharForNegativeBrightness() {
        assertThrows(IllegalArgumentException.class,
                () -> ramp.charFor(-1), "Negative brightness should be rejected");
    }

    @Test
    void testCharForBrightnessAboveMaximum() {
        assertThrows(IllegalArgumentException.class,
                () -> ramp.charFor(256), "Brightness above 255 should be rejected");
    }
}