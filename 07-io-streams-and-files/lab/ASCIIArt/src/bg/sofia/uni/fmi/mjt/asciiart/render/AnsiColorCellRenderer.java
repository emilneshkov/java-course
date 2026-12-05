package bg.sofia.uni.fmi.mjt.asciiart.render;

import bg.sofia.uni.fmi.mjt.asciiart.util.RGBUtil;

public class AnsiColorCellRenderer implements CellRenderer {

    private static final String COLOR_PREFIX = "\u001B[38;2;";
    private static final String RESET = "\u001B[0m";

    @Override
    public void appendCell(StringBuilder output, char symbol, int rgb) {
        if (output == null) {
            throw new IllegalArgumentException("Output cannot be null");
        }

        int red = RGBUtil.getRed(rgb);
        int green = RGBUtil.getGreen(rgb);
        int blue = RGBUtil.getBlue(rgb);

        output.append(COLOR_PREFIX)
                .append(red).append(';')
                .append(green).append(';')
                .append(blue).append('m')
                .append(symbol);
    }

    @Override
    public void endRow(StringBuilder output) {
        CellRenderer.super.endRow(output);

        output.append(RESET);
    }
}
