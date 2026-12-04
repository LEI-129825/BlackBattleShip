package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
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
import java.util.Locale;
import java.util.stream.Collectors;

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
    private final WebDriverWait roomWait;

    private List<String> myBoardBaseline = List.of();

    private final By acceptCookiesButton = By.cssSelector(
            "button.fc-cta-consent, .fc-consent-root button.fc-primary-button, button[aria-label='Consent']");
    private final By playVsRobotButton = By.xpath("//button[contains(normalize-space(.), 'Play vs robot')]");
    private final By nicknameInput = By.cssSelector("app-guest-registration-dialog input[type='text'], input[type='text']");
    private final By continueButton = By.cssSelector("app-guest-registration-dialog button[type='submit']");
    private final By continueButtonFallback = By.xpath("//button[contains(normalize-space(.), 'Continue')]");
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
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.roomWait = new WebDriverWait(driver, Duration.ofSeconds(35));
    }

    /** Abre a página principal do Battleship. */
    public void open() {
        driver.get(URL);
    }

    /** Fecha a janela de consentimento de cookies caso esteja visível. */
    public void acceptCookiesIfPresent() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(2));
            WebElement btn = shortWait.until(ExpectedConditions.elementToBeClickable(acceptCookiesButton));
            clickElement(btn);
            new WebDriverWait(driver, Duration.ofSeconds(2))
                    .until(d -> d.findElements(acceptCookiesButton).stream().noneMatch(WebElement::isDisplayed));
        } catch (TimeoutException ignored) {
            // O banner de cookies pode não surgir em todas as execuções
        }
    }

    private void dismissCookiesIfPresent() {
        for (WebElement btn : driver.findElements(acceptCookiesButton)) {
            try {
                if (btn.isDisplayed()) {
                    clickElement(btn);
                    sleepSilently(200);
                }
            } catch (Exception ignored) {
                // Ignora se o banner desaparecer durante a verificação
            }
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
        myBoardBaseline = List.of();
        waitForDocumentReady();

        for (int attempt = 0; attempt < 3; attempt++) {
            if (isInGameRoom() || isNicknameDialogVisible()) {
                break;
            }
            dismissCookiesIfPresent();
            WebElement playBtn = wait.until(ExpectedConditions.elementToBeClickable(playVsRobotButton));
            clickElement(playBtn);
            try {
                new WebDriverWait(driver, Duration.ofSeconds(5)).until(d -> {
                    dismissCookiesIfPresent();
                    return isInGameRoom() || isNicknameDialogVisible();
                });
                break;
            } catch (TimeoutException ignored) {
                // O primeiro clique pode perder-se enquanto a página termina de hidratar
            }
        }

        if (!isInGameRoom()) {
            dismissCookiesIfPresent();
            WebElement input = wait.until(d -> d.findElements(nicknameInput).stream()
                    .filter(el -> el.isDisplayed() && el.isEnabled())
                    .findFirst()
                    .orElse(null));
            sleepSilently(250);
            try {
                input.click();
                input.clear();
                input.sendKeys(nickname);
            } catch (ElementNotInteractableException e) {
                setInputValueViaJs(input, nickname);
            }

            if (!nickname.equals(input.getAttribute("value"))) {
                setInputValueViaJs(input, nickname);
            }

            By submitLocator = !driver.findElements(continueButton).isEmpty() ? continueButton : continueButtonFallback;
            wait.ignoring(StaleElementReferenceException.class).until(d ->
                    isInGameRoom() || d.findElements(submitLocator).stream()
                            .anyMatch(el -> el.isDisplayed() && el.isEnabled()));

            for (int attempt = 0; attempt < 3; attempt++) {
                if (isInGameRoom()) {
                    break;
                }
                dismissCookiesIfPresent();
                List<WebElement> buttons = driver.findElements(submitLocator);
                if (!buttons.isEmpty() && buttons.get(0).isDisplayed() && buttons.get(0).isEnabled()) {
                    clickElement(buttons.get(0));
                }
                try {
                    new WebDriverWait(driver, Duration.ofSeconds(6))
                            .until(ExpectedConditions.urlContains("/en/r/"));
                    break;
                } catch (TimeoutException ignored) {
                    // O clique em Continue pode perder-se durante a transição
                }
            }
        }

        roomWait.until(ExpectedConditions.urlContains("/en/r/"));
        roomWait.ignoring(StaleElementReferenceException.class).until(d -> {
            dismissCookiesIfPresent();
            List<WebElement> boards = d.findElements(boardsLocator);
            return boards.size() >= 2
                    && boards.get(MY_BOARD).findElements(By.tagName("td")).size() >= 100
                    && boards.get(OPPONENT_BOARD).findElements(By.tagName("td")).size() >= 100;
        });

        sleepSilently(400);
        myBoardBaseline = snapshotBoardCells(MY_BOARD);
        waitForMyTurn();
    }

    private void waitForDocumentReady() {
        try {
            wait.until(d -> "complete".equals(
                    ((JavascriptExecutor) d).executeScript("return document.readyState")));
        } catch (Exception ignored) {
            // Prossegue mesmo se readyState não responder
        }
    }

    private boolean isInGameRoom() {
        String url = driver.getCurrentUrl();
        return url != null && url.contains("/en/r/");
    }

    private boolean isNicknameDialogVisible() {
        return driver.findElements(nicknameInput).stream().anyMatch(WebElement::isDisplayed);
    }

    private void setInputValueViaJs(WebElement input, String value) {
        ((JavascriptExecutor) driver).executeScript(
                "const el = arguments[0];"
                        + "Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set.call(el, arguments[1]);"
                        + "el.dispatchEvent(new Event('input', { bubbles: true }));"
                        + "el.dispatchEvent(new Event('change', { bubbles: true }));",
                input, value);
    }

    /** Aguarda até que seja a vez do jogador e a grelha adversária esteja interativa. */
    public void waitForMyTurn() {
        final long startMs = System.currentTimeMillis();
        final int[] lastMyMarkers = { countMarkersOnMyBoard() };
        final long[] lastBoardChangeMs = { startMs };

        roomWait.ignoring(StaleElementReferenceException.class).until(d -> {
            dismissCookiesIfPresent();
            if (isGameOver()) {
                return true;
            }
            long now = System.currentTimeMillis();
            int currentMarkers = countMarkersOnMyBoard();
            if (currentMarkers != lastMyMarkers[0]) {
                lastMyMarkers[0] = currentMarkers;
                lastBoardChangeMs[0] = now;
            }
            if (isOpponentBoardBlocked()) {
                return false;
            }
            if (hasAttackPrompt()) {
                return (now - lastBoardChangeMs[0]) >= 600 || (now - startMs) >= 1200;
            }
            return (currentMarkers > 0 && (now - lastBoardChangeMs[0]) >= 2000)
                    || ((now - startMs) >= 6500 && (now - lastBoardChangeMs[0]) >= 2000);
        });
    }

    /**
     * Indica se é neste momento a vez do jogador.
     *
     * @return {@code true} se o indicador de turno apresentar mensagem de ataque e a grelha estiver ativa
     */
    public boolean isMyTurnNow() {
        return hasAttackPrompt() && !isOpponentBoardBlocked();
    }

    private boolean hasAttackPrompt() {
        List<WebElement> elements = driver.findElements(attackTextLocator);
        for (WebElement el : elements) {
            try {
                if (!el.isDisplayed()) {
                    continue;
                }
                String text = el.getText();
                if (text == null || text.isBlank()) {
                    text = el.getAttribute("textContent");
                }
                if (text != null) {
                    String lower = text.trim().toLowerCase(Locale.ROOT);
                    if (lower.contains("attack") || lower.contains("your turn")
                            || lower.contains("ataca") || lower.contains("sua vez")
                            || lower.contains("tua vez")) {
                        return true;
                    }
                }
            } catch (StaleElementReferenceException ignored) {
                // Elemento re-renderizado; tenta na próxima iteração
            }
        }
        return false;
    }

    private boolean isOpponentBoardBlocked() {
        try {
            List<WebElement> boards = driver.findElements(boardsLocator);
            if (boards.size() <= OPPONENT_BOARD) {
                return true;
            }
            WebElement opponentBoard = boards.get(OPPONENT_BOARD);
            if (!opponentBoard.isDisplayed()) {
                return true;
            }
            Boolean blocked = (Boolean) ((JavascriptExecutor) driver).executeScript(
                    "const board = arguments[0];"
                            + "let cur = board;"
                            + "for (let i = 0; i < 4 && cur && cur.tagName !== 'BODY'; i++) {"
                            + "  const cls = (cur.className || '').toString().toLowerCase();"
                            + "  const style = window.getComputedStyle(cur);"
                            + "  if (cls.includes('disabled') || cls.includes('inactive') || cls.includes('waiting')"
                            + "      || cls.includes('not-your-turn') || style.pointerEvents === 'none'"
                            + "      || cur.hasAttribute('disabled')) {"
                            + "    return true;"
                            + "  }"
                            + "  cur = cur.parentElement;"
                            + "}"
                            + "const cell = board.querySelector('td.cell-4-4, td.cell-0-0, td');"
                            + "if (cell) {"
                            + "  const rect = cell.getBoundingClientRect();"
                            + "  if (rect.width > 0 && rect.height > 0) {"
                            + "    const cx = rect.left + rect.width / 2;"
                            + "    const cy = rect.top + rect.height / 2;"
                            + "    if (cx >= 0 && cy >= 0 && cx <= window.innerWidth && cy <= window.innerHeight) {"
                            + "      const topEl = document.elementFromPoint(cx, cy);"
                            + "      if (topEl && !board.contains(topEl)) {"
                            + "        return true;"
                            + "      }"
                            + "    }"
                            + "  }"
                            + "}"
                            + "return false;",
                    opponentBoard);
            return Boolean.TRUE.equals(blocked);
        } catch (Exception e) {
            return false;
        }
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
            WebDriverWait turnWait = new WebDriverWait(driver, Duration.ofSeconds(12));
            turnWait.ignoring(StaleElementReferenceException.class)
                    .until(d -> !isMyTurnNow()
                            || countMarkersOnMyBoard() > previousMarkers
                            || isGameOver());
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
        return isOpponentCellHitFire(row, col) || isOpponentCellMiss(row, col);
    }

    /**
     * Verifica se uma casa na grelha adversária mostra o marcador de acerto/fogo.
     *
     * @param row linha (0 a 9)
     * @param col coluna (0 a 9)
     * @return {@code true} se contiver {@code .hit}
     */
    public boolean isOpponentCellHitFire(int row, int col) {
        List<WebElement> boards = driver.findElements(boardsLocator);
        if (boards.size() <= OPPONENT_BOARD) {
            return false;
        }
        List<WebElement> cells = boards.get(OPPONENT_BOARD)
                .findElements(By.cssSelector(String.format("td.cell-%d-%d", row, col)));
        if (cells.isEmpty()) {
            return false;
        }
        WebElement cell = cells.get(0);
        String cellClass = cell.getAttribute("class");
        if (cellClass != null && cellClass.contains("hit") && !cellClass.contains("no-hit")) {
            return true;
        }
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
        List<WebElement> boards = driver.findElements(boardsLocator);
        if (boards.size() <= OPPONENT_BOARD) {
            return false;
        }
        List<WebElement> cells = boards.get(OPPONENT_BOARD)
                .findElements(By.cssSelector(String.format("td.cell-%d-%d", row, col)));
        if (cells.isEmpty()) {
            return false;
        }
        WebElement cell = cells.get(0);
        String cellClass = cell.getAttribute("class");
        if (cellClass != null && cellClass.contains("no-hit")) {
            return true;
        }
        return !cell.findElements(By.cssSelector(".no-hit")).isEmpty();
    }

    /**
     * Conta quantos marcadores de disparo existem na própria grelha do jogador.
     * Combina seletores {@code .hit, .no-hit} com deteção de novos marcadores face ao estado inicial.
     *
     * @return número de casas atingidas pelo adversário na grelha do jogador
     */
    public int countMarkersOnMyBoard() {
        List<WebElement> boards = driver.findElements(boardsLocator);
        if (boards.size() <= MY_BOARD) {
            return 0;
        }
        WebElement myBoard = boards.get(MY_BOARD);
        int cssMarkers = myBoard.findElements(By.cssSelector(".hit, .no-hit")).size();
        if (myBoardBaseline.isEmpty()) {
            return cssMarkers;
        }
        int domChanges = countBoardChangesAgainstBaseline(myBoard, myBoardBaseline);
        return Math.max(cssMarkers, domChanges);
    }

    private int countOpponentMarkers() {
        List<WebElement> boards = driver.findElements(boardsLocator);
        if (boards.size() <= OPPONENT_BOARD) {
            return 0;
        }
        return boards.get(OPPONENT_BOARD).findElements(By.cssSelector(".hit, .no-hit")).size();
    }

    @SuppressWarnings("unchecked")
    private List<String> snapshotBoardCells(int boardIndex) {
        try {
            List<WebElement> boards = driver.findElements(boardsLocator);
            if (boards.size() <= boardIndex) {
                return List.of();
            }
            Object result = ((JavascriptExecutor) driver).executeScript(
                    "const cells = arguments[0].querySelectorAll('td[class*=\"cell-\"]');"
                            + "const list = cells.length >= 100 ? cells : arguments[0].querySelectorAll('td');"
                            + "return Array.from(list, td => td.childElementCount + '|' + (td.className || ''));",
                    boards.get(boardIndex));
            if (result instanceof List<?> list) {
                return list.stream().map(String::valueOf).collect(Collectors.toList());
            }
        } catch (Exception ignored) {
            // Ignora erro transitório durante re-renderização
        }
        return List.of();
    }

    private int countBoardChangesAgainstBaseline(WebElement board, List<String> baseline) {
        try {
            Object result = ((JavascriptExecutor) driver).executeScript(
                    "const cells = arguments[0].querySelectorAll('td[class*=\"cell-\"]');"
                            + "const list = cells.length >= 100 ? cells : arguments[0].querySelectorAll('td');"
                            + "const baseline = arguments[1];"
                            + "let changes = 0;"
                            + "const len = Math.min(list.length, baseline.length);"
                            + "for (let i = 0; i < len; i++) {"
                            + "  const parts = String(baseline[i]).split('|');"
                            + "  const initCount = parseInt(parts[0], 10) || 0;"
                            + "  const initClass = parts.slice(1).join('|');"
                            + "  const curCount = list[i].childElementCount;"
                            + "  const curClass = list[i].className || '';"
                            + "  if (curCount > initCount) {"
                            + "    changes += (curCount - initCount);"
                            + "  } else if (curClass !== initClass) {"
                            + "    changes += 1;"
                            + "  }"
                            + "}"
                            + "return changes;",
                    board, baseline);
            if (result instanceof Number n) {
                return n.intValue();
            }
        } catch (Exception ignored) {
            // Ignora erro transitório durante re-renderização
        }
        return 0;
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
        long deadline = System.currentTimeMillis() + 18_000L;
        while (System.currentTimeMillis() < deadline) {
            dismissCookiesIfPresent();
            if (isGameOver()) {
                throw new IllegalStateException("A partida terminou antes de concluir o disparo.");
            }
            if (isOpponentBoardBlocked() || !hasAttackPrompt()) {
                sleepSilently(200);
                continue;
            }
            long attemptStart = System.currentTimeMillis();
            try {
                getCell(OPPONENT_BOARD, row, col).click();
            } catch (ElementClickInterceptedException | StaleElementReferenceException ignored) {
                dismissCookiesIfPresent();
                sleepSilently(200);
                continue;
            }

            long pollEnd = Math.min(deadline, attemptStart + 1_500L);
            while (System.currentTimeMillis() < pollEnd) {
                if (isOpponentCellMarked(row, col)) {
                    return System.currentTimeMillis() - attemptStart;
                }
                sleepSilently(80);
            }
        }
        throw new TimeoutException("A casa (" + row + "," + col + ") não recebeu marcador. "
                + describeOpponentCell(row, col));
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
        StringBuilder diagnostics = new StringBuilder();

        for (int attempt = 0; attempt < 3; attempt++) {
            int shots = 0;
            int robotTimeouts = 0;
            int lastRow = -1;
            int lastCol = -1;
            try {
                waitForMyTurn();
                for (int[] pos : targets) {
                    int r = pos[0];
                    int c = pos[1];
                    if (isGameOver()) {
                        throw new IllegalStateException("Partida terminada antes de obter acerto.");
                    }
                    if (!isOpponentCellMarked(r, c)) {
                        lastRow = r;
                        lastCol = c;
                        int myMarkersBefore = countMarkersOnMyBoard();
                        long elapsed = fireAndMeasureResponseMs(r, c);
                        shots++;
                        if (isOpponentCellHitFire(r, c)) {
                            return new long[]{r, c, elapsed};
                        }
                        if (isOpponentCellMiss(r, c)) {
                            if (!waitForRobotTurnQuick(myMarkersBefore)) {
                                robotTimeouts++;
                            }
                            waitForMyTurn();
                        }
                    }
                }
                diagnostics.append(String.format(
                        "[tentativa=%d concluida sem acerto: shots=%d, robotTimeouts=%d, myMarkers=%d, oppMarkers=%d, lastCell=(%d,%d) %s] ",
                        attempt, shots, robotTimeouts, countMarkersOnMyBoard(), countOpponentMarkers(),
                        lastRow, lastCol, lastRow >= 0 ? describeOpponentCell(lastRow, lastCol) : "nenhuma"));
            } catch (IllegalStateException gameEnded) {
                diagnostics.append(String.format(
                        "[tentativa=%d terminou: shots=%d, robotTimeouts=%d, myMarkers=%d, oppMarkers=%d, motivo=%s] ",
                        attempt, shots, robotTimeouts, countMarkersOnMyBoard(), countOpponentMarkers(),
                        gameEnded.getMessage()));
                open();
                acceptCookiesIfPresent();
                startRobotGame(DEFAULT_NICKNAME);
            }
        }
        throw new AssertionError("Não foi encontrado nenhum navio adversário na grelha. Diagnóstico: " + diagnostics);
    }

    private boolean waitForRobotTurnQuick(int previousMarkers) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> countMarkersOnMyBoard() > previousMarkers || isGameOver());
            return countMarkersOnMyBoard() > previousMarkers;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Dispara sequencialmente nas casas livres da grelha adversária até obter um falhanço ({@code .no-hit}).
     *
     * @return array {@code [row, col, elapsedMs]} da casa onde ocorreu o falhanço
     */
    public long[] fireUntilMiss() {
        waitForMyTurn();
        for (int r = 0; r < 10; r++) {
            for (int c = 0; c < 10; c++) {
                if (isGameOver()) {
                    throw new IllegalStateException("Partida terminada antes de obter falhanço.");
                }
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
            roomWait.ignoring(StaleElementReferenceException.class)
                    .until(d -> countMarkersOnMyBoard() > previousMarkers || isGameOver());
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

    private String describeOpponentCell(int row, int col) {
        try {
            List<WebElement> boards = driver.findElements(boardsLocator);
            if (boards.size() <= OPPONENT_BOARD) {
                return "sem tabuleiro adversário";
            }
            WebElement cell = boards.get(OPPONENT_BOARD)
                    .findElement(By.cssSelector(String.format("td.cell-%d-%d", row, col)));
            return "class='" + cell.getAttribute("class") + "', html='" + cell.getAttribute("innerHTML") + "'";
        } catch (Exception ex) {
            return "erro=" + ex.getMessage();
        }
    }

    private void clickElement(WebElement element) {
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    private void sleepSilently(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}