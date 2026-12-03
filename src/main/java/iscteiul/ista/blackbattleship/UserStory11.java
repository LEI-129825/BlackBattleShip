package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object Class da user story US11 – Usar o míssil grande.
 * <p>
 * Encapsula a seleção e utilização do míssil grande (ataque em cruz de 5 casas),
 * a verificação do estado ativo ({@code is-selected}) e do respetivo contador.
 * </p>
 */
public class UserStory11 {

    private static final String URL = "https://papergames.io/en/battleship";
    public static final int MY_BOARD = 0;
    public static final int OPPONENT_BOARD = 1;

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By acceptCookiesButton = By.cssSelector("button.fc-cta-consent");
    private final By playVsRobotButton = By.xpath("//button[contains(normalize-space(.), 'Play vs robot')]");
    private final By nicknameInput = By.cssSelector("input[type='text']");
    private final By continueButton = By.xpath("//button[contains(normalize-space(.), 'Continue')]");
    private final By boardsLocator = By.cssSelector("table.table-board");
    private final By attackTextLocator = By.cssSelector(".attack-text");
    private final By weaponButtonsLocator = By.cssSelector("button.weapon-button");
    private final By bigMissileButtonLocator = By.cssSelector(".weapon-button:nth-child(2)");
    private final By bigMissileBadgeLocator = By.cssSelector(".weapon-button:nth-child(2) > .badge");

