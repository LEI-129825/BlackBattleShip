package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Page Object Class da user story US9 – Ver o resultado do disparo.
 * <p>
 * Encapsula o início de partida contra o robot, a execução de disparos na grelha
 * adversária, a verificação dos marcadores visuais de acerto ({@code .hit} / {@code .hit.fire})
 * e falhanço ({@code .no-hit}), a gestão de turnos e o registo dos disparos do robot.
 * </p>
 */
public class UserStory9 {

    private static final String URL = "https://papergames.io/en/battleship";
    private static final String DEFAULT_NICKNAME = "TesteJoaoUS9";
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
    private final By gameOverButtonsLocator = By.xpath(
            "//button[contains(normalize-space(.), 'Play again') or contains(normalize-space(.), 'Rematch')]");

    /**
     * Constrói o Page Object para a US9.
     *
     * @param driver instância ativa do {@link WebDriver}
     */
    public UserStory9(WebDriver driver) {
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
     * Inicia uma partida contra o robot como convidado e aguarda pelas duas grelhas.
     * Se o nickname já estiver guardado em {@code localStorage} na mesma sessão,
     * salta diretamente para a sala de jogo sem preencher o diálogo.
     *
     * @param nickname nome do jogador a inserir no diálogo "Who are you?"
     */
    public void startRobotGame(String nickname) {
        wait.until(ExpectedConditions.elementToBeClickable(playVsRobotButton)).click();
        wait.until(d -> d.getCurrentUrl().contains("/en/r/")
                || d.findElements(nicknameInput).stream().anyMatch(WebElement::isDisplayed));

        if (!driver.getCurrentUrl().contains("/en/r/")) {
            WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(nicknameInput));
            input.clear();
            input.sendKeys(nickname);
            wait.until(ExpectedConditions.elementToBeClickable(continueButton)).click();
        }

        wait.until(ExpectedConditions.urlContains("/en/r/"));
        wait.until(d -> d.findElements(boardsLocator).size() >= 2
                && d.findElements(boardsLocator).get(OPPONENT_BOARD).findElements(By.tagName("td")).size() >= 100);
    }

