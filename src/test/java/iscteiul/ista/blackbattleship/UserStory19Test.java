package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Page Test Class da user story US19 – Navegar para outros jogos.
 * <p>
 * Testes de aceitação (caixa-preta) derivados do cenário {@code UserStoryTest19}
 * do ficheiro {@code TestSuite_104983.side}. Cada teste corresponde a um
 * critério de aceitação do Product Backlog e começa num browser limpo, por isso
 * a janela de cookies aparece sempre.
 * </p>
 */
class UserStory19Test {

    /** Jogos que a secção Games tem de listar, no mínimo (CA19.2). */
    private static final List<String> REQUIRED_GAMES =
            List.of("Tic Tac Toe", "Connect 4", "Gomoku", "Chess", "Checkers");

    private WebDriver driver;
    private UserStory19 page;

    /** Abre um browser novo, a página do jogo, fecha a janela de cookies e mostra o menu lateral. */
    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        page = new UserStory19(driver);
        page.open();
        page.acceptCookiesIfPresent();
        page.openSideMenuIfHidden();
    }

    /** Fecha o browser no fim de cada teste. */
    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * CA19.1 – Dado que abro a página do jogo, então o menu lateral tem a secção Games,
     * com o jogo atual (Battleship) destacado.
     */
    @Test
    @DisplayName("CA19.1 – O menu lateral tem a secção Games com o Battleship destacado")
    void ca19_1_seccaoGamesComBattleshipDestacado() {
        assertTrue(page.isGamesSectionDisplayed(), "O menu lateral deve ter a secção Games");
        assertEquals("Battleship", page.getHighlightedGame(),
                "O jogo destacado na secção Games deve ser o Battleship");
    }

    /**
     * CA19.2 – Dado que vejo a secção Games, então estão listados pelo menos
     * Tic Tac Toe, Connect 4, Gomoku, Chess e Checkers.
     */
    @Test
    @DisplayName("CA19.2 – A secção Games lista Tic Tac Toe, Connect 4, Gomoku, Chess e Checkers")
    void ca19_2_jogosListados() {
        List<String> games = page.getGameNames();

        for (String game : REQUIRED_GAMES) {
            assertTrue(games.contains(game),
                    "A secção Games deve listar " + game + ", mas lista: " + games);
        }
    }

    /**
     * CA19.3 – Dado que estou na secção Games, quando escolho um jogo, então abre a
     * página desse jogo (por exemplo, /en/connect4), com o nome do jogo no título.
     */
    @Test
    @DisplayName("CA19.3 – Escolher Connect 4 abre /en/connect4 com o nome do jogo no título")
    void ca19_3_escolherJogoAbreASuaPagina() {
        page.clickGame("Connect 4");

        assertTrue(page.waitForUrlContaining("/en/connect4"),
                "Deve abrir a página /en/connect4, mas o endereço é " + page.getCurrentUrl());
        String title = page.waitForTitleContaining("Connect 4");
        assertTrue(title.contains("Connect 4"),
                "O título da página deve ter o nome do jogo, mas é: " + title);
        assertTrue(page.waitForHighlightedGame("Connect 4"),
                "Depois de mudar de página, o Connect 4 deve ficar destacado no menu");
    }
}