    /**
     * Constrói o Page Object para a US11.
     *
     * @param driver instância ativa do {@link WebDriver}
     */
    public UserStory11(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    /** Abre a página principal do Battleship. */
    public void open() {
        driver.get(URL);
    }

    /** Fecha a janela de consentimento de cookies caso esteja visível. */
    public void acceptCookiesIfPresent() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(4));
            WebElement btn = shortWait.until(ExpectedConditions.elementToBeClickable(acceptCookiesButton));
            btn.click();
        } catch (TimeoutException ignored) {
            // O banner de cookies pode não surgir em todas as execuções
        }
    }

    /**
     * Inicia uma partida contra o robot como convidado e aguarda pelas grelhas e armas.
     *
     * @param nickname nome do jogador a inserir no diálogo "Who are you?"
     */
    public void startRobotGame(String nickname) {
        wait.until(ExpectedConditions.elementToBeClickable(playVsRobotButton)).click();
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(nicknameInput));
        input.clear();
        input.sendKeys(nickname);
        wait.until(ExpectedConditions.elementToBeClickable(continueButton)).click();

        wait.until(ExpectedConditions.urlContains("/en/r/"));
        wait.until(d -> d.findElements(boardsLocator).size() >= 2
                && d.findElements(boardsLocator).get(OPPONENT_BOARD).findElements(By.tagName("td")).size() >= 100);
        wait.until(ExpectedConditions.visibilityOfElementLocated(bigMissileButtonLocator));
    }

    /** Aguarda até que seja a vez do jogador ({@code .attack-text} visível com "Attack your opponent!"). */
    public void waitForMyTurn() {
        wait.until(d -> isMyTurnNow());
    }

    /**
     * Indica se é neste momento a vez do jogador.
     *
     * @return {@code true} se o indicador de turno apresentar "Attack your opponent!"
     */
    public boolean isMyTurnNow() {
        return driver.findElements(attackTextLocator).stream()
                .anyMatch(el -> el.isDisplayed() && el.getText().contains("Attack your opponent!"));
    }

    /**
     * Conta quantos marcadores de disparo existem na própria grelha do jogador.
     *
     * @return número de casas atingidas pelo adversário na grelha do jogador
     */
    public int countMarkersOnMyBoard() {
        WebElement myBoard = driver.findElements(boardsLocator).get(MY_BOARD);
        return myBoard.findElements(By.cssSelector(".hit, .no-hit")).size();
    }

    /**
     * Verifica se o botão do míssil simples (primeiro botão de arma) está selecionado.
     *
     * @return {@code true} se o míssil simples tiver a classe {@code is-selected}
     */
    public boolean isSimpleMissileSelected() {
        List<WebElement> buttons = driver.findElements(weaponButtonsLocator);
        if (buttons.isEmpty()) {
            return false;
        }
        String classes = buttons.get(0).getAttribute("class");
        return classes != null && classes.contains("is-selected");
    }

    /**
     * Verifica se o botão do míssil grande está selecionado.
     *
     * @return {@code true} se o botão do míssil grande tiver a classe {@code is-selected}
     */
    public boolean isBigMissileSelected() {
        WebElement bigBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(bigMissileButtonLocator));
        String classes = bigBtn.getAttribute("class");
        return classes != null && classes.contains("is-selected");
    }

    /**
     * Lê o contador numérico apresentado no badge do botão do míssil grande.
     *
     * @return número de mísseis grandes disponíveis
     */
    public int getBigMissileCount() {
        WebElement badge = wait.until(ExpectedConditions.visibilityOfElementLocated(bigMissileBadgeLocator));
        String digits = badge.getText().replaceAll("\\D+", "");
        return digits.isEmpty() ? 0 : Integer.parseInt(digits);
    }

    /** Clica no botão do míssil grande durante a vez do jogador e confirma que fica selecionado. */
    public void selectBigMissile() {
        waitForMyTurn();
        WebElement bigBtn = wait.until(ExpectedConditions.elementToBeClickable(bigMissileButtonLocator));
        bigBtn.click();
        wait.until(d -> isBigMissileSelected());
    }

    /** Tenta clicar no botão do míssil grande mesmo quando o contador está a zero. */
    public void tryClickBigMissileWhenEmpty() {
        waitForMyTurn();
        WebElement bigBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(bigMissileButtonLocator));
        if (bigBtn.isEnabled()) {
            try {
                bigBtn.click();
            } catch (Exception ignored) {
                // O botão pode ignorar ou bloquear cliques quando o contador está a 0
            }
        }
    }

    /**
     * Dispara na casa indicada da grelha adversária e aguarda que fique marcada.
     * Caso o disparo passe a vez ao robot, aguarda que o robot jogue antes de devolver controlo.
     *
     * @param row linha (0 a 9)
     * @param col coluna (0 a 9)
     */
    public void fireAtOpponentCell(int row, int col) {
        waitForMyTurn();
        int myMarkersBefore = countMarkersOnMyBoard();
        WebElement board = driver.findElements(boardsLocator).get(OPPONENT_BOARD);
        WebElement cell = board.findElement(By.cssSelector(String.format("td.cell-%d-%d", row, col)));
        cell.click();
        try {
            WebDriverWait initialWait = new WebDriverWait(driver, Duration.ofMillis(1500));
            initialWait.until(d -> isOpponentCellMarked(row, col));
        } catch (TimeoutException ignored) {
            waitForMyTurn();
            WebElement retryCell = driver.findElements(boardsLocator).get(OPPONENT_BOARD)
                    .findElement(By.cssSelector(String.format("td.cell-%d-%d", row, col)));
            retryCell.click();
            wait.until(d -> isOpponentCellMarked(row, col));
        }

        // Aguarda que a animação termine e, se a vez tiver passado ao robot, espera pela jogada dele
        try {
            WebDriverWait settleWait = new WebDriverWait(driver, Duration.ofSeconds(2));
            settleWait.until(d -> !isMyTurnNow() || countMarkersOnMyBoard() > myMarkersBefore);
            wait.until(d -> countMarkersOnMyBoard() > myMarkersBefore);
            waitForMyTurn();
        } catch (TimeoutException ignored) {
            // Foi acerto: a vez permanece com o jogador
        }
    }

    /**
     * Verifica se uma casa na grelha adversária está marcada com acerto ou falhanço.
     *
     * @param row linha (0 a 9)
     * @param col coluna (0 a 9)
     * @return {@code true} se a casa contiver {@code .hit} ou {@code .no-hit}
     */
    public boolean isOpponentCellMarked(int row, int col) {
        WebElement board = driver.findElements(boardsLocator).get(OPPONENT_BOARD);
        WebElement cell = board.findElement(By.cssSelector(String.format("td.cell-%d-%d", row, col)));
        return !cell.findElements(By.cssSelector(".hit, .no-hit")).isEmpty();
    }

    /**
     * Verifica se uma casa interior e as suas 4 adjacentes (cruz) foram todas marcadas.
     *
     * @param row linha interior (1 a 8)
     * @param col coluna interior (1 a 8)
     * @return {@code true} se as 5 casas em cruz estiverem marcadas
     */
    public boolean isFiveCrossMarked(int row, int col) {
        try {
            WebDriverWait crossWait = new WebDriverWait(driver, Duration.ofSeconds(3));
            crossWait.until(d -> hasFiveCrossClasses(row, col));
            return true;
        } catch (TimeoutException e) {
            return hasFiveCrossClasses(row, col);
        }
    }

    private boolean hasFiveCrossClasses(int row, int col) {
        return isOpponentCellMarked(row, col)
                && isOpponentCellMarked(row - 1, col)
                && isOpponentCellMarked(row + 1, col)
                && isOpponentCellMarked(row, col - 1)
                && isOpponentCellMarked(row, col + 1);
    }

    /**
     * Devolve um resumo textual das células marcadas na vizinhança 3x3 de uma casa para diagnóstico.
     *
     * @param row linha central (1 a 8)
     * @param col coluna central (1 a 8)
     * @return representação das células marcadas à volta de {@code (row, col)}
     */
    public String getMarkedNeighborhoodSummary(int row, int col) {
        StringBuilder sb = new StringBuilder();
        for (int r = row - 1; r <= row + 1; r++) {
            for (int c = col - 1; c <= col + 1; c++) {
                if (isOpponentCellMarked(r, c)) {
                    sb.append(String.format("(%d,%d) ", r, c));
                }
            }
        }
        return sb.toString().trim();
    }
}