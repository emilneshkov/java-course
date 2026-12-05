package bg.sofia.uni.fmi.mjt.asciiart.render;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AnsiColorCellRendererTest {

    private CellRenderer renderer;
    private StringBuilder output;

    @BeforeEach
    void setUp() {
        renderer = new AnsiColorCellRenderer();
        output = new StringBuilder();
    }

    @Test
    void testAppendCell() {
        renderer.appendCell(output, '@', 0x6496C8);

        assertEquals("\u001B[38;2;100;150;200m@", output.toString(),
                "Incorrect colored symbol");
    }

    @Test
    void testAppendMultipleCells() {
        renderer.appendCell(output, '@', 0xFF0000);
        renderer.appendCell(output, '#', 0x00FF00);

        assertEquals("\u001B[38;2;255;0;0m@\u001B[38;2;0;255;0m#",
                output.toString(), "Incorrect colored output");
    }

    @Test
    void testAppendCellNullOutput() {
        assertThrows(IllegalArgumentException.class,
                () -> renderer.appendCell(null, '@', 0x000000),
                "Null output should be rejected");
    }

    @Test
    void testEndRow() {
        output.append("@");

        renderer.endRow(output);

        assertEquals("@\u001B[0m", output.toString(),
                "Incorrect row reset");
    }

    @Test
    void testEndRowNullOutput() {
        assertThrows(IllegalArgumentException.class,
                () -> renderer.endRow(null),
                "Null output should be rejected");
    }
}