package com.kw1jybo.chessplanner.ui;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.kw1jybo.chessplanner.chess.Fen;
import com.kw1jybo.chessplanner.plan.PlanNode;

@Tag("unit")
class PlanFileTest {
    private static final String START = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
    private static final String HEADER = "ChessPlanner plan 2";
    private static final PlanLoad.Refused NOT_A_PLAN = new PlanLoad.Refused("That file is not a valid plan.");

    private static PlanNode rootOf(String fen) {
        return PlanNode.root(Fen.parseFEN(fen));
    }

    private static PlanNode child(PlanNode node, String name) {
        return node.children().stream()
                .filter(candidate -> candidate.name().equals(name))
                .findFirst()
                .orElseThrow();
    }

    private static PlanNode loaded(String text) {
        PlanLoad result = PlanFile.parse(text);
        assertThat(result).isInstanceOf(PlanLoad.Loaded.class);
        return ((PlanLoad.Loaded) result).root();
    }

    private static String planWith(String... prunes) {
        return HEADER + "\nfen " + START + "\n" + String.join("\n", prunes) + "\n";
    }

    @Test
    void anUntouchedPlanIsJustTheHeaderAndTheStart() {
        assertThat(PlanFile.format(rootOf(START))).isEqualTo(HEADER + "\nfen " + START + "\n");
    }

    @Test
    void aPrunedNodeIsNamedByItsMovesFromTheStartInCoordinateForm() {
        PlanNode root = rootOf(START);
        PlanNode e4 = child(root, "e4");
        child(e4, "e5").setPruned(true);

        assertThat(PlanFile.format(root)).isEqualTo(planWith("prune e2e4 e7e5"));
    }

    @Test
    void aPromotionNamesThePieceTheMoveBecomes() {
        PlanNode root = rootOf("4k3/P7/8/8/8/8/8/4K3 w - - 0 1");
        child(root, "a8=N").setPruned(true);

        assertThat(PlanFile.format(root)).contains("prune a7a8n\n");
    }

    @Test
    void savingDoesNotBuildNodesThatWereNeverOpened() {
        PlanNode root = rootOf(START);
        PlanNode e4 = child(root, "e4");
        e4.setPruned(true);

        PlanFile.format(root);

        assertThat(e4.builtChildren()).isEmpty();
        assertThat(child(root, "d4").builtChildren()).isEmpty();
    }

    @Test
    void whatWasPrunedComesBackAfterASaveAndLoad() {
        PlanNode root = rootOf(START);
        child(child(root, "e4"), "e5").setPruned(true);
        child(root, "d4").setPruned(true);
        child(child(root, "Nf3"), "d5").setPruned(true);

        PlanNode reloaded = loaded(PlanFile.format(root));

        assertThat(child(child(reloaded, "e4"), "e5").isPruned()).isTrue();
        assertThat(child(reloaded, "d4").isPruned()).isTrue();
        assertThat(child(child(reloaded, "Nf3"), "d5").isPruned()).isTrue();
        assertThat(child(reloaded, "c4").isPruned()).isFalse();
        assertThat(PlanFile.format(reloaded)).isEqualTo(PlanFile.format(root));
    }

    @Test
    void focusedMovesComeBackAfterASaveAndLoad() {
        PlanNode root = rootOf(START);
        child(child(root, "e4"), "e5").setFocused(true);
        child(root, "d4").setFocused(true);

        String saved = PlanFile.format(root);
        PlanNode reloaded = loaded(saved);

        assertThat(saved).contains("focus e2e4 e7e5\n", "focus d2d4\n");
        assertThat(child(child(reloaded, "e4"), "e5").isFocused()).isTrue();
        assertThat(child(reloaded, "d4").isFocused()).isTrue();
        assertThat(child(reloaded, "e4").isFocused()).isFalse();
    }

    @Test
    void aPlanSavedBeforeFocusExistedStillOpens() {
        PlanNode root = loaded("ChessPlanner plan 1\nfen " + START + "\nprune e2e4\n");

        assertThat(child(root, "e4").isPruned()).isTrue();
    }

    @Test
    void aLineUnderAPrunedNodeSurvivesSoRestoringItStillShowsIt() {
        PlanNode root = rootOf(START);
        PlanNode e4 = child(root, "e4");
        child(e4, "e5").setPruned(true);
        e4.setPruned(true);

        PlanNode reloaded = loaded(PlanFile.format(root));
        PlanNode reloadedE4 = child(reloaded, "e4");
        reloadedE4.setPruned(false);

        assertThat(reloadedE4.isPruned()).isFalse();
        assertThat(child(reloadedE4, "e5").isPruned()).isTrue();
    }

