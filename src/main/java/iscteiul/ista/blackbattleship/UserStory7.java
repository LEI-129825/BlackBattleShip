package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Page Object Class da user story US7 – Colocação automática dos navios.
 * <p>
 * Concentra as operações sobre a página do jogo de batalha naval (papergames.io)
 * que usam localizadores CSS/XPath e que são necessárias para começar uma partida
 * contra o robot e ler a disposição dos navios na minha grelha (<em>Your boats</em>).
 * A classe de teste {@code UserStory7Test} só chama os métodos desta classe e
 * valida os resultados.
 * </p>
 * <p>
 * Como a página mostra a grelha: cada casa é um {@code td.cell-<linha>-<coluna>}
 * (de 0 a 9). Uma casa com navio tem lá dentro um {@code div.ship-cell}, e a sua
 * segunda classe é um código que identifica o navio (por exemplo {@code qw}); as
 * casas com água têm a classe {@code undefined}. Todas as casas do mesmo navio
 * têm o mesmo código, por isso é esse código que agrupa as casas por navio.
 * </p>
 */
public class UserStory7 {

    /** Endereço da página do jogo. */
    public static final String URL = "https://papergames.io/en/battleship";

    /** Tamanho da janela usado na gravação do cenário no Selenium IDE (grelhas lado a lado). */
    public static final Dimension WINDOW_SIZE = new Dimension(1552, 832);

    /** Número de linhas e de colunas da grelha. */
    public static final int GRID_SIZE = 10;

    /** Tempo máximo de espera por um elemento. */
    private static final Duration TIMEOUT = Duration.ofSeconds(15);

    /** Pequena pausa entre ações, para a execução se parecer com a de uma pessoa. */
    private static final long HUMAN_PAUSE_MS = 700;

    /** Classe das casas de uma grelha, com a linha e a coluna (ex.: {@code cell-4-7}). */
    private static final Pattern CELL_CLASS = Pattern.compile("cell-(\\d+)-(\\d+)");

    // ---------------------------------------------------------------------
    // Localizadores
    // ---------------------------------------------------------------------

    /** Botão "Consent" da janela de consentimento de cookies. */
    private static final By COOKIE_CONSENT_BUTTON = By.cssSelector("button.fc-cta-consent");

    /** Botão "Play vs robot". */
    private static final By PLAY_VS_ROBOT_BUTTON =
            By.xpath("//button[contains(normalize-space(.), 'Play vs robot')]");

    /** Campo "Nickname" da janela "Who are you?". */
    private static final By NICKNAME_INPUT =
            By.cssSelector("app-guest-registration-dialog input[placeholder='Nickname']");

    /** Botão "Continue" da janela do nickname. */
    private static final By CONTINUE_BUTTON =
            By.cssSelector("app-guest-registration-dialog button[type='submit']");

    /** Título da minha grelha ("Your boats"). */
    private static final By MY_BOARD_HEADER = By.cssSelector("#battleships .current-player .header");

    /** Casas da minha grelha (a grelha da esquerda, "Your boats"). */
    private static final By MY_BOARD_CELLS = By.cssSelector("#battleships .current-player table.table-board td");

    /** Casas da minha grelha que têm navio. */
    private static final By MY_SHIP_CELLS =
            By.cssSelector("#battleships .current-player table.table-board td .ship-cell");

    private final WebDriver driver;
    private final WebDriverWait wait;

