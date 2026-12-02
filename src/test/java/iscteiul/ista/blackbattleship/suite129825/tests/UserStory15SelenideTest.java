package iscteiul.ista.blackbattleship.suite129825.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import iscteiul.ista.blackbattleship.suite129825.pages.TournamentCreationPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.checked;
import static com.codeborne.selenide.Condition.disabled;
import static com.codeborne.selenide.Condition.empty;
import static com.codeborne.selenide.Condition.enabled;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.exactValue;
import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;

/**
 * Testes de aceitação da user story US15 – Criar um torneio privado (versão Selenide).
 * <p>
 * Mesmos critérios de aceitação de {@code UserStory15Test} (Parte 1). Nenhum teste clica em
 * <em>Create and share</em>: como pede o Product Backlog, os testes automatizados não podem
 * criar torneios reais em cada execução.
 * </p>
 */
@Epic("BlackBattleship")
@Feature("US15 – Criar um torneio privado")
class UserStory15SelenideTest extends BaseTest {

    /** Nome de torneio usado nos testes (nunca chega a ser criado). */
    private static final String TOURNAMENT_NAME = "Torneio QA 129825";

    /** CA15.1 – Dado que abro a página do jogo, então existe o botão Create tournament. */
    @Test
    @Story("CA15.1")
    @DisplayName("CA15.1 – Existe o botão Create tournament")
    void ca15_1_existeBotaoCreateTournament() {
        homePage.createTournamentButton().shouldBe(visible).shouldHave(exactText("Create tournament"));
    }

    /**
     * CA15.2 – Dado que estou na página do jogo, quando clico em Create tournament, então abre
     * a página Tournament creation com o jogo Battleship selecionado.
     */
    @Test
    @Story("CA15.2")
    @DisplayName("CA15.2 – Create tournament abre Tournament creation com o Battleship selecionado")
    void ca15_2_abrePaginaDeCriacaoComBattleship() {
        TournamentCreationPage creation = homePage.clickCreateTournament();

        webdriver().shouldHave(urlContaining("/en/t/create-tournament"));
        creation.pageTitle().shouldBe(visible);
        creation.selectedGame().shouldHave(exactText("Battleship"));
    }

    /**
     * CA15.3 – Dado que o nome do torneio está vazio, então o botão Create and share está
     * desativado e é mostrada a indicação Add a name — it's what your friends will see.
     */
    @Test
    @Story("CA15.3")
    @DisplayName("CA15.3 – Com o nome vazio, Create and share está desativado e aparece a indicação")
    void ca15_3_nomeVazioDesativaCreateAndShare() {
        TournamentCreationPage creation = homePage.clickCreateTournament();

        creation.tournamentNameInput().shouldBe(empty);
        creation.createAndShareButton().shouldBe(disabled);
        creation.createAndShareNote().shouldHave(exactText("Add a name — it's what your friends will see."));
    }

    /**
     * CA15.4 – Dado que escrevo um nome para o torneio, então o botão Create and share fica
     * ativo. O botão não é clicado, para não criar um torneio real.
     */
    @Test
    @Story("CA15.4")
    @DisplayName("CA15.4 – Escrever um nome ativa o botão Create and share")
    void ca15_4_nomeAtivaCreateAndShare() {
        TournamentCreationPage creation = homePage.clickCreateTournament();
        creation.createAndShareButton().shouldBe(disabled);

        creation.typeTournamentName(TOURNAMENT_NAME);

        creation.tournamentNameInput().shouldHave(exactValue(TOURNAMENT_NAME));
        creation.createAndShareButton().shouldBe(enabled);
    }

    /**
     * CA15.5 – Dado que estou no formulário, quando escolho o modo Bracket, então esse modo
     * fica selecionado no lugar de Leaderboard.
     */
    @Test
    @Story("CA15.5")
    @DisplayName("CA15.5 – Escolher Bracket seleciona-o no lugar de Leaderboard")
    void ca15_5_escolherBracket() {
        TournamentCreationPage creation = homePage.clickCreateTournament();
        creation.selectedMode().shouldHave(exactText("Leaderboard"));

        creation.chooseMode("Bracket");

        creation.selectedMode().shouldHave(exactText("Bracket"));
        creation.modeRadio("Bracket").shouldBe(checked);
        creation.modeRadio("Leaderboard").shouldNotBe(checked);
    }
}
