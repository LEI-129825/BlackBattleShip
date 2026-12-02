package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Page Test Class da user story US13 – Consultar a classificação diária.
 * <p>
 * Testes de aceitação (caixa-preta) derivados do cenário {@code UserStoryTest13}
 * do ficheiro {@code TestSuite_129825.side}. Cada teste corresponde a um
 * critério de aceitação do Product Backlog e começa num browser limpo, por isso
 * a janela de cookies aparece sempre.
 * </p>
 */
class UserStory13Test {

    private WebDriver driver;
    private UserStory13 page;

    /** Abre um browser novo, a página do jogo e fecha a janela de cookies. */
    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        page = new UserStory13(driver);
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
     * CA13.1 – Dado que abro a página do jogo, então existe a classificação diária,
     * com o texto Daily leaderboard, ends in.
     */
    @Test
    @DisplayName("CA13.1 – Existe a classificação diária com o texto Daily leaderboard, ends in")
    void ca13_1_existeClassificacaoDiaria() {
        assertTrue(page.isDailyLeaderboardLabelDisplayed(), "A classificação diária deve estar visível");
        assertEquals("Daily leaderboard, ends in", page.getDailyLeaderboardLabel(),
                "A classificação deve ter o texto Daily leaderboard, ends in");
        assertFalse(page.getLeaderboardRows().isEmpty(), "A classificação deve ter pelo menos uma linha");
    }

    /**
     * CA13.2 – Dado que vejo a classificação, então a contagem decrescente está no
     * formato hh:mm:ss e diminui com o tempo.
     */
    @Test
    @DisplayName("CA13.2 – A contagem decrescente está no formato hh:mm:ss e diminui")
    void ca13_2_contagemNoFormatoCertoEDiminui() {
        String first = page.getCountdown();
        assertTrue(first.matches("\\d{2}:\\d{2}:\\d{2}"),
                "A contagem deve estar no formato hh:mm:ss, mas é '" + first + "'");

        page.waitSeconds(3);
        String second = page.getCountdown();

        assertTrue(second.matches("\\d{2}:\\d{2}:\\d{2}"),
                "A contagem deve estar no formato hh:mm:ss, mas é '" + second + "'");
        assertTrue(UserStory13.toSeconds(second) < UserStory13.toSeconds(first),
                "A contagem deve diminuir: era " + first + " e passou a " + second);
    }

    /**
     * CA13.3 – Dado que vejo a classificação, então cada linha mostra a posição,
     * o nome do jogador e a pontuação.
     */
    @Test
    @DisplayName("CA13.3 – Cada linha mostra posição, nome e pontuação")
    void ca13_3_linhasComPosicaoNomeEPontuacao() {
        List<String[]> rows = page.getLeaderboardRows();

        assertFalse(rows.isEmpty(), "A classificação deve ter pelo menos uma linha");
        for (int i = 0; i < rows.size(); i++) {
            String[] row = rows.get(i);
            int line = i + 1;
            assertTrue(row[0].matches("\\d+\\."),
                    "A linha " + line + " deve mostrar uma posição (ex.: 1.), mas mostra '" + row[0] + "'");
            assertFalse(row[1].isBlank(), "A linha " + line + " deve mostrar o nome do jogador");
            assertTrue(row[2].matches("\\d+"),
                    "A linha " + line + " deve mostrar uma pontuação numérica, mas mostra '" + row[2] + "'");
        }
    }

    /**
     * CA13.4 – Dado que vejo a classificação, então as posições começam em 1, são
     * consecutivas e as pontuações não aumentam de uma linha para a seguinte.
     */
    @Test
    @DisplayName("CA13.4 – Posições consecutivas desde 1 e pontuações por ordem decrescente")
    void ca13_4_posicoesConsecutivasEPontuacoesOrdenadas() {
        List<String[]> rows = page.getLeaderboardRows();

        assertFalse(rows.isEmpty(), "A classificação deve ter pelo menos uma linha");
        int previousScore = Integer.MAX_VALUE;
        for (int i = 0; i < rows.size(); i++) {
            String[] row = rows.get(i);
            int line = i + 1;
            assertEquals(line + ".", row[0], "A linha " + line + " deve ter a posição " + line + ".");
            int score = Integer.parseInt(row[2]);
            assertTrue(score <= previousScore,
                    "A pontuação da linha " + line + " (" + score + ") não pode ser maior do que a da linha anterior ("
                            + previousScore + ")");
            previousScore = score;
        }
    }

    /**
     * CA13.5 – Dado que estou na classificação diária, quando clico em See all,
     * então abre a página do torneio diário (/en/t/&lt;código&gt;).
     */
    @Test
    @DisplayName("CA13.5 – See all abre a página do torneio diário /en/t/<código>")
    void ca13_5_seeAllAbrePaginaDoTorneio() {
        assertTrue(page.isSeeAllLinkDisplayed(), "O link See all deve estar visível");

        page.clickSeeAll();

        assertTrue(page.waitForDailyTournamentPage(),
                "Deve abrir a página /en/t/<código>, mas o endereço é " + page.getCurrentUrl());
    }
}
