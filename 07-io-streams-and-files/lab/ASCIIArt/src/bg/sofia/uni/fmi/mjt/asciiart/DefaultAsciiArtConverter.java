package bg.sofia.uni.fmi.mjt.asciiart;

import bg.sofia.uni.fmi.mjt.asciiart.brightness.BrightnessConverter;
import bg.sofia.uni.fmi.mjt.asciiart.cell.Cell;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.CharacterRamp;
import bg.sofia.uni.fmi.mjt.asciiart.render.CellRenderer;
import bg.sofia.uni.fmi.mjt.asciiart.util.RGBUtil;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class DefaultAsciiArtConverter implements AsciiArtConverter {

    private static final int ASPECT_CORRECTION = 2;
    private static final int MAX_BRIGHTNESS = 255;

    private final BrightnessConverter brightnessConverter;
    private final CharacterRamp ramp;
    private final CellRenderer renderer;

    /**
     * @throws IllegalArgumentException if brightnessConverter, ramp, or renderer is null
     */
    public DefaultAsciiArtConverter(BrightnessConverter brightnessConverter,
                                    CharacterRamp ramp,
                                    CellRenderer renderer) {
        if (brightnessConverter == null || ramp == null || renderer == null) {
            throw new IllegalArgumentException("Arguments cannot be null");
        }

        this.brightnessConverter = brightnessConverter;
        this.ramp = ramp;
        this.renderer = renderer;
    }

    @Override
    public String convert(BufferedImage image, int outputWidth) {
        validateArguments(image, outputWidth);

        int cellWidth = image.getWidth() / outputWidth;
        int cellHeight = cellWidth * ASPECT_CORRECTION;

        int cols = image.getWidth() / cellWidth;
        int rows = image.getHeight() / cellHeight;

        List<Cell> cells = extractCells(image, cellWidth, cellHeight, rows, cols);

        List<Cell> stretchedCells = stretchContrast(cells);

        return render(stretchedCells, cols);
    }

    private void validateArguments(BufferedImage image, int outputWidth) {
        if (image == null) {
            throw new IllegalArgumentException("Image cannot be null");
        }

        if (outputWidth <= 0 || outputWidth > image.getWidth()) {
            throw new IllegalArgumentException("Invalid output width");
        }
    }

    private int calculateAverageRgb(BufferedImage image, int startX, int startY, int cellWidth, int cellHeight) {
        long redSum = 0;
        long greenSum = 0;
        long blueSum = 0;

        for (int y = startY; y < startY + cellHeight; y++) {
            for (int x = startX; x < startX + cellWidth; x++) {
                int rgb = image.getRGB(x, y);

                redSum += RGBUtil.getRed(rgb);
                greenSum += RGBUtil.getGreen(rgb);
                blueSum += RGBUtil.getBlue(rgb);
            }
        }

        long pixelCount = (long) cellWidth * cellHeight;

        int averageRed = (int) (redSum / pixelCount);
        int averageGreen = (int) (greenSum / pixelCount);
        int averageBlue = (int) (blueSum / pixelCount);

        return RGBUtil.packRgb(averageRed, averageGreen, averageBlue);
    }

    private List<Cell> extractCells(BufferedImage image, int cellWidth, int cellHeight, int rows, int cols) {
        List<Cell> cells = new ArrayList<>(rows * cols);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                cells.add(Cell.fromImage(
                        image,
                        col * cellWidth,
                        row * cellHeight,
                        cellWidth,
                        cellHeight,
                        brightnessConverter
                ));
            }
        }

        return cells;
    }

    private List<Cell> stretchContrast(List<Cell> cells) {
        if (cells.isEmpty()) {
            return cells;
        }

        int min = MAX_BRIGHTNESS;
        int max = 0;

        for (Cell cell : cells) {
            min = Math.min(min, cell.brightness());
            max = Math.max(max, cell.brightness());
        }

        if (min == max) {
            return cells;
        }

        List<Cell> stretchedCells = new ArrayList<>(cells.size());

        for (Cell cell : cells) {
            int stretched = (cell.brightness() - min) * MAX_BRIGHTNESS / (max - min);

            stretchedCells.add(cell.withBrightness(stretched));
        }

        return stretchedCells;
    }

    private String render(List<Cell> cells, int cols) {
        StringBuilder output = new StringBuilder();
        int currentCol = 0;

        for (int i = 0; i < cells.size(); i++) {
            Cell cell = cells.get(i);

            char symbol = ramp.charFor(cell.brightness());
            renderer.appendCell(output, symbol, cell.rgb());

            currentCol++;

            if (currentCol == cols) {
                renderer.endRow(output);
                currentCol = 0;

                if (i < cells.size() - 1) {
                    output.append('\n');
                }
            }
        }

        return output.toString();
    }
}