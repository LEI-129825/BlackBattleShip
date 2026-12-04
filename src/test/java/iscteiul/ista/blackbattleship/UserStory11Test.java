package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Page Test Class da user story US11 – Usar o míssil grande.
 * <p>
 * Testes de aceitação (caixa-preta) derivados do cenário {@code UserStoryTest11}
 * do ficheiro {@code TestSuite_129862.side}.
 * </p>
 */
class
UserStory11Test {

    private static final String NICKNAME = "TesteJoaoUS11";

    private WebDriver driver;
    private UserStory11 page;

    /** Abre o Chrome, aceita cookies e inicia partida contra o robot. */
    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().setSize(new Dimension(1440, 900));
        page = new UserStory11(driver);
        page.open();
        page.acceptCookiesIfPresent();
        page.startRobotGame(NICKNAME);
    }

    /** Fecha o browser no fim de cada teste. */
    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * CA11.1 – Dado que a partida começa, então o míssil simples está selecionado
     * e o contador do míssil grande mostra 2.
     */
    @Test
    @DisplayName("CA11.1 – Míssil simples selecionado por omissão e míssil grande com contador 2")
    void ca11_1_estadoInicialArmas() {
        assertTrue(page.isSimpleMissileSelected(),
                "O míssil simples deve estar selecionado por omissão");
        assertEquals(2, page.getBigMissileCount(),
                "O contador do míssil grande deve iniciar em 2");
    }

    /**
     * CA11.2, CA11.3 e CA11.4 – Selecionar o míssil grande destaca-o, disparar numa
     * casa interior marca 5 casas em cruz, reduz o contador para 1 e reativa o míssil simples.
     */
    @Test
    @DisplayName("CA11.2 / CA11.3 / CA11.4 – Míssil grande atinge 5 casas em cruz e atualiza estado")
    void ca11_2_3_4_disparoMissilGrandeEmCruz() {
        page.selectBigMissile();
        assertTrue(page.isBigMissileSelected(),
                "O botão do míssil grande deve ficar destacado como arma ativa");

        page.fireAtOpponentCell(2, 2);

        assertTrue(page.isFiveCrossMarked(2, 2),
                "A casa (2,2) e as 4 adjacentes em cruz devem ficar marcadas; marcadas: ["
                        + page.getMarkedNeighborhoodSummary(2, 2) + "]");
        assertEquals(1, page.getBigMissileCount(),
                "Após usar um míssil grande, o contador deve descer para 1");
        assertTrue(page.isSimpleMissileSelected(),
                "Após disparar o míssil grande, o míssil simples deve voltar a ser a arma ativa");
    }

    /**
     * CA11.5 – Dado que já usei os 2 mísseis grandes, então deixa de ser possível selecioná-lo
     * nem disparar um ataque em cruz.
     */
    @Test
    @DisplayName("CA11.5 – Após gastar os 2 mísseis grandes, não é possível selecioná-lo")
    void ca11_5_indisponivelAposGastarDois() {
        page.selectBigMissile();
        page.fireAtOpponentCell(2, 2);

        page.selectBigMissile();
        page.fireAtOpponentCell(7, 7);

        assertEquals(0, page.getBigMissileCount(),
                "O contador do míssil grande deve estar a 0");
        page.tryClickBigMissileWhenEmpty();
        assertFalse(page.isBigMissileSelected(),
                "Com contador a 0, o míssil grande não deve ficar selecionado");

        page.fireAtOpponentCell(7, 2);
        assertFalse(page.isOpponentCellMarked(6, 2),
                "Sem cargas de míssil grande, não deve ocorrer ataque em cruz na casa adjacente (6,2)");
        assertEquals(0, page.getBigMissileCount(),
                "O contador do míssil grande deve permanecer a 0");
    }
}