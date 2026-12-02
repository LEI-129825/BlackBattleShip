package iscteiul.ista.blackbattleship.suite129873.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import iscteiul.ista.blackbattleship.suite129873.pages.GamePage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.visible;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Acceptance tests for user story US6 – See the board and the fleet (Selenide version).
 * Every test starts with a game against the robot already running, in a window 1400 px wide
 * (criterion CA6.1 needs at least 1280 px for the boards to be side by side).
 */
@Epic("BlackBattleship")
@Feature("US6 – See the board and the fleet")
class UserStory6SelenideTest extends BaseTest {

    /** Number of cells of the five ships: 5 + 4 + 3 + 3 + 2. */
    private static final int FLEET_CELLS = 17;

    private GamePage game;

    /** Starts a game against the robot and waits for both boards. */
    @BeforeEach
    void startGame() {
        game = homePage.startRobotGameAsGuest(NICKNAME);
        game.waitForGameScreen(Duration.ofSeconds(10));
        game.waitForBoards();
    }

    /** CA6.1 – Two boards side by side; mine has the title "Your boats". */
    @Test
    @Story("CA6.1")
    @DisplayName("CA6.1 – Two boards side by side, mine titled 'Your boats'")
    void ca6_1_boardsSideBySide() {
        assertEquals(2, game.boardCount(), "There must be two boards");
        game.yourBoatsTitle().shouldBe(visible);
        assertTrue(game.areBoardsSideBySide(), "The boards must be side by side");
    }

    /** CA6.2 – Each board has 10 rows and 10 columns (100 cells). */
    @Test
    @Story("CA6.2")
    @DisplayName("CA6.2 – Each board has 10 rows and 10 columns (100 cells)")
    void ca6_2_tenByTenBoards() {
        for (int board : new int[]{GamePage.MY_BOARD, GamePage.OPPONENT_BOARD}) {
            List<Integer> cellsPerRow = game.cellsPerRow(board);
            assertEquals(10, cellsPerRow.size(), "Board " + board + " must have 10 rows");
            assertTrue(cellsPerRow.stream().allMatch(cells -> cells == 10),
                    "Each row of board " + board + " must have 10 cells, but they have " + cellsPerRow);
            game.cells(board).shouldHave(size(100));
        }
    }

    /**
     * CA6.3 – I can see my 5 ships, which take 17 cells in total. Ships are counted by the groups
     * of cells that the site tells apart by CSS class.
     */
    @Test
    @Story("CA6.3")
    @DisplayName("CA6.3 – I see my 5 ships, taking 17 cells")
    void ca6_3_fiveShipsWithSeventeenCells() {
        game.shipCells(GamePage.MY_BOARD).shouldHave(size(FLEET_CELLS));

        Map<String, Integer> groups = game.shipGroups(GamePage.MY_BOARD);
        assertEquals(5, groups.size(), "There must be 5 ships, but the groups found are " + groups);
    }

    /** CA6.4 – No cell of the opponent's board shows ships. */
    @Test
    @Story("CA6.4")
    @DisplayName("CA6.4 – The opponent's board shows no ships")
    void ca6_4_opponentHasNoVisibleShips() {
        game.cells(GamePage.OPPONENT_BOARD).shouldHave(size(100));
        game.shipCells(GamePage.OPPONENT_BOARD).shouldHave(size(0));
    }
}
