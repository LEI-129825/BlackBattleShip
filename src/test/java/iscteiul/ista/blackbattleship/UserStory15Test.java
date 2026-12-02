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
 * Page Test Class da user story US15 – Criar um torneio privado.
 * <p>
 * Testes de aceitação (caixa-preta) derivados do cenário {@code UserStoryTest15}
 * do ficheiro {@code TestSuite_129825.side}. Cada teste corresponde a um
 * critério de aceitação do Product Backlog e começa num browser limpo.
 * </p>
 * <p>
 * Nenhum teste clica em <em>Create and share</em>: como pede o Product Backlog,
 * os testes automatizados não podem criar torneios reais em cada execução.
 * </p>
 */
class UserStory15Test {

    /** Nome de torneio usado nos testes (nunca chega a ser criado). */
    private static final String TOURNAMENT_NAME = "Torneio QA 129825";

    private WebDriver driver;
    private UserStory15 page;

    /** Abre um browser novo, a página do jogo e fecha a janela de cookies. */
    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        page = new UserStory15(driver);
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

    /** CA15.1 – Dado que abro a página do jogo, então existe o botão Create tournament. */
    @Test
    @DisplayName("CA15.1 – Existe o botão Create tournament")
    void ca15_1_existeBotaoCreateTournament() {
        assertTrue(page.isCreateTournamentButtonDisplayed(), "O botão Create tournament deve estar visível");
        assertEquals("Create tournament", page.getCreateTournamentButtonText(),
                "O botão deve ter o texto Create tournament");
    }

    /**
     * CA15.2 – Dado que estou na página do jogo, quando clico em Create tournament,
     * então abre a página Tournament creation com o jogo Battleship selecionado.
     * Como não é pedido login, a página abre diretamente.
     */
    @Test
    @DisplayName("CA15.2 – Create tournament abre Tournament creation com o Battleship selecionado")
    void ca15_2_abrePaginaDeCriacaoComBattleship() {
        page.clickCreateTournament();

        assertTrue(page.getCurrentUrl().contains("/en/t/create-tournament"),
                "Deve abrir a página de criação de torneios, mas o endereço é " + page.getCurrentUrl());
        assertTrue(page.isTournamentCreationPageDisplayed(), "A página deve ter o título Tournament creation");
        assertEquals("Battleship", page.getSelectedGame(), "O jogo selecionado deve ser o Battleship");
    }

    /**
     * CA15.3 – Dado que o nome do torneio está vazio, então o botão Create and share
     * está desativado e é mostrada a indicação Add a name — it's what your friends will see.
     */
    @Test
    @DisplayName("CA15.3 – Com o nome vazio, Create and share está desativado e aparece a indicação")
    void ca15_3_nomeVazioDesativaCreateAndShare() {
        page.clickCreateTournament();

        assertEquals("", page.getTournamentName(), "O nome do torneio deve começar vazio");
        assertFalse(page.isCreateAndShareEnabled(), "Create and share deve estar desativado com o nome vazio");
        assertEquals("Add a name — it's what your friends will see.", page.getCreateAndShareNote(),
                "Deve aparecer a indicação para dar um nome ao torneio");
    }

    /**
     * CA15.4 – Dado que escrevo um nome para o torneio, então o botão Create and share
     * fica ativo. O botão não é clicado, para não criar um torneio real.
     */
    @Test
    @DisplayName("CA15.4 – Escrever um nome ativa o botão Create and share")
    void ca15_4_nomeAtivaCreateAndShare() {
        page.clickCreateTournament();
        assertFalse(page.isCreateAndShareEnabled(), "Antes de escrever o nome, o botão deve estar desativado");

        page.typeTournamentName(TOURNAMENT_NAME);

        assertEquals(TOURNAMENT_NAME, page.getTournamentName(), "O campo deve ter o nome escrito");
        assertTrue(page.isCreateAndShareEnabled(), "Create and share deve ficar ativo depois de escrever o nome");
    }

    /**
     * CA15.5 – Dado que estou no formulário, quando escolho o modo Bracket, então
     * esse modo fica selecionado no lugar de Leaderboard.
     */
    @Test
    @DisplayName("CA15.5 – Escolher Bracket seleciona-o no lugar de Leaderboard")
    void ca15_5_escolherBracket() {
        page.clickCreateTournament();
        assertEquals("Leaderboard", page.getSelectedMode(), "O modo inicial deve ser Leaderboard");

        page.chooseMode("Bracket");

        assertEquals("Bracket", page.getSelectedMode(), "O modo selecionado deve passar a ser Bracket");
        assertTrue(page.isModeChecked("Bracket"), "O rádio Bracket deve estar marcado");
        assertFalse(page.isModeChecked("Leaderboard"), "O rádio Leaderboard já não deve estar marcado");
    }
}
