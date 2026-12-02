package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Page Test Class da user story US7 – Colocação automática dos navios.
 * <p>
 * Testes de aceitação (caixa-preta) derivados do cenário {@code UserStoryTest7}
 * do ficheiro {@code TestSuite_129825.side}. Cada teste corresponde a um
 * critério de aceitação do Product Backlog e começa num browser limpo.
 * As partidas são contra o robot, que começa logo sem esperar por outro jogador.
 * </p>
 * <p>
 * A frota esperada é a do Product Backlog (CA6.3): 5 navios, com 5, 4, 3, 3 e 2
 * casas, num total de 17 casas.
 * </p>
 */
class UserStory7Test {

    /** Nickname usado nos testes. */
    private static final String NICKNAME = "Tester129825";

    /** Tamanhos dos navios da frota, do mais pequeno para o maior. */
    private static final List<Integer> FLEET_SIZES = List.of(2, 3, 3, 4, 5);

    /** Número total de casas ocupadas pela frota. */
    private static final int FLEET_CELLS = 17;

    private WebDriver driver;
    private UserStory7 page;

    /** Abre um browser novo, a página do jogo e fecha a janela de cookies. */
    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        page = new UserStory7(driver);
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
     * CA7.1 – Dado que inicio uma partida, então os meus navios já estão colocados
     * na grelha, sem nenhuma ação minha. O teste só começa a partida e lê a grelha,
     * sem arrastar nem clicar em nenhum navio.
     */
    @Test
    @DisplayName("CA7.1 – Ao começar a partida, os navios já estão colocados na grelha")
    void ca7_1_naviosJaColocadosAoComecar() {
        assertTrue(page.startRobotGame(NICKNAME),
                "A partida deve começar com navios na grelha, mas o endereço é " + page.getCurrentUrl());

        assertEquals("Your boats", page.getMyBoardHeader(), "A minha grelha deve ter o título Your boats");
        assertEquals(UserStory7.GRID_SIZE * UserStory7.GRID_SIZE, page.countMyBoardCells(),
                "A minha grelha deve ter 10 x 10 casas");
        assertEquals(FLEET_CELLS, page.countMyShipCells(),
                "Os navios devem ocupar " + FLEET_CELLS + " casas logo no início da partida");
        assertEquals(FLEET_SIZES.size(), page.getMyShips().size(),
                "Devem estar colocados " + FLEET_SIZES.size() + " navios");
    }

    /**
     * CA7.2 – Dado que os navios foram colocados, então nenhum navio sai da grelha
     * nem se sobrepõe a outro. Verifica-se ainda que cada navio ocupa casas
     * seguidas numa só linha ou numa só coluna, e que a frota tem os tamanhos certos.
     */
    @Test
    @DisplayName("CA7.2 – Nenhum navio sai da grelha nem se sobrepõe a outro")
    void ca7_2_naviosDentroDaGrelhaSemSobreposicao() {
        assertTrue(page.startRobotGame(NICKNAME), "A partida deve começar");

        Map<String, List<int[]>> ships = page.getMyShips();
        Set<String> usedCells = new HashSet<>();
        List<Integer> sizes = new ArrayList<>();

        for (Map.Entry<String, List<int[]>> ship : ships.entrySet()) {
            List<int[]> cells = ship.getValue();
            sizes.add(cells.size());
            for (int[] cell : cells) {
                assertTrue(cell[0] >= 0 && cell[0] < UserStory7.GRID_SIZE
                                && cell[1] >= 0 && cell[1] < UserStory7.GRID_SIZE,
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
     * CA7.3 – Dado que inicio duas partidas seguidas, quando comparo as casas
     * ocupadas pelos meus navios, então a disposição é diferente entre elas.
     */
    @Test
    @DisplayName("CA7.3 – Duas partidas seguidas têm disposições diferentes")
    void ca7_3_disposicaoDiferenteEntrePartidas() {
        assertTrue(page.startRobotGame(NICKNAME), "A primeira partida deve começar");
        String firstGameUrl = page.getCurrentUrl();
        Set<String> firstLayout = page.getMyOccupiedCells();

        assertTrue(page.startAnotherRobotGame(NICKNAME), "A segunda partida deve começar");
        String secondGameUrl = page.getCurrentUrl();
        Set<String> secondLayout = page.getMyOccupiedCells();

        assertNotEquals(firstGameUrl, secondGameUrl, "A segunda partida deve ser uma partida nova");
        assertEquals(FLEET_CELLS, firstLayout.size(), "A primeira partida deve ter a frota completa");
        assertEquals(FLEET_CELLS, secondLayout.size(), "A segunda partida deve ter a frota completa");
        assertNotEquals(firstLayout, secondLayout,
                "A disposição dos navios deve mudar entre partidas, mas foi igual: " + firstLayout);
    }

    /**
     * Verifica se as casas de um navio estão todas na mesma linha (ou na mesma
     * coluna) e são seguidas, sem buracos.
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
