package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Page Test Class da user story US9 – Ver o resultado do disparo.
 * <p>
 * Testes de aceitação (caixa-preta) derivados do cenário {@code UserStoryTest9}
 * do ficheiro {@code TestSuite_129862.side}.
 * </p>
 */
class UserStory9Test {

    private static final String NICKNAME = "TesteJoaoUS9";

    private WebDriver driver;
    private UserStory9 page;

    /** Abre o Chrome, aceita cookies e inicia partida contra o robot. */
    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().setSize(new Dimension(1440, 900));
        page = new UserStory9(driver);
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
     * CA9.1, CA9.3 e CA9.4 – Ao acertar num navio, a casa mostra fogo (.hit.fire)
     * em menos de 2 segundos, mantém-se a vez do jogador e permite disparar de novo.
     */
    @Test
    @DisplayName("CA9.1 / CA9.3 / CA9.4 – Acerto mostra fogo em <2s e mantém a vez do jogador")
    void ca9_1_3_4_acertoMostraFogoEMantemVez() {
        long[] result = page.fireUntilHit();
        int row = (int) result[0];
        int col = (int) result[1];
        long elapsedMs = result[2];

        assertTrue(page.isOpponentCellHitFire(row, col),
                "A casa atingida deve mostrar o símbolo de fogo (.hit.fire)");
        assertTrue(elapsedMs < 2000,
                "O resultado do disparo deve surgir em menos de 2 segundos (demorou " + elapsedMs + " ms)");
        assertTrue(page.isMyTurnNow(),
                "Após acertar num navio, deve continuar a ser a vez do jogador");

        // Confirma que é possível efetuar imediatamente um novo disparo
        for (int r = 0; r < 10; r++) {
            for (int c = 0; c < 10; c++) {
                if (!page.isOpponentCellMarked(r, c)) {
                    page.fireAndMeasureResponseMs(r, c);
                    assertTrue(page.isOpponentCellMarked(r, c),
                            "O segundo disparo consecutivo após acerto deve ser registado");
                    return;
                }
            }
        }
    }

    /**
     * CA9.2, CA9.3, CA9.5 e CA9.6 – Ao falhar, a casa fica marcada com .no-hit
     * em menos de 2 segundos, a vez passa para o adversário e este dispara na minha grelha.
     */
    @Test
    @DisplayName("CA9.2 / CA9.3 / CA9.5 / CA9.6 – Falhanço mostra ponto escuro, passa a vez e robot dispara")
    void ca9_2_3_5_6_falhancoPassaVezERobotDispara() {
        int myMarkersBefore = page.countMarkersOnMyBoard();
        long[] result = page.fireUntilMiss();
        int row = (int) result[0];
        int col = (int) result[1];
        long elapsedMs = result[2];

        assertTrue(page.isOpponentCellMiss(row, col),
                "A casa falhada deve mostrar o marcador .no-hit");
        assertTrue(elapsedMs < 2000,
                "O resultado do falhanço deve surgir em menos de 2 segundos (demorou " + elapsedMs + " ms)");
        assertTrue(page.waitForOpponentTurn(myMarkersBefore),
                "Após falhar, a vez deve passar para o adversário");
        assertTrue(page.waitForRobotShotOnMyBoard(myMarkersBefore),
                "O adversário deve disparar sobre a minha grelha e marcá-la como acerto ou falhanço");
    }
}