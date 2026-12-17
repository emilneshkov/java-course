package bg.sofia.uni.fmi.mjt.boardgames.io;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BoardGameLoaderTest {

    private static final String HEADER =
            "ID;Name;Year Published;Min Players;Max Players;Play Time;"
                    + "Min Age;Users Rated;Rating Average;BGG Rank;"
                    + "Complexity Average;Owned Users;Mechanics;Domains";

    private static final String FIRST_GAME =
            "1;Catan;1995;3;4;90;10;1000;7,5;100;2,3;5000;Dice;Strategy";

    private static final String SECOND_GAME =
            "2;Dixit;2008;3;6;30;8;2000;8,0;50;1,5;3000;Cards;Family";

    @Test
    void testLoadPreservesOrder() throws IOException {
        StringReader reader = new StringReader(
                HEADER + "\n" + FIRST_GAME + "\n" + SECOND_GAME
        );

        List<BoardGame> result = BoardGameLoader.load(reader);

        assertEquals(
                List.of(BoardGame.of(FIRST_GAME), BoardGame.of(SECOND_GAME)),
                result
        );
    }

    @Test
    void testLoadSkipsBlankLines() throws IOException {
        StringReader reader = new StringReader(
                HEADER + "\n\n" + FIRST_GAME + "\n   \n" + SECOND_GAME
        );

        assertEquals(2, BoardGameLoader.load(reader).size());
    }

    @Test
    void testLoadSkipsInvalidLines() throws IOException {
        StringReader reader = new StringReader(
                HEADER + "\n" + FIRST_GAME + "\ninvalid\n" + SECOND_GAME
        );

        assertEquals(
                List.of(BoardGame.of(FIRST_GAME), BoardGame.of(SECOND_GAME)),
                BoardGameLoader.load(reader)
        );
    }

    @Test
    void testLoadWithEmptyInput() throws IOException {
        assertTrue(BoardGameLoader.load(new StringReader("")).isEmpty());
    }

    @Test
    void testLoadWithHeaderOnly() throws IOException {
        assertTrue(
                BoardGameLoader.load(new StringReader(HEADER)).isEmpty()
        );
    }

    @Test
    void testLoadWithOnlyInvalidGames() throws IOException {
        StringReader reader = new StringReader(
                HEADER + "\ninvalid\n1;Catan"
        );

        assertTrue(BoardGameLoader.load(reader).isEmpty());
    }

    @Test
    void testLoadWithNullReader() {
        assertThrows(IllegalArgumentException.class,
                () -> BoardGameLoader.load(null));
    }

    @Test
    void testLoadDoesNotCloseReader() throws IOException {
        StringReader reader = new StringReader(
                HEADER + "\n" + FIRST_GAME
        );

        BoardGameLoader.load(reader);

        assertDoesNotThrow(() -> reader.read());
    }

    @Test
    void testLoadPropagatesIOException() {
        Reader reader = new Reader() {

            @Override
            public int read(char[] buffer, int offset, int length)
                    throws IOException {
                throw new IOException("Read failed");
            }

            @Override
            public void close() {
            }
        };

        assertThrows(IOException.class,
                () -> BoardGameLoader.load(reader));
    }
}