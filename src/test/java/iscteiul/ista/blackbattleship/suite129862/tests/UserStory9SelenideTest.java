package iscteiul.ista.blackbattleship.suite129862.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import iscteiul.ista.blackbattleship.suite129862.pages.GamePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.CollectionCondition.size;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("BlackBattleShip")
@Feature("US9 - Ver o resultado do disparo")
public class UserStory9SelenideTest extends BaseTest {

    @Test
    @Story("US9 - Grelha adversária 10x10 e marcação de disparo")
    @DisplayName("Validar que a grelha adversária tem 100 células e marca a casa atingida")
    public void testOpponentGridAndShotMarker() {
        GamePage gamePage = homePage.startRobotGameAsGuest(NICKNAME);
        gamePage.waitUntilBoardsReady();

        gamePage.getAllOpponentCells().shouldHave(size(100));
        long elapsedMs = gamePage.fireAndMeasureResponseMs(4, 4);

        assertTrue(elapsedMs >= 0, "O tempo de resposta do disparo deve ser não negativo.");
        assertTrue(gamePage.isOpponentCellMarked(4, 4),
                "A casa (4,4) deve apresentar marcador visual após o disparo.");
    }

    @Test
    @Story("US9 - Disparo falhado (.no-hit) e passagem de turno")
    @DisplayName("Validar marcador de falhanço e resposta do robot na grelha do jogador")
    public void testShotMissDisplaysMarkerAndPassesTurn() {
        GamePage gamePage = homePage.startRobotGameAsGuest(NICKNAME);
        gamePage.waitUntilBoardsReady();

        int previousMyMarkers = gamePage.countMarkersOnMyBoard();
        long[] missResult = gamePage.fireUntilMiss();
        int row = (int) missResult[0];
        int col = (int) missResult[1];

        assertTrue(gamePage.isOpponentCellMiss(row, col),
                "A casa falhada deve apresentar o marcador .no-hit.");
        assertTrue(gamePage.waitForRobotShotOnMyBoard(previousMyMarkers),
                "Após falhanço, o robot deve jogar e atingir uma casa na grelha do jogador.");
    }

    @Test
    @Story("US9 - Disparo certeiro (.hit)")
    @DisplayName("Validar marcador de acerto ao atingir um navio adversário")
    public void testShotHitDisplaysHitMarker() {
        GamePage gamePage = homePage.startRobotGameAsGuest(NICKNAME);
        gamePage.waitUntilBoardsReady();

        long[] hitResult = gamePage.fireUntilHit();
        int row = (int) hitResult[0];
        int col = (int) hitResult[1];

        assertTrue(gamePage.isOpponentCellHitFire(row, col),
                "A casa atingida num navio adversário deve apresentar o marcador .hit.");
    }
}