package iscteiul.ista.blackbattleship.suite129825.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import io.qameta.allure.Step;
import org.openqa.selenium.support.FindBy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.match;
import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;

/**
 * Page Object do ecrã de jogo (partida contra o robot), versão Selenide.
 * <p>
 * Usado pela US2 (nickname no topo do ecrã) e pela US7 (disposição dos navios na minha grelha,
 * <em>Your boats</em>). Cada casa da grelha é um {@code td.cell-<linha>-<coluna>} (de 0 a 9);
 * uma casa com navio tem lá dentro um {@code div.ship-cell} e a sua segunda classe é um código
 * que identifica o navio. Todas as casas do mesmo navio têm o mesmo código.
 * </p>
 */
public class GamePage {

    /** Número de linhas e de colunas da grelha. */
    public static final int GRID_SIZE = 10;

    /** Classe das casas de uma grelha, com a linha e a coluna (ex.: {@code cell-4-7}). */
    private static final Pattern CELL_CLASS = Pattern.compile("cell-(\\d+)-(\\d+)");

    @FindBy(css = "table.table-board")
    private ElementsCollection boards;

    @FindBy(css = "#battleships .current-player .header")
    private SelenideElement myBoardHeader;

    @FindBy(css = "#battleships .current-player table.table-board td")
    private ElementsCollection myBoardCells;

    @FindBy(css = "#battleships .current-player table.table-board td .ship-cell")
    private ElementsCollection myShipCells;

    /** Casas da minha grelha que contêm um navio (o {@code td}, que tem as coordenadas na classe). */
    @FindBy(css = "#battleships .current-player table.table-board td:has(.ship-cell)")
    private ElementsCollection myShipTableCells;

    // ---------------------------------------------------------------------
    // Ações
    // ---------------------------------------------------------------------

    /** Espera que o ecrã de jogo abra: o endereço passa a conter {@code /en/r/} e aparecem as grelhas. */
    @Step("Esperar pelo ecrã de jogo")
    public void waitForGameScreen() {
        webdriver().shouldHave(urlContaining("/en/r/"));
        boards.shouldHave(sizeGreaterThan(0));
    }

    // ---------------------------------------------------------------------
    // Elementos
    // ---------------------------------------------------------------------

    /** @return o título da minha grelha ("Your boats") */
    public SelenideElement myBoardHeader() {
        return myBoardHeader;
    }

    /** @return as casas da minha grelha */
    public ElementsCollection myBoardCells() {
        return myBoardCells;
    }

    /** @return as casas da minha grelha que têm navio */
    public ElementsCollection myShipCells() {
        return myShipCells;
    }

    /**
     * Devolve o primeiro elemento visível, na metade de cima da janela, cujo texto é o nickname.
     * O Selenide espera (até ao timeout configurado) que esse elemento apareça.
     *
     * @param nickname o nickname escolhido
     * @return o elemento com o nickname no topo do ecrã
     */
    public SelenideElement nicknameAtTop(String nickname) {
        int topLimit = WebDriverRunner.getWebDriver().manage().window().getSize().getHeight() / 2;
        return $$x(String.format(
                "//*[not(self::script) and not(self::style) and normalize-space(text())='%s']", nickname))
                .findBy(match("visível na metade de cima do ecrã",
                        e -> e.isDisplayed() && e.getRect().getY() < topLimit));
    }

    // ---------------------------------------------------------------------
    // Leituras da disposição dos navios
    // ---------------------------------------------------------------------

    /**
     * Lê os navios da minha grelha, agrupando as casas pelo código do navio.
     * Cada casa é devolvida como {@code {linha, coluna}}.
     *
     * @return um mapa código do navio → casas ocupadas por esse navio
     */
    public Map<String, List<int[]>> myShips() {
        Map<String, List<int[]>> ships = new TreeMap<>();
        for (String cellClass : myShipTableCells.attributes("class")) {
            String[] classes = cellClass.trim().split("\\s+");
            Matcher m = CELL_CLASS.matcher(classes[0]);
            if (!m.matches()) {
                throw new IllegalStateException("Casa sem coordenadas: " + cellClass);
            }
            String shipCode = classes.length > 1 ? classes[1] : "?";
            ships.computeIfAbsent(shipCode, k -> new ArrayList<>())
                    .add(new int[] {Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2))});
        }
        return ships;
    }

    /**
     * Devolve as casas ocupadas por navios na minha grelha, como texto {@code "linha-coluna"},
     * para comparar disposições entre partidas.
     *
     * @return o conjunto ordenado das casas ocupadas
     */
    public Set<String> myOccupiedCells() {
        Set<String> cells = new TreeSet<>();
        for (List<int[]> ship : myShips().values()) {
            for (int[] cell : ship) {
                cells.add(cell[0] + "-" + cell[1]);
            }
        }
        return cells;
    }

    /** @return o endereço atual do browser */
    public String currentUrl() {
        return WebDriverRunner.url();
    }
}
