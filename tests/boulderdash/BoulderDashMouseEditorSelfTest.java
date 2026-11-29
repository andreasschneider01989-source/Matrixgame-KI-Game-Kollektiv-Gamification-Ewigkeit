package matrixgame.boulderdash;

import java.util.List;

public final class BoulderDashMouseEditorSelfTest {
    private static final List<String> ROWS = List.of(
        "##########",
        "#P......E#",
        "#........#",
        "#..G.....#",
        "#........#",
        "#........#",
        "#........#",
        "##########"
    );

    public static void main(String[] args) {
        MatrixgameBoulderDash.GameModel model =
                new MatrixgameBoulderDash.GameModel(MatrixgameBoulderDash.GameConfig.defaultConfig());
        model.applyLevel(new LevelDefinition(1, 10, 8, 99L, 1, ROWS));
        LevelEditorPanel editor = new LevelEditorPanel(model, () -> { });

        check(!editor.isUndoButtonEnabled() && !editor.isRedoButtonEnabled(),
                "history buttons disabled initially");

        editor.selectTool("Spielerstart");
        check(editor.paintCell(2, 1), "move player start");
        check(editor.buildDefinition().rows().get(1).charAt(1) == '.', "old player start cleared");
        check(editor.buildDefinition().rows().get(1).charAt(2) == 'P', "new player start written");
        check(editor.canUndo() && editor.isUndoButtonEnabled(), "player move is undoable");
        check(editor.undo(), "undo player move");
        check(editor.buildDefinition().rows().get(1).charAt(1) == 'P', "undo restores old player position");
        check(!editor.canUndo() && editor.canRedo(), "undo updates history state");
        check(!editor.isUndoButtonEnabled() && editor.isRedoButtonEnabled(),
                "undo/redo buttons reflect available actions");
        check(editor.redo(), "redo player move");
        check(editor.buildDefinition().rows().get(1).charAt(2) == 'P', "redo restores new player position");

        editor.selectTool("Ausgang");
        check(editor.paintCell(8, 6), "move exit");
        check(editor.buildDefinition().rows().get(1).charAt(8) == '.', "old exit cleared");
        check(editor.buildDefinition().rows().get(6).charAt(8) == 'E', "new exit written");
        check(editor.undo(), "undo exit move");
        check(editor.buildDefinition().rows().get(1).charAt(8) == 'E', "undo restores old exit");
        check(editor.redo(), "redo exit move");
        check(editor.buildDefinition().rows().get(6).charAt(8) == 'E', "redo restores new exit");

        editor.selectTool("Edelstein");
        check(editor.paintCell(4, 4), "paint gem");
        check(editor.countGems() == 2, "gem counter follows draft");
        check(editor.undo(), "undo gem paint");
        check(editor.countGems() == 1, "undo restores gem count");
        check(editor.redo(), "redo gem paint");
        check(editor.countGems() == 2, "redo restores gem count");
        check(editor.validateDraft(), "valid draft accepted");
        check(editor.applyDraft(), "valid draft applied");
        check(model.width == 10 && model.height == 8, "model dimensions preserved");
        check((int) model.player.x == 2 && (int) model.player.y == 1, "model player updated");
        check(model.map[4][4] == MatrixgameBoulderDash.Tile.GEM, "new gem applied");
        check(!editor.canUndo() && !editor.canRedo(), "successful apply resets draft history");
        check(!editor.isUndoButtonEnabled() && !editor.isRedoButtonEnabled(),
                "successful apply disables history buttons");

        editor.selectTool("Fels");
        check(!editor.paintCell(0, 3), "boundary is immutable");
        check(editor.paintCell(5, 5), "interior rock paint");
        editor.selectTool("Leer");
        check(!editor.paintCell(2, 1), "player marker cannot be erased");
        check(editor.validateDraft(), "draft remains valid after safe edits");

        editor.selectTool("Fels");
        for (int x = 1; x < 9; x++) {
            if (x == 5) continue; // already occupied by the earlier rock-paint check
            check(editor.paintCell(x, 5), "build blocking rock barrier at x=" + x);
        }
        check(!editor.validateDraft(), "unreachable exit rejected");
        check(model.map[5][8] != MatrixgameBoulderDash.Tile.ROCK,
                "invalid draft never mutates runtime model");

        LevelEditorPanel strokeEditor = new LevelEditorPanel(model, () -> { });
        strokeEditor.selectTool("Fels");
        strokeEditor.beginStroke();
        check(strokeEditor.paintCell(2, 2), "first cell in brush stroke");
        check(strokeEditor.paintCell(3, 2), "second cell in brush stroke");
        check(!strokeEditor.canUndo(), "uncommitted stroke is not yet a history entry");
        strokeEditor.endStroke();
        check(strokeEditor.canUndo() && strokeEditor.isUndoButtonEnabled(),
                "completed stroke creates one undo entry");
        check(strokeEditor.undo(), "undo complete brush stroke");
        check(strokeEditor.buildDefinition().rows().get(2).charAt(2) == '.',
                "stroke undo restores first cell");
        check(strokeEditor.buildDefinition().rows().get(2).charAt(3) == '.',
                "stroke undo restores second cell");
        check(strokeEditor.redo(), "redo complete brush stroke");
        check(strokeEditor.buildDefinition().rows().get(2).charAt(2) == 'R'
                        && strokeEditor.buildDefinition().rows().get(2).charAt(3) == 'R',
                "stroke redo restores both cells");

        check(strokeEditor.undo(), "prepare cancellation with an existing redo step");
        strokeEditor.beginStroke();
        check(strokeEditor.paintCell(5, 2), "paint temporary cell before cancel");
        strokeEditor.cancelStroke();
        check(strokeEditor.buildDefinition().rows().get(2).charAt(5) == '.',
                "cancel restores pre-stroke draft");
        check(!strokeEditor.canUndo() && strokeEditor.canRedo(),
                "cancel does not add a history step or erase prior redo history");

        LevelEditorPanel noOpEditor = new LevelEditorPanel(model, () -> { });
        noOpEditor.selectTool("Leer");
        noOpEditor.beginStroke();
        check(!noOpEditor.paintCell(2, 2), "painting existing empty tile is a no-op");
        noOpEditor.endStroke();
        check(!noOpEditor.canUndo() && !noOpEditor.canRedo(),
                "no-op stroke does not create history");

        LevelEditorPanel fillEditor = new LevelEditorPanel(model, () -> { });
        List<String> beforeFill = fillEditor.buildDefinition().rows();
        fillEditor.selectTool("Erde");
        List<java.awt.Point> preview = fillEditor.previewFillRegion(2, 2);
        check(preview.size() > 1, "connected-region fill preview identifies multiple cells");
        check(preview.stream().allMatch(p -> beforeFill.get(p.y).charAt(p.x) == '.'),
                "fill preview contains only the connected source tile");
        check(fillEditor.fillRegionAt(2, 2), "fill connected empty region");
        List<String> afterFill = fillEditor.buildDefinition().rows();
        check(!afterFill.equals(beforeFill), "fill changes the draft");
        check(fillEditor.canUndo(), "bulk fill creates one undo transaction");
        check(fillEditor.undo(), "undo complete region fill");
        check(fillEditor.buildDefinition().rows().equals(beforeFill),
                "one undo restores the entire pre-fill grid");
        check(fillEditor.redo(), "redo complete region fill");
        check(fillEditor.buildDefinition().rows().equals(afterFill),
                "one redo restores the entire filled grid");
        check(afterFill.get(0).equals(beforeFill.get(0)), "fill never changes immutable boundary");
        check(afterFill.get(1).contains("P") && afterFill.get(6).contains("E"),
                "fill preserves unique player and exit markers");

        MatrixgameBoulderDash.GameModel gemModel =
                new MatrixgameBoulderDash.GameModel(MatrixgameBoulderDash.GameConfig.defaultConfig());
        gemModel.applyLevel(new LevelDefinition(1, 10, 8, 42L, 1, ROWS));
        LevelEditorPanel gemFillEditor = new LevelEditorPanel(gemModel, () -> { });
        gemFillEditor.selectTool("Erde");
        check(gemFillEditor.countGems() == 1, "gem fill starts with one gem");
        check(gemFillEditor.fillRegionAt(3, 3), "fill connected gem region");
        check(gemFillEditor.countGems() == 0 && gemFillEditor.buildDefinition().requiredGems() == 0,
                "bulk gem removal clamps gem target once to remaining gems");
        check(gemFillEditor.undo(), "undo gem region fill");
        check(gemFillEditor.countGems() == 1 && gemFillEditor.buildDefinition().requiredGems() == 1,
                "undo restores gem and target");

        LevelEditorPanel noOpFillEditor = new LevelEditorPanel(model, () -> { });
        noOpFillEditor.selectTool("Leer");
        check(noOpFillEditor.previewFillRegion(2, 2).isEmpty(), "same-tile fill preview is empty");
        check(!noOpFillEditor.fillRegionAt(2, 2), "same-tile fill is a no-op");
        noOpFillEditor.selectTool("Spielerstart");
        check(noOpFillEditor.previewFillRegion(2, 2).isEmpty(), "marker tools cannot be used for region fill");
        check(!noOpFillEditor.fillRegionAt(0, 0), "boundary cannot be region-filled");
        check(!noOpFillEditor.canUndo(), "no-op fill creates no history entry");

        LevelEditorPanel rectangleEditor = new LevelEditorPanel(model, () -> { });
        check(rectangleEditor.selectRectangle(4, 4, 2, 2), "rectangle selection normalizes drag direction");
        check(rectangleEditor.copySelection(), "copy selected rectangle");
        List<String> beforePaste = rectangleEditor.buildDefinition().rows();
        check(rectangleEditor.pasteClipboardAt(5, 2), "paste copied rectangle into interior");
        List<String> afterPaste = rectangleEditor.buildDefinition().rows();
        check(!afterPaste.equals(beforePaste), "paste changes draft");
        check(rectangleEditor.undo(), "undo pasted rectangle in one step");
        check(rectangleEditor.buildDefinition().rows().equals(beforePaste),
                "one undo restores full pre-paste draft");
        check(rectangleEditor.redo(), "redo pasted rectangle");
        check(rectangleEditor.buildDefinition().rows().equals(afterPaste),
                "one redo restores full pasted rectangle");
        check(!rectangleEditor.pasteClipboardAt(0, 0), "paste cannot overwrite immutable boundary");
        check(rectangleEditor.selectRectangle(1, 1, 2, 1), "select marker-containing rectangle");
        check(!rectangleEditor.copySelection(), "copy rejects unique player marker");
        check(rectangleEditor.selectRectangle(3, 3, 4, 4), "select move source rectangle");
        check(!rectangleEditor.pasteClipboardAt(2, 1),
                "paste cannot overwrite the unique player marker");
        List<String> beforeMove = rectangleEditor.buildDefinition().rows();
        check(rectangleEditor.moveSelectionTo(5, 4), "move selected rectangle");
        List<String> afterMove = rectangleEditor.buildDefinition().rows();
        check(!afterMove.equals(beforeMove), "move changes draft");
        check(rectangleEditor.undo(), "undo move in one step");
        check(rectangleEditor.buildDefinition().rows().equals(beforeMove),
                "one undo restores both source and destination");
        check(rectangleEditor.redo(), "redo rectangle move");
        check(rectangleEditor.buildDefinition().rows().equals(afterMove),
                "one redo reapplies rectangle move");
        check(afterMove.stream().mapToInt(row -> (int) row.chars().filter(ch -> ch == 'P').count()).sum() == 1
                        && afterMove.stream().mapToInt(row -> (int) row.chars().filter(ch -> ch == 'E').count()).sum() == 1,
                "rectangle operations preserve exactly one player and one exit marker");
        check(rectangleEditor.moveSelectionTo(6, 3), "move supports overlapping source and destination rectangles");
        List<String> afterOverlap = rectangleEditor.buildDefinition().rows();
        check(rectangleEditor.undo(), "undo overlapping move in one step");
        check(rectangleEditor.buildDefinition().rows().equals(afterMove),
                "undo restores the complete pre-overlap grid");
        check(rectangleEditor.redo(), "redo overlapping move");
        check(rectangleEditor.buildDefinition().rows().equals(afterOverlap),
                "redo reapplies overlapping move");

        LevelEditorPanel historyEditor = new LevelEditorPanel(model, () -> { });
        for (int i = 0; i < 105; i++) {
            historyEditor.selectTool((i % 2 == 0) ? "Fels" : "Leer");
            check(historyEditor.paintCell(6, 6), "history stress edit " + i);
        }
        int undoCount = 0;
        while (historyEditor.undo()) undoCount++;
        check(undoCount == 100, "history is capped at 100 snapshots");
        check(!historyEditor.canUndo(), "oldest history beyond cap is discarded");
        check(historyEditor.canRedo(), "undo populates redo history");
        historyEditor.selectTool("Fels");
        check(historyEditor.paintCell(7, 6), "new edit after undo");
        check(!historyEditor.canRedo(), "new edit clears redo history");
        check(!historyEditor.isRedoButtonEnabled(), "redo button disabled after new edit");

        System.out.println("BoulderDash mouse editor self-tests completed successfully.");
    }

    private static void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
    }
}