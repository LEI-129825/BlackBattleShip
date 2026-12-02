package iscteiul.ista.blackbattleship.suite129825.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import iscteiul.ista.blackbattleship.suite129825.pages.GamePage;
import iscteiul.ista.blackbattleship.suite129825.pages.HomePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.disabled;
import static com.codeborne.selenide.Condition.enabled;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.empty;
import static com.codeborne.selenide.Condition.hidden;
import static com.codeborne.selenide.Condition.visible;

/**
 * Testes de aceitação da user story US2 – Escolher um nickname (versão Selenide).
 * <p>
 * Mesmos critérios de aceitação de {@code UserStory2Test} (Parte 1). Cada teste começa num
 * browser limpo, sem nickname guardado, por isso a janela <em>Who are you?</em> aparece sempre
 * no primeiro modo de jogo escolhido.
 * </p>
 */
@Epic("BlackBattleship")
@Feature("US2 – Escolher um nickname")
class UserStory2SelenideTest extends BaseTest {

    /**
     * CA2.1 – Dado que ainda não escolhi nickname, quando clico num modo de jogo,
     * então abre a janela Who are you? com o campo Nickname.
     */
    @Test
    @Story("CA2.1")
    @DisplayName("CA2.1 – Escolher um modo de jogo abre a janela Who are you? com o campo Nickname")
    void ca2_1_modoDeJogoAbreJanelaWhoAreYou() {
        homePage.clickPlayVsRobot();

        homePage.nicknameDialog().shouldBe(visible);
        homePage.nicknameDialogTitle().shouldHave(exactText("Who are you?"));
        homePage.nicknameInput().shouldBe(visible);
        homePage.respectfulUsernameHint().shouldBe(visible);
    }

    /**
     * CA2.2 – Dado que a janela Who are you? está aberta, enquanto o campo Nickname
     * está vazio, então o botão Continue não está ativo. Verifica-se também que o
     * botão fica ativo depois de escrever um nickname.
     */
    @Test
    @Story("CA2.2")
    @DisplayName("CA2.2 – Com o campo Nickname vazio, o botão Continue não está ativo")
    void ca2_2_continueInativoComNicknameVazio() {
        homePage.clickPlayVsRobot();

        homePage.nicknameDialog().shouldBe(visible);
        homePage.nicknameInput().shouldBe(empty);
        homePage.continueButton().shouldBe(disabled);

        homePage.typeNickname(NICKNAME);

        homePage.continueButton().shouldBe(enabled);
    }

    /**
     * CA2.3 – Dado que escrevo um nickname, quando clico em Continue, então a partida
     * começa e o meu nickname aparece no topo do ecrã de jogo.
     */
    @Test
    @Story("CA2.3")
    @DisplayName("CA2.3 – Continue começa a partida e o nickname aparece no topo do ecrã")
    void ca2_3_continueComecaPartidaComNickname() {
        GamePage game = homePage.chooseNicknameAndStartGame(NICKNAME);

        game.nicknameAtTop(NICKNAME).shouldBe(visible);
    }

    /**
     * CA2.4 – Dado que escolhi um nickname, quando volto à página do jogo, então o menu
     * lateral mostra o meu nickname em vez do botão Login. Antes de escolher o nickname
     * confirma-se que o botão Login está lá.
     */
    @Test
    @Story("CA2.4")
    @DisplayName("CA2.4 – De volta à página do jogo, o menu lateral mostra o nickname em vez de Login")
    void ca2_4_menuLateralMostraNicknameEmVezDeLogin() {
        homePage.sideMenuLoginButton().shouldBe(visible);

        homePage.chooseNicknameAndStartGame(NICKNAME);
        HomePage home = homePage.reopen();

        home.sideMenuNickname().shouldHave(exactText(NICKNAME));
        home.sideMenuLoginButton().shouldBe(hidden);
    }
}
