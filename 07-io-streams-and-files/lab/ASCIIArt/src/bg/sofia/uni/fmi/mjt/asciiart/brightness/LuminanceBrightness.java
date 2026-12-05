package bg.sofia.uni.fmi.mjt.asciiart.brightness;

import bg.sofia.uni.fmi.mjt.asciiart.util.RGBUtil;

public class LuminanceBrightness implements  BrightnessConverter {

    private static final double RED_WEIGHT = 0.299;
    private static final double GREEN_WEIGHT = 0.587;
    private static final double BLUE_WEIGHT = 0.114;

    private static final int MIN_BRIGHTNESS = 0;
    private static final int MAX_BRIGHTNESS = 255;

    @Override
    public int brightness(int rgb) {
        int red = RGBUtil.getRed(rgb);
        int green = RGBUtil.getGreen(rgb);
        int blue = RGBUtil.getBlue(rgb);

        double luminance = RED_WEIGHT * red + GREEN_WEIGHT * green + BLUE_WEIGHT * blue;

        int brightness = (int) Math.round(luminance);

        return Math.clamp(brightness, MIN_BRIGHTNESS, MAX_BRIGHTNESS);
    }
}
