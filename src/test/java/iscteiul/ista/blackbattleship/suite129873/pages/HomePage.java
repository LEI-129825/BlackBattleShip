package iscteiul.ista.blackbattleship.suite129873.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.ex.UIAssertionError;
import io.qameta.allure.Step;
import org.openqa.selenium.support.FindBy;

import java.time.Duration;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.page;
import static com.codeborne.selenide.Selenide.sleep;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;

/**
 * Page Object for the home page of the online Battleship game (papergames.io),
 * including the cookie consent banner and the "Who are you?" nickname dialog.
 * <p>
 * Elements are declared with {@link FindBy} and initialised by Selenide's Page Factory
 * ({@code Selenide.open(url, HomePage.class)} or {@code Selenide.page(HomePage.class)}).
 * Elements that the site duplicates in the DOM (some copies are hidden) are declared as
 * {@link ElementsCollection} and the first visible one is used.
 * </p>
 */
public class HomePage {

    /** Address of the game page. */
    public static final String URL = "https://papergames.io/en/battleship";

    /** Short pause between actions, so the execution looks like a person using the GUI. */
    private static final long HUMAN_PAUSE_MS = 700;

    @FindBy(css = "button.fc-cta-consent")
    private SelenideElement cookieConsentButton;

    @FindBy(xpath = "//button[contains(normalize-space(.), 'Play with a friend')]")
    private ElementsCollection playWithFriendButtons;

    @FindBy(xpath = "//button[contains(normalize-space(.), 'Play vs robot')]")
    private ElementsCollection playVsRobotButtons;

    @FindBy(xpath = "//button[contains(normalize-space(.), 'Play online')]")
    private ElementsCollection playOnlineButtons;

    @FindBy(css = "app-guest-registration-dialog")
    private ElementsCollection nicknameDialogs;

    @FindBy(css = "app-guest-registration-dialog input[type='text']")
    private ElementsCollection nicknameInputs;

    @FindBy(css = "app-guest-registration-dialog input[type='password'], "
            + "app-guest-registration-dialog input[type='email']")
    private ElementsCollection loginOrRegistrationFields;

    @FindBy(css = "app-guest-registration-dialog button[type='submit']")
    private ElementsCollection continueButtons;

    // ---------------------------------------------------------------------
    // Actions
    // ---------------------------------------------------------------------

    /**
     * Accepts the cookie consent dialog if it shows up.
     * If it does not appear within 10 seconds, the method just returns.
     */
    @Step("Accept the cookie consent dialog if it appears")
    public void acceptCookiesIfPresent() {
        try {
            cookieConsentButton.shouldBe(visible, Duration.ofSeconds(10)).click();
            pause();
        } catch (UIAssertionError e) {
            // The consent dialog was not shown; nothing to close.
        }
    }

    /**
     * Clicks "Play vs robot" and waits for the nickname dialog.
     * The first click is sometimes lost because the page is not ready yet,
     * so the click is repeated (up to 3 times) while the dialog does not open.
     */
    @Step("Click 'Play vs robot'")
    public void clickPlayVsRobot() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            firstVisible(playVsRobotButtons).click();
            try {
                firstVisible(nicknameInputs).shouldBe(visible, Duration.ofSeconds(6));
                return;
            } catch (UIAssertionError e) {
                // The dialog did not open; try again.
            }
        }
    }

    /**
     * Types the nickname in the "Nickname" field.
     *
     * @param nickname the nickname to type
     */
    @Step("Type the nickname {nickname}")
    public void typeNickname(String nickname) {
        firstVisible(nicknameInputs).shouldBe(visible).setValue(nickname);
        pause();
    }

    /** Clicks "Continue" in the nickname dialog. */
    @Step("Click 'Continue' in the nickname dialog")
    public void clickContinue() {
        firstVisible(continueButtons).click();
    }

    /**
     * Starts a game against the robot as a guest: picks the robot mode, types the nickname
     * and confirms.
     *
     * @param nickname the nickname to use
     * @return the game page object
     */
    @Step("Start a game against the robot as guest {nickname}")
    public GamePage startRobotGameAsGuest(String nickname) {
        clickPlayVsRobot();
        typeNickname(nickname);
        // The click on "Continue" is sometimes lost, like the one on "Play vs robot":
        // repeat it (up to 3 times) while the dialog is still open and the game did not start.
        for (int attempt = 1; attempt <= 3; attempt++) {
            if (!continueButtons.filter(visible).isEmpty()) {
                clickContinue();
            }
            try {
                webdriver().shouldHave(urlContaining("/en/r/"), Duration.ofSeconds(8));
                break;
            } catch (UIAssertionError e) {
                // The game did not start yet; try again.
            }
        }
        return page(GamePage.class);
    }

    // ---------------------------------------------------------------------
    // Elements (assertions are written by the tests, with Selenide conditions)
    // ---------------------------------------------------------------------

    /** @return the first visible "Play with a friend" button */
    public SelenideElement playWithFriendButton() {
        return firstVisible(playWithFriendButtons);
    }

    /** @return the first visible "Play vs robot" button */
    public SelenideElement playVsRobotButton() {
        return firstVisible(playVsRobotButtons);
    }

    /** @return the first visible "Play online" button */
    public SelenideElement playOnlineButton() {
        return firstVisible(playOnlineButtons);
    }

    /** @return the first visible "Who are you?" dialog */
    public SelenideElement nicknameDialog() {
        return firstVisible(nicknameDialogs);
    }

    /** @return the visible nickname input fields */
    public ElementsCollection visibleNicknameInputs() {
        return nicknameInputs.filter(visible);
    }

    /** @return the visible password or email fields of the dialog (login or registration forms) */
    public ElementsCollection visibleLoginOrRegistrationFields() {
        return loginOrRegistrationFields.filter(visible);
    }

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    /** Returns the first visible element of the collection (waits until there is one). */
    private static SelenideElement firstVisible(ElementsCollection elements) {
        return elements.filter(visible).first();
    }

    /** Short pause between actions. */
    private static void pause() {
        sleep(HUMAN_PAUSE_MS);
    }
}