    /** Aguarda até que seja a vez do jogador ({@code .attack-text} visível com "Attack your opponent!"). */
    public void waitForMyTurn() {
        wait.until(d -> isMyTurnNow() || isGameOver());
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
     * Verifica se a partida já terminou (botões de fim de jogo visíveis).
     *
     * @return {@code true} se a partida tiver terminado
     */
    public boolean isGameOver() {
        return driver.findElements(gameOverButtonsLocator).stream()
                .anyMatch(WebElement::isDisplayed);
    }

    /**
     * Aguarda que a vez passe para o adversário após um falhanço.
     *
     * @param previousMarkers contagem de marcadores na grelha do jogador antes do disparo
     * @return {@code true} se o turno passar para o adversário ou se este já tiver disparado
     */
    public boolean waitForOpponentTurn(int previousMarkers) {
        try {
            WebDriverWait turnWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            turnWait.until(d -> !isMyTurnNow() || countMarkersOnMyBoard() > previousMarkers);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Obtém o elemento {@code td} de uma casa específica de uma das grelhas.
     *
     * @param boardIndex {@link #MY_BOARD} ou {@link #OPPONENT_BOARD}
     * @param row        linha (0 a 9)
     * @param col        coluna (0 a 9)
     * @return {@link WebElement} da célula
     */
    public WebElement getCell(int boardIndex, int row, int col) {
        WebElement board = driver.findElements(boardsLocator).get(boardIndex);
        return board.findElement(By.cssSelector(String.format("td.cell-%d-%d", row, col)));
    }

    /**
     * Verifica se uma casa na grelha adversária já possui marcador de acerto ou falhanço.
     *
     * @param row linha (0 a 9)
     * @param col coluna (0 a 9)
     * @return {@code true} se a casa já tiver sido atingida
     */
    public boolean isOpponentCellMarked(int row, int col) {
        WebElement cell = getCell(OPPONENT_BOARD, row, col);
        return !cell.findElements(By.cssSelector(".hit, .no-hit")).isEmpty();
    }

    /**
     * Verifica se uma casa na grelha adversária mostra o marcador de acerto/fogo.
     *
     * @param row linha (0 a 9)
     * @param col coluna (0 a 9)
     * @return {@code true} se contiver {@code .hit}
     */
    public boolean isOpponentCellHitFire(int row, int col) {
        WebElement cell = getCell(OPPONENT_BOARD, row, col);
        return !cell.findElements(By.cssSelector(".hit")).isEmpty();
    }

    /**
     * Verifica se uma casa na grelha adversária mostra o marcador de falhanço.
     *
     * @param row linha (0 a 9)
     * @param col coluna (0 a 9)
     * @return {@code true} se contiver {@code .no-hit}
     */
    public boolean isOpponentCellMiss(int row, int col) {
        WebElement cell = getCell(OPPONENT_BOARD, row, col);
        return !cell.findElements(By.cssSelector(".no-hit")).isEmpty();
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
     * Dispara na casa indicada, aguarda pelo resultado e devolve o tempo de resposta em milissegundos.
     * Repete o clique caso o robot ainda esteja a concluir jogadas consecutivas após acerto.
     *
     * @param row linha (0 a 9)
     * @param col coluna (0 a 9)
     * @return tempo decorrido até surgir {@code .hit} ou {@code .no-hit}, em ms
     */
    public long fireAndMeasureResponseMs(int row, int col) {
        long deadline = System.currentTimeMillis() + 12_000L;
        while (System.currentTimeMillis() < deadline) {
            if (isGameOver()) {
                throw new IllegalStateException("A partida terminou antes de concluir o disparo.");
            }
            if (!isMyTurnNow()) {
                sleepSilently(200);
                continue;
            }
            long attemptStart = System.currentTimeMillis();
            try {
                getCell(OPPONENT_BOARD, row, col).click();
            } catch (ElementClickInterceptedException | StaleElementReferenceException ignored) {
                sleepSilently(200);
                continue;
            }

            long pollEnd = Math.min(deadline, attemptStart + 1_000L);
            while (System.currentTimeMillis() < pollEnd) {
                if (isOpponentCellMarked(row, col)) {
                    return System.currentTimeMillis() - attemptStart;
                }
                sleepSilently(100);
            }
        }
        throw new TimeoutException("A casa (" + row + "," + col + ") não recebeu marcador dentro do tempo limite.");
    }

    /**
     * Dispara em padrão de xadrez distribuído pela grelha adversária até obter um acerto,
     * aguardando pelo turno do robot sempre que ocorrer um falhanço intermédio.
     * Reinicia a partida automaticamente caso o robot vença antes de ocorrer um acerto.
     *
     * @return array {@code [row, col, elapsedMs]} da casa onde ocorreu o acerto
     */
    public long[] fireUntilHit() {
        List<int[]> targets = buildSpreadCheckerboardTargets();

        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                for (int[] pos : targets) {
                    int r = pos[0];
                    int c = pos[1];
                    if (isGameOver()) {
                        throw new IllegalStateException("Partida terminada antes de obter acerto.");
                    }
                    if (!isOpponentCellMarked(r, c)) {
                        int myMarkersBefore = countMarkersOnMyBoard();
                        long elapsed = fireAndMeasureResponseMs(r, c);
                        if (isOpponentCellHitFire(r, c)) {
                            return new long[]{r, c, elapsed};
                        }
                        if (isOpponentCellMiss(r, c)) {
                            waitForRobotShotOnMyBoard(myMarkersBefore);
                            waitForMyTurn();
                        }
                    }
                }
            } catch (IllegalStateException gameEnded) {
                open();
                startRobotGame(DEFAULT_NICKNAME);
            }
        }
        throw new AssertionError("Não foi encontrado nenhum navio adversário na grelha.");
    }

    /**
     * Dispara sequencialmente nas casas livres da grelha adversária até obter um falhanço ({@code .no-hit}).
     *
     * @return array {@code [row, col, elapsedMs]} da casa onde ocorreu o falhanço
     */
    public long[] fireUntilMiss() {
        for (int r = 0; r < 10; r++) {
            for (int c = 0; c < 10; c++) {
                if (!isOpponentCellMarked(r, c)) {
                    long elapsed = fireAndMeasureResponseMs(r, c);
                    if (isOpponentCellMiss(r, c)) {
                        return new long[]{r, c, elapsed};
                    }
                }
            }
        }
        throw new AssertionError("Não foi obtido nenhum falhanço na grelha adversária.");
    }

    /**
     * Aguarda que o adversário efetue pelo menos um disparo sobre a grelha do jogador.
     *
     * @param previousMarkers contagem de marcadores antes da passagem de turno
     * @return {@code true} se a grelha do jogador receber um novo marcador de acerto ou falhanço
     */
    public boolean waitForRobotShotOnMyBoard(int previousMarkers) {
        try {
            wait.until(d -> countMarkersOnMyBoard() > previousMarkers || isGameOver());
            return countMarkersOnMyBoard() > previousMarkers;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Devolve todas as células da grelha adversária.
     *
     * @return lista de todas as células {@code td} da grelha adversária
     */
    public List<WebElement> getAllOpponentCells() {
        return driver.findElements(boardsLocator).get(OPPONENT_BOARD).findElements(By.tagName("td"));
    }

    private List<int[]> buildSpreadCheckerboardTargets() {
        List<int[]> targets = new ArrayList<>();
        for (int r = 0; r < 10; r++) {
            for (int c = 0; c < 10; c++) {
                targets.add(new int[]{r, c});
            }
        }
        targets.sort(Comparator
                .comparingInt((int[] p) -> (p[0] + p[1]) % 2)
                .thenComparingInt(p -> (p[0] * 3 + p[1]) % 5)
                .thenComparingDouble(p -> Math.abs(p[0] - 4.5) + Math.abs(p[1] - 4.5)));
        return targets;
    }

    private void sleepSilently(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}