    @Test
    void aSavedFileOpensAsTheSamePlan(@TempDir Path dir) throws IOException {
        PlanNode root = rootOf("4k3/P7/8/8/8/8/8/4K3 w - - 0 1");
        child(root, "a8=Q+").setPruned(true);
        Path file = dir.resolve("plan.chessplan");

        PlanFile.save(file, root);
        PlanLoad result = PlanFile.load(file);

        assertThat(result).isInstanceOf(PlanLoad.Loaded.class);
        assertThat(PlanFile.format(((PlanLoad.Loaded) result).root())).isEqualTo(PlanFile.format(root));
        assertThat(dir).isDirectoryContaining(path -> path.equals(file)).isDirectoryNotContaining("glob:**.tmp");
    }

    @Test
    void savingReplacesAnExistingFile(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("plan.chessplan");
        Files.writeString(file, "old contents");

        PlanFile.save(file, rootOf(START));

        assertThat(file).hasContent(PlanFile.format(rootOf(START)));
    }

    @Test
    void windowsLineEndingsAndTrailingBlankLinesAreAccepted() {
        PlanNode root = loaded(planWith("prune e2e4").replace("\n", "\r\n") + "\r\n\r\n");

        assertThat(child(root, "e4").isPruned()).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "",
        "hello",
        "ChessPlanner plan 3\nfen " + START + "\n",
        "ChessPlanner plan 1\nfen " + START + "\nfocus e2e4\n",
        "ChessPlanner plan 2\nfen " + START + "\nfocus e2e5\n",
        "ChessPlanner plan 2\nfen " + START + "\nfocus\n",
        "ChessPlanner plan 2\nfen " + START + "\nprune e2e4\nfocus e2e4\n",
        "ChessPlanner plan 2\nfen " + START + "\nprune e2e4\nfocus e2e4 e7e5\n",
        "ChessPlanner plan 1\n",
        "ChessPlanner plan 1\nprune e2e4\n",
        "ChessPlanner plan 1\nfen not-a-fen\n",
        "ChessPlanner plan 1\nfen 4k3/8/8/8/8/8/8/8 w - - 0 1\n",
        "ChessPlanner plan 1\nfen " + START + "\nunknown e2e4\n",
        "ChessPlanner plan 1\nfen " + START + "\nprune\n",
        "ChessPlanner plan 1\nfen " + START + "\nprune e2e5\n",
        "ChessPlanner plan 1\nfen " + START + "\nprune e2e4 e2e4\n",
        "ChessPlanner plan 1\nfen " + START + "\nprune not-a-move\n",
        "ChessPlanner plan 1\nfen " + START + "\nprune e2e4 e7e5 zzzz\n"
    })
    void aFileThatIsNotAValidPlanIsRefused(String text) {
        assertThat(PlanFile.parse(text)).isEqualTo(NOT_A_PLAN);
    }

    @Test
    void aPrunedNodeAndAPrunedNodeBelowItCanBothBeListed() {
        PlanNode root = loaded(planWith("prune e2e4", "prune e2e4 e7e5"));

        assertThat(child(root, "e4").isPruned()).isTrue();
    }

    @Test
    void aFileOverTheSizeLimitIsRefusedBeforeParsing() {
        String padded = planWith() + " ".repeat(PlanFile.MAX_CHARS);

        assertThat(PlanFile.parse(padded)).isEqualTo(NOT_A_PLAN);
    }

    @Test
    void aPathLongerThanAnyRealGameIsRefused() {
        String longPath = String.join(" ", Collections.nCopies(1_001, "g1f3"));

        assertThat(PlanFile.parse(planWith("prune " + longPath))).isEqualTo(NOT_A_PLAN);
    }

    @Test
    void aRefusalNeverRepeatsTheFile() {
        PlanLoad result = PlanFile.parse("secret-text");

        assertThat(((PlanLoad.Refused) result).message()).doesNotContain("secret");
    }

    @Test
    void aFileThatIsNotTextIsRefused(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("plan.chessplan");
        Files.write(file, new byte[] { (byte) 0xC3, (byte) 0x28, (byte) 0xFF });

        assertThat(PlanFile.load(file)).isEqualTo(NOT_A_PLAN);
    }

    @Test
    void aFileThatIsMissingIsRefusedWithoutItsPath(@TempDir Path dir) {
        PlanLoad result = PlanFile.load(dir.resolve("missing.chessplan"));

        assertThat(result).isEqualTo(new PlanLoad.Refused("That file could not be opened."));
    }

    @Test
    void aFileFarOverTheSizeLimitIsRefusedWithoutReadingIt(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("big.chessplan");
        Files.write(file, new byte[PlanFile.MAX_CHARS * 4 + 1]);

        assertThat(PlanFile.load(file)).isEqualTo(NOT_A_PLAN);
    }
}
