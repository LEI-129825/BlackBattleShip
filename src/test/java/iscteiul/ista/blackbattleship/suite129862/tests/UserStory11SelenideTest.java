package iscteiul.ista.blackbattleship.suite129862.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import iscteiul.ista.blackbattleship.suite129862.pages.GamePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("BlackBattleShip")
@Feature("US11 - Usar o míssil grande")
public class UserStory11SelenideTest extends BaseTest {

    @Test
    @Story("US11 - Seleção do míssil grande")
    @DisplayName("Validar que clicar no míssil grande ativa a classe is-selected")
    public void testSelectBigMissileActivatesButton() {
        GamePage gamePage = homePage.startRobotGameAsGuest(NICKNAME);
        gamePage.waitUntilBoardsReady();

        assertTrue(gamePage.getBigMissileCount() >= 1,
                "Deve existir pelo menos 1 míssil grande disponível no início da partida.");

        gamePage.selectBigMissile();
        assertTrue(gamePage.isBigMissileSelected(),
                "O botão do míssil grande deve ficar ativo com a classe is-selected.");
    }

    @Test
    @Story("US11 - Ataque em cruz de 5 casas")
    @DisplayName("Validar que o míssil grande marca 5 casas em cruz e decrementa o contador")
    public void testBigMissileMarksFiveCrossAndDecrementsCounter() {
        GamePage gamePage = homePage.startRobotGameAsGuest(NICKNAME);
        gamePage.waitUntilBoardsReady();

        int initialCount = gamePage.getBigMissileCount();
        assertTrue(initialCount >= 1, "Deve haver pelo menos um míssil grande disponível.");

        gamePage.selectBigMissile();
        gamePage.fireAtOpponentCell(4, 4);

        assertTrue(gamePage.isFiveCrossMarked(4, 4),
                "O míssil grande deve marcar as 5 casas em cruz em redor de (4,4). Marcadas: "
                        + gamePage.getMarkedNeighborhoodSummary(4, 4));
        assertEquals(initialCount - 1, gamePage.getBigMissileCount(),
                "O contador do míssil grande deve decrementar em 1 unidade após o disparo.");
    }

    @Test
    @Story("US11 - Bloqueio quando contador está a zero")
    @DisplayName("Validar que o míssil grande não fica selecionado após esgotar as munições")
    public void testBigMissileCannotBeSelectedWhenCountIsZero() {
        GamePage gamePage = homePage.startRobotGameAsGuest(NICKNAME);
        gamePage.waitUntilBoardsReady();

        int[][] interiorTargets = {{2, 2}, {6, 6}, {2, 7}, {7, 2}};
        int idx = 0;
        while (gamePage.getBigMissileCount() > 0 && !gamePage.isGameOver() && idx < interiorTargets.length) {
            gamePage.selectBigMissile();
            gamePage.fireAtOpponentCell(interiorTargets[idx][0], interiorTargets[idx][1]);
            idx++;
        }

        if (!gamePage.isGameOver() && gamePage.getBigMissileCount() == 0) {
            gamePage.tryClickBigMissileWhenEmpty();
            assertFalse(gamePage.isBigMissileSelected(),
                    "O míssil grande não deve ficar selecionado quando o contador está a zero.");
        }
    }
}