package com.kw1jybo.chessplanner.ui;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.kw1jybo.chessplanner.chess.Fen;
import com.kw1jybo.chessplanner.chess.Position;

@Tag("unit")
class FenImportTest {
    private static final String START = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

    private static Position accepted(String text) {
        FenImport result = FenImport.read(text);
        assertThat(result).isInstanceOf(FenImport.Accepted.class);
        return ((FenImport.Accepted) result).position();
    }

    @ParameterizedTest
    @ValueSource(strings = {
        START,
        "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1",
        "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w Kq - 12 40",
        "4k3/8/8/8/8/8/8/4K3 w - - 0 1"
    })
    void aCopiedFenPastesBackAsTheSamePosition(String fen) {
        String copied = Fen.calculateFEN(Fen.parseFEN(fen));

        Position pasted = accepted(copied);

        assertThat(Fen.calculateFEN(pasted)).isEqualTo(fen);
    }

    @Test
    void surroundingWhitespaceFromTheClipboardIsIgnored() {
        assertThat(Fen.calculateFEN(accepted("  " + START + "\r\n"))).isEqualTo(START);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "rnbq1bnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
        "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQ1BNR w KQkq - 0 1",
        "8/8/8/8/8/8/8/8 w - - 0 1",
        "4k3/8/8/8/8/8/8/8 w - - 0 1",
        "4k3/8/8/8/8/8/8/3KK3 w - - 0 1",
        "k3k3/8/8/8/8/8/8/4K3 w - - 0 1"
    })
    void aPositionWithoutExactlyOneKingPerSideIsRefused(String fen) {
        assertThat(FenImport.read(fen))
                .isEqualTo(new FenImport.Rejected("A position needs exactly one king of each color."));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "",
        "   ",
        "hello",
        "rnbqkbnr/pppppppp/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
        "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR x KQkq - 0 1",
        "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 99999999999 1"
    })
    void textThatIsNotAFenIsRefused(String text) {
        assertThat(FenImport.read(text)).isEqualTo(new FenImport.Rejected("That is not a valid FEN."));
    }

    @Test
    void textOverTheLimitIsRefusedBeforeParsing() {
        String padded = START + " ".repeat(FenImport.MAX_LENGTH);

        assertThat(FenImport.read(padded)).isEqualTo(new FenImport.Rejected("That text is too long to be a FEN."));
    }

    @Test
    void aRefusalNeverRepeatsThePastedText() {
        FenImport result = FenImport.read("secret-text");

        assertThat(((FenImport.Rejected) result).message()).doesNotContain("secret");
    }
}
