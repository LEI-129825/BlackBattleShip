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
 * Page Test Class da user story US14 – Consultar o ranking RANKA.
 * <p>
 * Testes de aceitação (caixa-preta) derivados do cenário {@code UserStoryTest14}
 * do ficheiro {@code TestSuite_104983.side}. Cada teste corresponde a um
 * critério de aceitação do Product Backlog e começa num browser limpo, por isso
 * a janela de cookies aparece sempre.
 * </p>
 */
class UserStory14Test {

    private WebDriver driver;
    private UserStory14 page;

    /** Abre um browser novo, a página do jogo e fecha a janela de cookies. */
    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        page = new UserStory14(driver);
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
     * CA14.1 – Dado que abro a página do jogo, então existe a secção RANKA,
     * com o texto General ranking since 30 days.
     */
    @Test
    @DisplayName("CA14.1 – Existe a secção RANKA com o texto General ranking since 30 days")
    void ca14_1_existeSecaoRanka() {
        page.scrollToRanka();

        assertTrue(page.isRankaSectionDisplayed(), "A secção RANKA deve estar visível");
        assertEquals("RANKA", page.getRankaTitle(), "O título da secção deve ser RANKA");
        assertTrue(page.getRankaDescription().contains("General ranking since 30 days"),
                "A secção deve ter o texto General ranking since 30 days, mas tem: "
                        + page.getRankaDescription());
    }

    /**
     * CA14.2 – Dado que vejo o ranking, então cada linha mostra a posição,
     * o nome do jogador e a pontuação. Verifica-se também que as posições
     * começam em 1 e são consecutivas.
     */
    @Test
    @DisplayName("CA14.2 – Cada linha do ranking mostra posição, nome e pontuação")
    void ca14_2_linhasComPosicaoNomeEPontuacao() {
        List<String[]> rows = page.getRankingRows();

        assertFalse(rows.isEmpty(), "O ranking deve ter pelo menos uma linha");
        for (int i = 0; i < rows.size(); i++) {
            String[] row = rows.get(i);
            int line = i + 1;
            assertEquals(line + ".", row[0],
                    "A linha " + line + " deve ter a posição " + line + ".");
            assertFalse(row[1].isBlank(), "A linha " + line + " deve mostrar o nome do jogador");
            assertTrue(row[2].matches("\\d+"),
                    "A linha " + line + " deve mostrar uma pontuação numérica, mas mostra '" + row[2] + "'");
        }
    }

    /**
     * CA14.3 – Dado que estou na secção RANKA, quando clico em Learn more,
     * então abre a página /en/blog/ranka, com o título Ranka - papergames.io.
     */
    @Test
    @DisplayName("CA14.3 – Learn more abre /en/blog/ranka com o título Ranka - papergames.io")
    void ca14_3_learnMoreAbrePaginaRanka() {
        assertTrue(page.isLearnMoreLinkDisplayed(), "O link Learn more deve estar visível");

        page.clickLearnMore();

        assertTrue(page.waitForRankaBlogPage(),
                "Deve abrir a página /en/blog/ranka, mas o endereço é " + page.getCurrentUrl());
        assertEquals("Ranka - papergames.io", page.waitForTitle("Ranka - papergames.io"),
                "O título da página deve ser Ranka - papergames.io");
    }
}
