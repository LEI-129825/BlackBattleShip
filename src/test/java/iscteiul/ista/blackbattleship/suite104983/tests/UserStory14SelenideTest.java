package iscteiul.ista.blackbattleship.suite104983.tests;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.matchText;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.title;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;

/**
 * Testes de aceitação da user story US14 – Consultar o ranking RANKA (versão Selenide).
 * Cada teste é um critério de aceitação e começa num browser limpo.
 */
@Epic("BlackBattleship")
@Feature("US14 – Consultar o ranking RANKA")
class UserStory14SelenideTest extends BaseTest {

    /** CA14.1 – Existe a secção RANKA, com o texto "General ranking since 30 days". */
    @Test
    @Story("CA14.1")
    @DisplayName("CA14.1 – Existe a secção RANKA com o texto General ranking since 30 days")
    void ca14_1_rankaSectionExists() {
        homePage.scrollToRanka();

        homePage.rankaSection().shouldBe(visible);
        homePage.rankaTitle().shouldHave(exactText("RANKA"));
        homePage.rankaDescription().shouldHave(text("General ranking since 30 days"));
    }

    /**
     * CA14.2 – Cada linha do ranking mostra a posição, o nome do jogador e a pontuação.
     * Verifica-se também que as posições começam em 1 e são consecutivas.
     */
    @Test
    @Story("CA14.2")
    @DisplayName("CA14.2 – Cada linha do ranking mostra posição, nome e pontuação")
    void ca14_2_rowsShowPositionNameAndScore() {
        homePage.scrollToRanka();
        ElementsCollection rows = homePage.rankingRows().shouldHave(sizeGreaterThan(0));

        for (int i = 0; i < rows.size(); i++) {
            SelenideElement row = rows.get(i);
            row.$("td", 0).shouldHave(exactText((i + 1) + "."));
            row.$(".player-name").shouldHave(matchText("\\S+"));
            row.$("td.text-end").shouldHave(matchText("^\\d+$"));
        }
    }

    /** CA14.3 – "Learn more" abre a página /en/blog/ranka, com o título "Ranka - papergames.io". */
    @Test
    @Story("CA14.3")
    @DisplayName("CA14.3 – Learn more abre /en/blog/ranka com o título Ranka - papergames.io")
    void ca14_3_learnMoreOpensRankaPage() {
        homePage.scrollToRanka();
        homePage.learnMoreLink().shouldBe(visible);

        homePage.clickLearnMore();

        webdriver().shouldHave(urlContaining("/en/blog/ranka"));
        webdriver().shouldHave(title("Ranka - papergames.io"));
    }
}
