package iscteiul.ista.blackbattleship.suite129825.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import iscteiul.ista.blackbattleship.suite129825.pages.GamePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.exactText;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de aceitação da user story US7 – Colocação automática dos navios (versão Selenide).
 * <p>
 * Mesmos critérios de aceitação de {@code UserStory7Test} (Parte 1). As partidas são contra
 * o robot. A frota esperada é a do Product Backlog (CA6.3): 5 navios, com 5, 4, 3, 3 e 2 casas,
 * num total de 17 casas.
 * </p>
 * <p>
 * Os navios aparecem com uma pequena animação. Na Parte 1 isso obrigava a um ciclo que esperava
 * até o número de casas deixar de mudar; aqui basta {@code shouldHave(size(17))}, que repete a
 * contagem até ao timeout.
 * </p>
 */
@Epic("BlackBattleship")
@Feature("US7 – Colocação automática dos navios")
class UserStory7SelenideTest extends BaseTest {

    /** Tamanhos dos navios da frota, do mais pequeno para o maior. */
    private static final List<Integer> FLEET_SIZES = List.of(2, 3, 3, 4, 5);

    /** Número total de casas ocupadas pela frota. */
    private static final int FLEET_CELLS = 17;

    /**
     * CA7.1 – Dado que inicio uma partida, então os meus navios já estão colocados na
     * grelha, sem nenhuma ação minha.
     */
    @Test
    @Story("CA7.1")
    @DisplayName("CA7.1 – Ao começar a partida, os navios já estão colocados na grelha")
    void ca7_1_naviosJaColocadosAoComecar() {
        GamePage game = homePage.startRobotGame(NICKNAME);

        game.myBoardHeader().shouldHave(exactText("Your boats"));
        game.myBoardCells().shouldHave(size(GamePage.GRID_SIZE * GamePage.GRID_SIZE));
        game.myShipCells().shouldHave(size(FLEET_CELLS));
        assertEquals(FLEET_SIZES.size(), game.myShips().size(),
                "Devem estar colocados " + FLEET_SIZES.size() + " navios");
    }

    /**
     * CA7.2 – Dado que os navios foram colocados, então nenhum navio sai da grelha nem se
     * sobrepõe a outro. Verifica-se ainda que cada navio ocupa casas seguidas numa só linha
     * ou numa só coluna, e que a frota tem os tamanhos certos.
     */
    @Test
    @Story("CA7.2")
    @DisplayName("CA7.2 – Nenhum navio sai da grelha nem se sobrepõe a outro")
    void ca7_2_naviosDentroDaGrelhaSemSobreposicao() {
        GamePage game = homePage.startRobotGame(NICKNAME);
        game.myShipCells().shouldHave(size(FLEET_CELLS));

        Map<String, List<int[]>> ships = game.myShips();
        Set<String> usedCells = new HashSet<>();
        List<Integer> sizes = new ArrayList<>();

        for (Map.Entry<String, List<int[]>> ship : ships.entrySet()) {
            List<int[]> cells = ship.getValue();
            sizes.add(cells.size());
            for (int[] cell : cells) {
                assertTrue(cell[0] >= 0 && cell[0] < GamePage.GRID_SIZE
                                && cell[1] >= 0 && cell[1] < GamePage.GRID_SIZE,
                        "O navio " + ship.getKey() + " sai da grelha na casa " + cell[0] + "-" + cell[1]);
                assertTrue(usedCells.add(cell[0] + "-" + cell[1]),
                        "A casa " + cell[0] + "-" + cell[1] + " está ocupada por mais de um navio");
            }
            assertTrue(isStraightAndContinuous(cells),
                    "O navio " + ship.getKey() + " deve ocupar casas seguidas numa linha ou numa coluna");
        }

        sizes.sort(null);
        assertEquals(FLEET_SIZES, sizes, "A frota deve ter navios com 2, 3, 3, 4 e 5 casas");
        assertEquals(FLEET_CELLS, usedCells.size(), "A frota deve ocupar " + FLEET_CELLS + " casas diferentes");
    }

    /**
     * CA7.3 – Dado que inicio duas partidas seguidas, quando comparo as casas ocupadas pelos
     * meus navios, então a disposição é diferente entre elas.
     */
    @Test
    @Story("CA7.3")
    @DisplayName("CA7.3 – Duas partidas seguidas têm disposições diferentes")
    void ca7_3_disposicaoDiferenteEntrePartidas() {
        GamePage first = homePage.startRobotGame(NICKNAME);
        first.myShipCells().shouldHave(size(FLEET_CELLS));
        String firstGameUrl = first.currentUrl();
        Set<String> firstLayout = first.myOccupiedCells();

        GamePage second = homePage.startAnotherRobotGame(NICKNAME);
        second.myShipCells().shouldHave(size(FLEET_CELLS));
        String secondGameUrl = second.currentUrl();
        Set<String> secondLayout = second.myOccupiedCells();

        assertNotEquals(firstGameUrl, secondGameUrl, "A segunda partida deve ser uma partida nova");
        assertNotEquals(firstLayout, secondLayout,
                "A disposição dos navios deve mudar entre partidas, mas foi igual: " + firstLayout);
    }

    /**
     * Verifica se as casas de um navio estão todas na mesma linha (ou na mesma coluna) e
     * são seguidas, sem buracos.
     *
     * @param cells as casas do navio, como {@code {linha, coluna}}
     * @return {@code true} se o navio é uma linha reta contínua
     */
    private static boolean isStraightAndContinuous(List<int[]> cells) {
        boolean sameRow = cells.stream().allMatch(c -> c[0] == cells.get(0)[0]);
        boolean sameColumn = cells.stream().allMatch(c -> c[1] == cells.get(0)[1]);
        if (!sameRow && !sameColumn) {
            return false;
        }
        int axis = sameRow ? 1 : 0;
        int min = cells.stream().mapToInt(c -> c[axis]).min().orElseThrow();
        int max = cells.stream().mapToInt(c -> c[axis]).max().orElseThrow();
        return max - min + 1 == cells.size();
    }
}
