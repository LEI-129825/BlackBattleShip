package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Page Test Class da user story US2 – Escolher um nickname.
 * <p>
 * Testes de aceitação (caixa-preta) derivados do cenário {@code UserStoryTest2}
 * do ficheiro {@code TestSuite_129825.side}. Cada teste corresponde a um
 * critério de aceitação do Product Backlog e começa num browser limpo, sem
 * nickname guardado, por isso a janela <em>Who are you?</em> aparece sempre
 * no primeiro modo de jogo escolhido.
 * </p>
 */
class UserStory2Test {

    /** Nickname usado nos testes (entre 3 e 30 caracteres, como o campo exige). */
    private static final String NICKNAME = "Tester129825";

    private WebDriver driver;
    private UserStory2 page;

    /** Abre um browser novo, a página do jogo e fecha a janela de cookies. */
    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        page = new UserStory2(driver);
        page.open();
        page.acceptCookiesIfPresent();
    }

    /** Fecha o browser no fim de cada teste. */
    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * CA2.1 – Dado que ainda não escolhi nickname, quando clico num modo de jogo,
     * então abre a janela Who are you? com o campo Nickname.
     */
    @Test
    @DisplayName("CA2.1 – Escolher um modo de jogo abre a janela Who are you? com o campo Nickname")
    void ca2_1_modoDeJogoAbreJanelaWhoAreYou() {
        page.clickPlayVsRobot();

        assertTrue(page.isNicknameDialogDisplayed(), "A janela Who are you? deve abrir");
        assertEquals("Who are you?", page.getNicknameDialogTitle(),
                "O título da janela deve ser Who are you?");
        assertTrue(page.isNicknameInputDisplayed(), "A janela deve ter o campo Nickname");
        assertTrue(page.isRespectfulUsernameHintDisplayed(),
                "A janela deve mostrar o aviso Please choose a respectful username");
    }

    /**
     * CA2.2 – Dado que a janela Who are you? está aberta, enquanto o campo
     * Nickname está vazio, então o botão Continue não está ativo.
     * Verifica-se também que o botão fica ativo depois de escrever um nickname.
     */
    @Test
    @DisplayName("CA2.2 – Com o campo Nickname vazio, o botão Continue não está ativo")
    void ca2_2_continueInativoComNicknameVazio() {
        page.clickPlayVsRobot();

        assertTrue(page.isNicknameDialogDisplayed(), "A janela Who are you? deve abrir");
        assertEquals("", page.getNicknameInputValue(), "O campo Nickname deve começar vazio");
        assertFalse(page.isContinueEnabled(), "Continue não deve estar ativo com o campo vazio");

        page.typeNickname(NICKNAME);

        assertTrue(page.isContinueEnabled(), "Continue deve ficar ativo depois de escrever um nickname");
    }

    /**
     * CA2.3 – Dado que escrevo um nickname, quando clico em Continue, então a
     * partida começa e o meu nickname aparece no topo do ecrã de jogo.
     */
    @Test
    @DisplayName("CA2.3 – Continue começa a partida e o nickname aparece no topo do ecrã")
    void ca2_3_continueComecaPartidaComNickname() {
        boolean gameStarted = page.chooseNicknameAndStartGame(NICKNAME);

        assertTrue(gameStarted, "A partida deve começar, mas o endereço é " + page.getCurrentUrl());
        assertTrue(page.isNicknameShownAtTopOfGame(NICKNAME),
                "O nickname " + NICKNAME + " deve aparecer no topo do ecrã de jogo");
    }

    /**
     * CA2.4 – Dado que escolhi um nickname, quando volto à página do jogo, então
     * o menu lateral mostra o meu nickname em vez do botão Login.
     * Antes de escolher o nickname confirma-se que o botão Login está lá.
     */
    @Test
    @DisplayName("CA2.4 – De volta à página do jogo, o menu lateral mostra o nickname em vez de Login")
    void ca2_4_menuLateralMostraNicknameEmVezDeLogin() {
        assertTrue(page.isSideMenuLoginButtonDisplayed(),
                "Antes de escolher nickname, o menu lateral deve mostrar o botão Login");

        assertTrue(page.chooseNicknameAndStartGame(NICKNAME), "A partida deve começar");
        page.reopen();

        assertEquals(NICKNAME, page.getSideMenuNickname(),
                "O menu lateral deve mostrar o nickname escolhido");
        assertFalse(page.isSideMenuLoginButtonDisplayed(),
                "O menu lateral já não deve mostrar o botão Login");
    }
}