    /**
     * Cria o Page Object.
     *
     * @param driver o WebDriver já iniciado
     */
    public UserStory7(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TIMEOUT);
    }

    // ---------------------------------------------------------------------
    // Ações
    // ---------------------------------------------------------------------

    /** Fixa o tamanho da janela e abre a página do jogo. */
    public void open() {
        driver.manage().window().setSize(WINDOW_SIZE);
        driver.get(URL);
    }

    /**
     * Aceita o consentimento de cookies, se a janela aparecer.
     * Se não aparecer dentro do tempo limite, segue em frente sem falhar.
     */
    public void acceptCookiesIfPresent() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.elementToBeClickable(COOKIE_CONSENT_BUTTON))
                    .click();
            pause();
        } catch (TimeoutException e) {
            // A janela de cookies não apareceu; não é necessário fechá-la.
        }
    }

    /**
     * Começa uma partida contra o robot a partir da página do jogo. Se a janela
     * "Who are you?" abrir (primeira partida do browser), escreve o nickname e
     * confirma; nas partidas seguintes a janela já não aparece.
     *
     * @param nickname o nickname a usar se for pedido
     * @return {@code true} se o ecrã de jogo abriu e a minha grelha tem navios
     */
    public boolean startRobotGame(String nickname) {
        click(PLAY_VS_ROBOT_BUTTON);
        try {
            WebElement input = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(NICKNAME_INPUT));
            input.clear();
            input.sendKeys(nickname);
            pause();
            click(CONTINUE_BUTTON);
        } catch (TimeoutException e) {
            // O nickname já foi escolhido antes; a partida começa diretamente.
        }
        return waitForMyShips();
    }

    /**
     * Volta à página do jogo e começa outra partida contra o robot.
     *
     * @param nickname o nickname a usar se for pedido
     * @return {@code true} se o ecrã da nova partida abriu e a minha grelha tem navios
     */
    public boolean startAnotherRobotGame(String nickname) {
        driver.get(URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(PLAY_VS_ROBOT_BUTTON));
        pause();
        return startRobotGame(nickname);
    }

    // ---------------------------------------------------------------------
    // Consultas (usadas nas asserções dos testes)
    // ---------------------------------------------------------------------

    /** @return o título da minha grelha (esperado: "Your boats") */
    public String getMyBoardHeader() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(MY_BOARD_HEADER)).getText().trim();
    }

    /** @return o número de casas da minha grelha (esperado: 100) */
    public int countMyBoardCells() {
        return driver.findElements(MY_BOARD_CELLS).size();
    }

    /** @return o número de casas da minha grelha que têm navio */
    public int countMyShipCells() {
        return driver.findElements(MY_SHIP_CELLS).size();
    }

    /**
     * Lê os navios da minha grelha, agrupando as casas pelo código do navio.
     * Cada casa é devolvida como {@code {linha, coluna}}.
     *
     * @return um mapa código do navio → casas ocupadas por esse navio
     */
    public Map<String, List<int[]>> getMyShips() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                Map<String, List<int[]>> ships = new TreeMap<>();
                for (WebElement cell : driver.findElements(MY_BOARD_CELLS)) {
                    if (cell.findElements(By.cssSelector(".ship-cell")).isEmpty()) {
                        continue;
                    }
                    String[] classes = cell.getAttribute("class").trim().split("\\s+");
                    Matcher m = CELL_CLASS.matcher(classes[0]);
                    if (!m.matches()) {
                        throw new IllegalStateException("Casa sem coordenadas: " + cell.getAttribute("class"));
                    }
                    String shipCode = classes.length > 1 ? classes[1] : "?";
                    ships.computeIfAbsent(shipCode, k -> new ArrayList<>())
                            .add(new int[] {Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2))});
                }
                return ships;
            } catch (StaleElementReferenceException e) {
                // A grelha foi redesenhada durante a leitura; lê outra vez.
                pause();
            }
        }
        throw new IllegalStateException("A grelha mudou durante todas as leituras");
    }

    /**
     * Devolve as casas ocupadas por navios na minha grelha, como texto
     * {@code "linha-coluna"}, para comparar disposições entre partidas.
     *
     * @return o conjunto ordenado das casas ocupadas
     */
    public Set<String> getMyOccupiedCells() {
        Set<String> cells = new TreeSet<>();
        for (List<int[]> ship : getMyShips().values()) {
            for (int[] cell : ship) {
                cells.add(cell[0] + "-" + cell[1]);
            }
        }
        return cells;
    }

    /** @return o endereço atual do browser */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    // ---------------------------------------------------------------------
    // Auxiliares
    // ---------------------------------------------------------------------

    /**
     * Espera que o ecrã de jogo abra e que os navios apareçam na minha grelha.
     * Os navios aparecem com uma pequena animação, por isso espera ainda que o
     * número de casas com navio deixe de mudar.
     */
    private boolean waitForMyShips() {
        try {
            wait.until(ExpectedConditions.urlContains("/en/r/"));
            wait.until(ExpectedConditions.presenceOfElementLocated(MY_SHIP_CELLS));
            int previous = -1;
            int current = countMyShipCells();
            while (current != previous) {
                pause();
                previous = current;
                current = countMyShipCells();
            }
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Clica num elemento quando estiver clicável. Se um anúncio ou outra camada
     * intercetar o clique, faz o clique por JavaScript.
     */
    private void click(By locator) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
        pause();
    }

    /** Pausa curta entre ações. */
    private void pause() {
        try {
            Thread.sleep(HUMAN_PAUSE_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
