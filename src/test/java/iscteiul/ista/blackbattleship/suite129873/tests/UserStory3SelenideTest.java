package iscteiul.ista.blackbattleship.suite129873.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import iscteiul.ista.blackbattleship.suite129873.pages.GamePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static com.codeborne.selenide.Condition.visible;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Acceptance tests for user story US3 – Play against the robot (Selenide version).
 * Each test is one acceptance criterion and starts in a clean browser.
 */
@Epic("BlackBattleship")
@Feature("US3 – Play against the robot")
class UserStory3SelenideTest extends BaseTest {

    /** CA3.1 – The "Play vs robot" button exists. */
    @Test
    @Story("CA3.1")
    @DisplayName("CA3.1 – The 'Play vs robot' button exists")
    void ca3_1_playVsRobotButtonExists() {
        homePage.playVsRobotButton().shouldBe(visible);
    }

    /** CA3.2 – After choosing a nickname, the game screen opens in under 10 s, at /en/r/&lt;code&gt;. */
    @Test
    @Story("CA3.2")
    @DisplayName("CA3.2 – The game screen opens in under 10 s, at /en/r/<code>")
    void ca3_2_gameScreenOpensQuickly() {
        GamePage game = homePage.startRobotGameAsGuest(NICKNAME);

        game.waitForGameScreen(Duration.ofSeconds(10));
        assertTrue(game.currentUrl().matches(".*/en/r/[^/?#]+.*"),
                "The address must look like /en/r/<code>, but it is " + game.currentUrl());
    }

    /**
     * CA3.3 – The top of the screen shows my nickname and the robot Paper Man, each with a clock
     * that starts at 03:00. As the clock of the player whose turn it is already running, a value
     * between 02:00 and 03:00 is accepted.
     */
    @Test
    @Story("CA3.3")
    @DisplayName("CA3.3 – Top bar with my nickname, Paper Man and clocks near 03:00")
    void ca3_3_topBarWithPlayersAndClocks() {
        GamePage game = homePage.startRobotGameAsGuest(NICKNAME);
        game.waitForGameScreen(Duration.ofSeconds(10));

        game.visibleText(NICKNAME).shouldBe(visible);
        game.robotName().shouldBe(visible);

        List<Integer> clocks = game.clockSeconds();
        assertTrue(clocks.size() >= 2, "There must be two clocks (one per player), but there are " + clocks.size());
        for (int seconds : clocks) {
            assertTrue(seconds >= 120 && seconds <= 180,
                    "The clock must be near 03:00, but it is at " + seconds + " seconds");
        }
    }

    /** CA3.4 – When the game starts and it is my turn, the opponent's board shows "Attack your opponent!". */
    @Test
    @Story("CA3.4")
    @DisplayName("CA3.4 – The opponent's board shows 'Attack your opponent!'")
    void ca3_4_attackPromptIsShown() {
        GamePage game = homePage.startRobotGameAsGuest(NICKNAME);
        game.waitForGameScreen(Duration.ofSeconds(10));

        game.attackPrompt().shouldBe(visible);
    }

    /** CA3.5 – "Abort game" exists before the first shot; after it, "Resign" exists. */
    @Test
    @Story("CA3.5")
    @DisplayName("CA3.5 – 'Abort game' before firing and 'Resign' after the first shot")
    void ca3_5_abortBeforeResignAfter() {
        GamePage game = homePage.startRobotGameAsGuest(NICKNAME);
        game.waitForGameScreen(Duration.ofSeconds(10));

        game.abortGameButton().shouldBe(visible);
        assertFalse(game.isResignButtonDisplayedNow(), "'Resign' must not exist before the first shot");
        game.attackPrompt().shouldBe(visible);

        game.fireAtOpponentCell(4, 4);

        game.resignButton().shouldBe(visible);
    }
}
