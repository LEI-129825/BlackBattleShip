package iscteiul.ista.blackbattleship.suite104983.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

import static com.codeborne.selenide.CollectionCondition.itemWithText;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.Wait;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;

/**
 * Testes de aceitação da user story US19 – Navegar para outros jogos (versão Selenide).
 * Cada teste é um critério de aceitação e começa num browser limpo.
 */
@Epic("BlackBattleship")
@Feature("US19 – Navegar para outros jogos")
class UserStory19SelenideTest extends BaseTest {

    /** Jogos que a secção Games tem de listar, no mínimo (CA19.2). */
    private static final List<String> REQUIRED_GAMES =
            List.of("Tic Tac Toe", "Connect 4", "Gomoku", "Chess", "Checkers");

    /** CA19.1 – O menu lateral tem a secção Games, com o Battleship destacado. */
    @Test
    @Story("CA19.1")
    @DisplayName("CA19.1 – O menu lateral tem a secção Games com o Battleship destacado")
    void ca19_1_gamesSectionWithBattleshipHighlighted() {
        homePage.openSideMenuIfHidden();

        homePage.gamesCaption().shouldBe(visible);
        homePage.highlightedGame().shouldHave(exactText("Battleship"));
    }

    /** CA19.2 – A secção Games lista pelo menos Tic Tac Toe, Connect 4, Gomoku, Chess e Checkers. */
    @Test
    @Story("CA19.2")
    @DisplayName("CA19.2 – A secção Games lista Tic Tac Toe, Connect 4, Gomoku, Chess e Checkers")
    void ca19_2_requiredGamesAreListed() {
        homePage.openSideMenuIfHidden();

        for (String game : REQUIRED_GAMES) {
            homePage.gameLinks().shouldHave(itemWithText(game));
        }
    }

    /** CA19.3 – Escolher um jogo abre a página desse jogo (/en/connect4), com o nome no título. */
    @Test
    @Story("CA19.3")
    @DisplayName("CA19.3 – Escolher Connect 4 abre /en/connect4 com o nome do jogo no título")
    void ca19_3_choosingAGameOpensItsPage() {
        homePage.clickGame("Connect 4");

        webdriver().shouldHave(urlContaining("/en/connect4"));
        Wait().until(ExpectedConditions.titleContains("Connect 4"));
        homePage.highlightedGame().shouldHave(exactText("Connect 4"));
    }
}
