package bg.sofia.uni.fmi.mjt.asciiart.ramp;

public class DensityRamp implements CharacterRamp {

    private static final String RAMP = " .:-=+*#%@";
    private static final int MIN_BRIGHTNESS = 0;
    private static final int MAX_BRIGHTNESS = 255;

    private final boolean inverted;

    /**
     * Creates a ramp with the default mapping: a bright pixel maps to a light
     * character (a space), a dark pixel maps to a dense character ('@').
     */
    public DensityRamp() {
        this(false);
    }

    /**
     * Creates a ramp whose mapping may be inverted.
     *
     * @param inverted if true, the mapping is flipped: a bright pixel maps to a
     *                 dense character and a dark pixel maps to a light one.
     */
    public DensityRamp(boolean inverted) {
        this.inverted = inverted;
    }

    @Override
    public char charFor(int brightness) {
        if (brightness < MIN_BRIGHTNESS || brightness > MAX_BRIGHTNESS) {
            throw new IllegalArgumentException("Invalid brightness");
        }

        int value = inverted ? brightness : MAX_BRIGHTNESS - brightness;

        int index = (int) ((double) value / MAX_BRIGHTNESS * (RAMP.length() - 1));

        return RAMP.charAt(index);
    }
}