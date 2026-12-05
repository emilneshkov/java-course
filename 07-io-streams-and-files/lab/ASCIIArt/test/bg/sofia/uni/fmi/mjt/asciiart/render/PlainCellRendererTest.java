package bg.sofia.uni.fmi.mjt.asciiart.render;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PlainCellRendererTest {

    private CellRenderer renderer;
    private StringBuilder output;

    @BeforeEach
    void setUp() {
        renderer = new PlainCellRenderer();
        output = new StringBuilder();
    }

    @Test
    void testAppendCell() {
        renderer.appendCell(output, '@', 0xFF0000);
        renderer.appendCell(output, '#', 0x00FF00);
        renderer.appendCell(output, '.', 0x0000FF);

        assertEquals("@#.", output.toString(), "Incorrect output");
    }

    @Test
    void testAppendCellNullOutput() {
        assertThrows(IllegalArgumentException.class,
                () -> renderer.appendCell(null, '@', 0x000000),
                "Null output should be rejected");
    }

    @Test
    void testEndRowDoesNotModifyOutput() {
        output.append("@#.");

        renderer.endRow(output);

        assertEquals("@#.", output.toString(), "Output should not change");
    }

    @Test
    void testEndRowNullOutput() {
        assertThrows(IllegalArgumentException.class,
                () -> renderer.endRow(null),
                "Null output should be rejected");
    }
}