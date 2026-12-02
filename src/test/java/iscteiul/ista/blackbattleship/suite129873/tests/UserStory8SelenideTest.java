package iscteiul.ista.blackbattleship.suite129873.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import iscteiul.ista.blackbattleship.suite129873.pages.GamePage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThanOrEqual;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Acceptance tests for user story US8 – Fire at the opponent (Selenide version).
 * Every test starts with a game against the robot already running and both boards drawn.
 */
@Epic("BlackBattleship")
@Feature("US8 – Fire at the opponent")
class UserStory8SelenideTest extends BaseTest {

    /** Cell used for the shots (row 4, column 5, the same as in the recorded scenario). */
    private static final int ROW = 4;
    private static final int COLUMN = 5;

    /** Time to wait for the site to react to a click that must have no effect. */
    private static final long NO_EFFECT_WAIT_MS = 2500;

    private GamePage game;

    /** Starts a game against the robot and waits for both boards. */
    @BeforeEach
    void startGame() {
        game = homePage.startRobotGameAsGuest(NICKNAME);
        game.waitForGameScreen(Duration.ofSeconds(10));
        game.waitForBoards();
    }

    /** CA8.1 – On my turn, firing at an opponent's cell registers the shot and marks the cell. */
    @Test
    @Story("CA8.1")
    @DisplayName("CA8.1 – Firing at an opponent's cell marks the cell")
    void ca8_1_shotMarksTheCell() {
        int before = game.shotMarkers(GamePage.OPPONENT_BOARD).size();

        game.fireAtOpponentCell(ROW, COLUMN);

        game.shotMarkers(GamePage.OPPONENT_BOARD)
                .shouldHave(sizeGreaterThanOrEqual(before + 1), Duration.ofSeconds(8));
        assertTrue(game.isCellMarked(GamePage.OPPONENT_BOARD, ROW, COLUMN),
                "The attacked cell must be marked as hit or miss. Cell HTML: "
                        + game.cellHtml(GamePage.OPPONENT_BOARD, ROW, COLUMN));
    }

    /** CA8.2 – Clicking again on a cell that was already attacked does not register a new shot. */
    @Test
    @Story("CA8.2")
    @DisplayName("CA8.2 – Clicking the same cell again does not fire again")
    void ca8_2_sameCellDoesNotFireAgain() {
        game.fireAtOpponentCell(ROW, COLUMN);
        game.shotMarkers(GamePage.OPPONENT_BOARD).shouldHave(sizeGreaterThanOrEqual(1), Duration.ofSeconds(8));
        int markersAfterFirstShot = game.shotMarkers(GamePage.OPPONENT_BOARD).size();

        // Give the robot time to play and wait for my turn, so the second click is not
        // ignored just because it is not my turn.
        game.waitMillis(2000);
        game.waitForMyTurn();
        game.fireAtOpponentCellQuickly(ROW, COLUMN);
        game.waitMillis(NO_EFFECT_WAIT_MS);

        assertEquals(markersAfterFirstShot, game.shotMarkers(GamePage.OPPONENT_BOARD).size(),
                "Clicking the same cell again must not register another shot");
    }

    /**
     * CA8.3 – When it is not my turn (the robot is playing), clicking a cell of the opponent's
     * board does not register a shot.
     * <p>
     * It depends on how fast the robot plays: the test fires until it catches a moment when the
     * "Attack your opponent!" prompt is gone and only then clicks. If that does not happen in
     * 6 attempts the test is skipped instead of failing.
     * </p>
     */
    @Test
    @Story("CA8.3")
    @DisplayName("CA8.3 – Outside my turn, clicking a cell does not fire")
    void ca8_3_notMyTurnDoesNotFire() {
        int[][] shots = {{1, 1}, {3, 3}, {5, 5}, {7, 7}, {9, 1}, {1, 9}};
        int[] target = {8, 2};
        boolean notMyTurnObserved = false;

        for (int[] shot : shots) {
            game.fireAtOpponentCellQuickly(shot[0], shot[1]);
            if (!game.isMyTurnNow()) {
                notMyTurnObserved = true;
                break;
            }
            game.waitMillis(1500);
        }
        assumeTrue(notMyTurnObserved,
                "Could not catch a moment when it is not my turn; test skipped");

        game.fireAtOpponentCellQuickly(target[0], target[1]);
        game.waitMillis(NO_EFFECT_WAIT_MS);

        assertFalse(game.isCellMarked(GamePage.OPPONENT_BOARD, target[0], target[1]),
                "Outside my turn the clicked cell must not be marked. Cell HTML: "
                        + game.cellHtml(GamePage.OPPONENT_BOARD, target[0], target[1]));
    }

    /** CA8.4 – Clicking a cell of my own board does not register any shot. */
    @Test
    @Story("CA8.4")
    @DisplayName("CA8.4 – Clicking my own board does not fire")
    void ca8_4_clickingMyOwnBoardDoesNotFire() {
        // The robot may play first: wait for my turn, so it stays quiet while the test runs.
        game.waitForMyTurn();
        int myMarkersBefore = game.shotMarkers(GamePage.MY_BOARD).size();
        int opponentMarkersBefore = game.shotMarkers(GamePage.OPPONENT_BOARD).size();

        game.clickMyCell(ROW, COLUMN);
        game.waitMillis(NO_EFFECT_WAIT_MS);

        assertEquals(myMarkersBefore, game.shotMarkers(GamePage.MY_BOARD).size(),
                "Clicking my board must not mark any cell. Cell HTML: "
                        + game.cellHtml(GamePage.MY_BOARD, ROW, COLUMN));
        assertEquals(opponentMarkersBefore, game.shotMarkers(GamePage.OPPONENT_BOARD).size(),
                "Clicking my board must not register shots on the opponent");
    }
}
