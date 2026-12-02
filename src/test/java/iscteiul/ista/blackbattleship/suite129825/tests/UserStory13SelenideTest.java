package iscteiul.ista.blackbattleship.suite129825.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import iscteiul.ista.blackbattleship.suite129825.pages.HomePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.sleep;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de aceitação da user story US13 – Consultar a classificação diária (versão Selenide).
 * <p>
 * Mesmos critérios de aceitação de {@code UserStory13Test} (Parte 1). Cada teste começa num
 * browser limpo, por isso a janela de cookies aparece sempre.
 * </p>
 */
@Epic("BlackBattleship")
@Feature("US13 – Consultar a classificação diária")
class UserStory13SelenideTest extends BaseTest {

    /** Formato da contagem decrescente. */
    private static final String HH_MM_SS = "\\d{2}:\\d{2}:\\d{2}";

    /**
     * CA13.1 – Dado que abro a página do jogo, então existe a classificação diária, com o
     * texto Daily leaderboard, ends in.
     */
    @Test
    @Story("CA13.1")
    @DisplayName("CA13.1 – Existe a classificação diária com o texto Daily leaderboard, ends in")
    void ca13_1_existeClassificacaoDiaria() {
        homePage.dailyLeaderboardLabel().shouldBe(visible).shouldHave(exactText("Daily leaderboard, ends in"));
        homePage.leaderboardRows().shouldHave(sizeGreaterThan(0));
    }

    /**
     * CA13.2 – Dado que vejo a classificação, então a contagem decrescente está no formato
     * hh:mm:ss e diminui com o tempo.
     */
    @Test
    @Story("CA13.2")
    @DisplayName("CA13.2 – A contagem decrescente está no formato hh:mm:ss e diminui")
    void ca13_2_contagemNoFormatoCertoEDiminui() {
        String first = homePage.countdownText();
        assertTrue(first.matches(HH_MM_SS), "A contagem deve estar no formato hh:mm:ss, mas é '" + first + "'");

        sleep(3_000);
        String second = homePage.countdownText();

        assertTrue(second.matches(HH_MM_SS), "A contagem deve estar no formato hh:mm:ss, mas é '" + second + "'");
        assertTrue(HomePage.toSeconds(second) < HomePage.toSeconds(first),
                "A contagem deve diminuir: era " + first + " e passou a " + second);
    }

    /**
     * CA13.3 – Dado que vejo a classificação, então cada linha mostra a posição, o nome do
     * jogador e a pontuação.
     */
    @Test
    @Story("CA13.3")
    @DisplayName("CA13.3 – Cada linha mostra posição, nome e pontuação")
    void ca13_3_linhasComPosicaoNomeEPontuacao() {
        List<String[]> rows = homePage.leaderboardTable();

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
     * CA13.4 – Dado que vejo a classificação, então as posições começam em 1, são consecutivas
     * e as pontuações não aumentam de uma linha para a seguinte.
     */
    @Test
    @Story("CA13.4")
    @DisplayName("CA13.4 – Posições consecutivas desde 1 e pontuações por ordem decrescente")
    void ca13_4_posicoesConsecutivasEPontuacoesOrdenadas() {
        List<String[]> rows = homePage.leaderboardTable();

        assertFalse(rows.isEmpty(), "A classificação deve ter pelo menos uma linha");
        int previousScore = Integer.MAX_VALUE;
        for (int i = 0; i < rows.size(); i++) {
            String[] row = rows.get(i);
            int line = i + 1;
            assertEquals(line + ".", row[0], "A linha " + line + " deve ter a posição " + line + ".");
            int score = Integer.parseInt(row[2]);
            assertTrue(score <= previousScore,
                    "A pontuação da linha " + line + " (" + score
                            + ") não pode ser maior do que a da linha anterior (" + previousScore + ")");
            previousScore = score;
        }
    }

    /**
     * CA13.5 – Dado que estou na classificação diária, quando clico em See all, então abre a
     * página do torneio diário (/en/t/&lt;código&gt;).
     */
    @Test
    @Story("CA13.5")
    @DisplayName("CA13.5 – See all abre a página do torneio diário /en/t/<código>")
    void ca13_5_seeAllAbrePaginaDoTorneio() {
        homePage.seeAllLink().shouldBe(visible);

        homePage.clickSeeAll();

        webdriver().shouldHave(urlContaining("/en/t/"));
        String url = webdriver().driver().url();
        assertTrue(url.matches(".*/en/t/[A-Za-z0-9_-]+$"),
                "Deve abrir a página /en/t/<código>, mas o endereço é " + url);
    }
}
