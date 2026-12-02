package iscteiul.ista.blackbattleship.suite129873.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import iscteiul.ista.blackbattleship.suite129873.pages.GamePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.visible;

/**
 * Acceptance tests for user story US1 – Play as a guest (Selenide version).
 * Each test is one acceptance criterion and starts in a clean browser, so the cookie
 * dialog and the nickname dialog always show up.
 */
@Epic("BlackBattleship")
@Feature("US1 – Play as a guest")
class UserStory1SelenideTest extends BaseTest {

    /** CA1.1 – Without being logged in, the three game modes are visible. */
    @Test
    @Story("CA1.1")
    @DisplayName("CA1.1 – The three game modes are visible without logging in")
    void ca1_1_gameModesAreVisible() {
        homePage.playWithFriendButton().shouldBe(visible);
        homePage.playVsRobotButton().shouldBe(visible);
        homePage.playOnlineButton().shouldBe(visible);
    }

    /** CA1.2 – Choosing a game mode only asks for a nickname: no registration or login form. */
    @Test
    @Story("CA1.2")
    @DisplayName("CA1.2 – Only a nickname is asked for, no registration or login")
    void ca1_2_onlyNicknameIsAsked() {
        homePage.clickPlayVsRobot();

        homePage.nicknameDialog().shouldBe(visible);
        homePage.visibleNicknameInputs().shouldHave(size(1));
        homePage.visibleLoginOrRegistrationFields().shouldHave(size(0));
    }

    /** CA1.3 – When the game starts as a guest, the nickname appears on the game screen. */
    @Test
    @Story("CA1.3")
    @DisplayName("CA1.3 – The nickname appears on the game screen")
    void ca1_3_nicknameAppearsInGame() {
        GamePage game = homePage.startRobotGameAsGuest(NICKNAME);

        game.waitForGameScreen(Duration.ofSeconds(10));
        game.visibleText(NICKNAME).shouldBe(visible);
    }
}
