package iscteiul.ista.blackbattleship.suite129862.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.support.FindBy;

import java.util.Locale;

import static com.codeborne.selenide.Condition.visible;

/**
 * Page Object das secções informativas da página inicial do Battleship:
 * Regras do jogo (US17) e Perguntas Frequentes (US18).
 */
public class RulesAndFaqPage {

    @FindBy(xpath = "//*[self::h1 or self::h2 or self::h3][contains(translate(normalize-space(.), " +
            "'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'rules of battleship game online')]")
    private SelenideElement rulesHeading;

    @FindBy(xpath = "//*[self::h2 or self::h3 or self::h4][contains(translate(normalize-space(.), " +
            "'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'gifts')]")
    private ElementsCollection giftsHeadings;

    @FindBy(xpath = "//*[self::h2 or self::h3 or self::h4][contains(translate(normalize-space(.), " +
            "'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'weapons')]")
    private ElementsCollection weaponsHeadings;

    @FindBy(xpath = "//*[self::h1 or self::h2 or self::h3][contains(translate(normalize-space(.), " +
            "'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'frequently asked questions')]")
    private SelenideElement faqHeading;

    // ---------------------------------------------------------------------
    // Métodos da US17 (Regras do jogo)
    // ---------------------------------------------------------------------

    @Step("Verificar se a secção 'Rules of Battleship game online' está visível")
    public boolean isRulesSectionDisplayed() {
        rulesHeading.shouldBe(visible).scrollIntoView("{block: 'center'}");
        return rulesHeading.isDisplayed();
    }

    public String getRulesSectionTextLowerCase() {
        rulesHeading.shouldBe(visible);
        SelenideElement container = rulesHeading.$x("./ancestor::*[self::section or self::div][1]");
        return container.getText().toLowerCase(Locale.ROOT);
    }

    public boolean hasGridAndFleetRules() {
        String text = getRulesSectionTextLowerCase();
        boolean hasGrid = text.contains("10×10") || text.contains("10x10") || text.contains("10 by 10");
        boolean hasShips = text.contains("5") && text.contains("4") && text.contains("3") && text.contains("2");
        return hasGrid && hasShips;
    }

    public boolean hasTurnAndVictoryRules() {
        String text = getRulesSectionTextLowerCase();
        boolean hasExtraShot = text.contains("hit")
                && (text.contains("again") || text.contains("another") || text.contains("extra"));
        boolean hasVictory = text.contains("sink") || text.contains("sunk") || text.contains("fleet");
        return hasExtraShot && hasVictory;
    }

    public boolean areGiftsAndWeaponsSubsectionsDisplayed() {
        return !giftsHeadings.filter(visible).isEmpty()
                && !weaponsHeadings.filter(visible).isEmpty();
    }

    public boolean areAllFourWeaponsDescribed() {
        String text = getRulesSectionTextLowerCase();
        return text.contains("simple missile")
                && text.contains("big missile")
                && text.contains("missile rain")
                && text.contains("nuclear missile");
    }

    // ---------------------------------------------------------------------
    // Métodos da US18 (Perguntas Frequentes - FAQ)
    // ---------------------------------------------------------------------

    @Step("Verificar se a secção 'Frequently asked questions' está visível")
    public boolean isFaqSectionDisplayed() {
        faqHeading.shouldBe(visible).scrollIntoView("{block: 'center'}");
        return faqHeading.isDisplayed();
    }

    private SelenideElement getFaqContainer() {
        faqHeading.shouldBe(visible);
        return faqHeading.$x("./ancestor::*[self::section or self::div][1]");
    }

    public ElementsCollection getFaqQuestions() {
        return getFaqContainer().$$x(".//h3[contains(normalize-space(.), '?')]");
    }

    public int getFaqQuestionCount() {
        return getFaqQuestions().size();
    }

    public boolean areAllAnswersVisibleBelowQuestions() {
        ElementsCollection questions = getFaqQuestions();
        if (questions.isEmpty()) {
            return false;
        }
        for (SelenideElement question : questions) {
            if (!question.isDisplayed()) {
                return false;
            }
            ElementsCollection followingAnswers = question.$$x(
                    "./following-sibling::*[self::p or self::dd or self::div][1]");
            if (followingAnswers.isEmpty()) {
                followingAnswers = question.$$x(
                        "./parent::*/following-sibling::*[self::p or self::dd or self::div][1]");
            }
            if (followingAnswers.isEmpty()
                    || !followingAnswers.first().isDisplayed()
                    || followingAnswers.first().getText().trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public String getFreeToPlayAnswerLowerCase() {
        ElementsCollection matches = getFaqContainer().$$x(
                ".//h3[contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), " +
                        "'is battleship free on papergames.io?')]");
        if (matches.isEmpty()) {
            return "";
        }
        SelenideElement question = matches.first();
        ElementsCollection answer = question.$$x(
                "./following-sibling::*[self::p or self::dd or self::div][1]");
        if (answer.isEmpty()) {
            answer = question.$$x(
                    "./parent::*/following-sibling::*[self::p or self::dd or self::div][1]");
        }
        return answer.isEmpty() ? "" : answer.first().getText().toLowerCase(Locale.ROOT);
    }
}