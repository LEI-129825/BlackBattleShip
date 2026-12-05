package iscteiul.ista.blackbattleship.suite129862.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.ex.UIAssertionError;
import io.qameta.allure.Step;
import org.openqa.selenium.support.FindBy;

import java.time.Duration;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.executeJavaScript;
import static com.codeborne.selenide.Selenide.page;
import static com.codeborne.selenide.Selenide.sleep;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;

/**
 * Page Object da página inicial do Battleship (papergames.io),
 * incluindo o diálogo de cookies e o modal de registo de convidado.
 */
public class HomePage {

    public static final String URL = "https://papergames.io/en/battleship";
    private static final long HUMAN_PAUSE_MS = 500;

    @FindBy(css = "button.fc-cta-consent, .fc-consent-root button.fc-primary-button, button[aria-label='Consent']")
    private ElementsCollection cookieConsentButtons;

    @FindBy(xpath = "//button[contains(normalize-space(.), 'Play vs robot')]")
    private ElementsCollection playVsRobotButtons;

    @FindBy(css = "app-guest-registration-dialog input[type='text'], input[type='text']")
    private ElementsCollection nicknameInputs;

    @FindBy(css = "app-guest-registration-dialog button[type='submit']")
    private ElementsCollection continueButtons;

    @FindBy(xpath = "//button[contains(normalize-space(.), 'Continue')]")
    private ElementsCollection continueFallbackButtons;

    @Step("Aceitar o diálogo de consentimento de cookies caso esteja visível")
    public void acceptCookiesIfPresent() {
        try {
            firstVisible(cookieConsentButtons).shouldBe(visible, Duration.ofSeconds(4)).click();
            sleep(HUMAN_PAUSE_MS);
        } catch (UIAssertionError ignored) {
            // O banner de cookies pode não surgir em todas as execuções
        }
    }

    public void dismissCookiesIfPresent() {
        for (SelenideElement btn : cookieConsentButtons) {
            try {
                if (btn.isDisplayed()) {
                    btn.click();
                    sleep(200);
                }
            } catch (Exception ignored) {
                // Ignora se o banner fechar durante a verificação
            }
        }
    }

    @Step("Clicar em 'Play vs robot'")
    public void clickPlayVsRobot() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            if (isInGameRoom() || hasVisibleNicknameInput()) {
                return;
            }
            dismissCookiesIfPresent();
            firstVisible(playVsRobotButtons).shouldBe(visible).click();
            try {
                sleep(600);
                if (isInGameRoom() || hasVisibleNicknameInput()) {
                    return;
                }
                firstVisible(nicknameInputs).shouldBe(visible, Duration.ofSeconds(5));
                return;
            } catch (UIAssertionError ignored) {
                // O primeiro clique pode perder-se durante a hidratação da página
            }
        }
    }

    @Step("Inserir o nickname {nickname}")
    public void typeNickname(String nickname) {
        SelenideElement input = firstVisible(nicknameInputs).shouldBe(visible);
        sleep(250);
        input.setValue(nickname);
        if (!nickname.equals(input.getValue())) {
            executeJavaScript(
                    "const el = arguments[0];"
                            + "Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set.call(el, arguments[1]);"
                            + "el.dispatchEvent(new Event('input', { bubbles: true }));"
                            + "el.dispatchEvent(new Event('change', { bubbles: true }));",
                    input, nickname);
        }
        sleep(HUMAN_PAUSE_MS);
    }

    @Step("Clicar em 'Continue' no diálogo de nickname")
    public void clickContinue() {
        ElementsCollection buttons = !continueButtons.filter(visible).isEmpty()
                ? continueButtons
                : continueFallbackButtons;
        firstVisible(buttons).shouldBe(visible).click();
    }

    @Step("Iniciar partida contra o robot como convidado ({nickname})")
    public GamePage startRobotGameAsGuest(String nickname) {
        clickPlayVsRobot();
        if (!isInGameRoom()) {
            dismissCookiesIfPresent();
            typeNickname(nickname);
            for (int attempt = 1; attempt <= 3; attempt++) {
                if (isInGameRoom()) {
                    break;
                }
                dismissCookiesIfPresent();
                if (!continueButtons.filter(visible).isEmpty()
                        || !continueFallbackButtons.filter(visible).isEmpty()) {
                    clickContinue();
                }
                try {
                    webdriver().shouldHave(urlContaining("/en/r/"), Duration.ofSeconds(6));
                    break;
                } catch (UIAssertionError ignored) {
                    // Repete o clique caso a transição ainda não tenha ocorrido
                }
            }
        }
        webdriver().shouldHave(urlContaining("/en/r/"), Duration.ofSeconds(35));
        return page(GamePage.class);
    }

    public RulesAndFaqPage getRulesAndFaqPage() {
        return page(RulesAndFaqPage.class);
    }

    private boolean isInGameRoom() {
        String currentUrl = webdriver().object().getCurrentUrl();
        return currentUrl != null && currentUrl.contains("/en/r/");
    }

    private boolean hasVisibleNicknameInput() {
        return !nicknameInputs.filter(visible).isEmpty();
    }

    private static SelenideElement firstVisible(ElementsCollection elements) {
        return elements.filter(visible).first();
    }
}