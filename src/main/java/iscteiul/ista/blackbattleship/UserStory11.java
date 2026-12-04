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
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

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
    private final WebDriverWait roomWait;

    private final By acceptCookiesButton = By.cssSelector(
            "button.fc-cta-consent, .fc-consent-root button.fc-primary-button, button[aria-label='Consent']");
    private final By playVsRobotButton = By.xpath("//button[contains(normalize-space(.), 'Play vs robot')]");
    private final By nicknameInput = By.cssSelector("app-guest-registration-dialog input[type='text']");
    private final By continueButton = By.cssSelector("app-guest-registration-dialog button[type='submit']");
    private final By boardsLocator = By.cssSelector("table.table-board");
    private final By attackTextLocator = By.cssSelector(".attack-text");
    private final By weaponButtonsLocator = By.cssSelector("button.weapon-button");
    private final By bigMissileButtonLocator = By.cssSelector(".weapon-button:nth-child(2)");
    private final By gameOverButtonsLocator = By.xpath(
            "//button[contains(normalize-space(.), 'Play again') or contains(normalize-space(.), 'Rematch')]");

    /**
     * Constrói o Page Object para a US11.
     *
     * @param driver instância ativa do {@link WebDriver}
     */
    public UserStory11(WebDriver driver) {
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
            WebDriverWait cookieWait = new WebDriverWait(driver, Duration.ofSeconds(2));
            WebElement btn = cookieWait.until(ExpectedConditions.elementToBeClickable(acceptCookiesButton));
            clickElement(btn);
            new WebDriverWait(driver, Duration.ofSeconds(2))
                    .until(d -> d.findElements(acceptCookiesButton).stream().noneMatch(WebElement::isDisplayed));
        } catch (TimeoutException ignored) {
            // O banner de cookies pode não surgir ou surgir mais tarde
        }
    }

    /** Fecha de imediato o banner de cookies caso tenha surgido tardiamente. */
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
     * Inicia uma partida contra o robot como convidado e aguarda pelas grelhas e armas.
     *
     * @param nickname nome do jogador a inserir no diálogo "Who are you?"
     */
    public void startRobotGame(String nickname) {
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

            wait.ignoring(StaleElementReferenceException.class).until(d ->
                    isInGameRoom() || d.findElements(continueButton).stream()
                            .anyMatch(el -> el.isDisplayed() && el.isEnabled()));

            for (int attempt = 0; attempt < 3; attempt++) {
                if (isInGameRoom()) {
                    break;
                }
                dismissCookiesIfPresent();
                List<WebElement> buttons = driver.findElements(continueButton);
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
                    && boards.get(OPPONENT_BOARD).findElements(By.tagName("td")).size() >= 100
                    && !d.findElements(weaponButtonsLocator).isEmpty()
                    && !d.findElements(bigMissileButtonLocator).isEmpty()
                    && d.findElement(bigMissileButtonLocator).isDisplayed();
        });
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

    /**
     * Aguarda até que seja a vez do jogador ({@code .attack-text} ou estabilização após turno do robot
     * com grelha adversária desbloqueada).
     */
    public void waitForMyTurn() {
        final long waitStartMs = System.currentTimeMillis();
        final int[] lastMyMarkers = { countMarkersOnMyBoard() };
        final List<String>[] lastMySnapshot = new List[] { snapshotBoardCellSignatures(MY_BOARD) };
        final long[] lastBoardChangeMs = { waitStartMs };

        try {
            roomWait.ignoring(StaleElementReferenceException.class).until(d -> {
                dismissCookiesIfPresent();
                if (isGameOver()) {
                    throw new IllegalStateException("A partida terminou enquanto se aguardava pela vez do jogador.");
                }
                if (hasAttackPrompt()) {
                    return true;
                }

                long now = System.currentTimeMillis();
                int currentMyMarkers = countMarkersOnMyBoard();
                List<String> currentSnapshot = snapshotBoardCellSignatures(MY_BOARD);
                if (currentMyMarkers != lastMyMarkers[0] || !currentSnapshot.equals(lastMySnapshot[0])) {
                    lastMyMarkers[0] = currentMyMarkers;
                    lastMySnapshot[0] = currentSnapshot;
                    lastBoardChangeMs[0] = now;
                }

                long quietMs = now - lastBoardChangeMs[0];
                long elapsedMs = now - waitStartMs;
                boolean robotShotAndSettled = currentMyMarkers > 0 && quietMs >= 2000;
                boolean promptMissingFallback = elapsedMs >= 6500 && quietMs >= 2000;

                return (robotShotAndSettled || promptMissingFallback) && !isOpponentBoardBlocked();
            });
        } catch (TimeoutException e) {
            throw new TimeoutException(
                    "Timeout à espera da vez do jogador. Estado: " + buildTurnDiagnosticState(), e);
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
     * Indica se é neste momento a vez do jogador.
     *
     * @return {@code true} se o indicador de turno apresentar mensagem de ataque
     */
    public boolean isMyTurnNow() {
        return hasAttackPrompt();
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
     * Conta quantos marcadores de disparo existem na própria grelha do jogador.
     *
     * @return número de casas atingidas pelo adversário na grelha do jogador
     */
    public int countMarkersOnMyBoard() {
        List<WebElement> boards = driver.findElements(boardsLocator);
        if (boards.size() <= MY_BOARD) {
            return 0;
        }
        return boards.get(MY_BOARD).findElements(By.cssSelector(".hit, .no-hit")).size();
    }

    private int countOpponentMarkers() {
        List<WebElement> boards = driver.findElements(boardsLocator);
        if (boards.size() <= OPPONENT_BOARD) {
            return 0;
        }
        return boards.get(OPPONENT_BOARD).findElements(By.cssSelector(".hit, .no-hit")).size();
    }

    private int countOpponentHits() {
        List<WebElement> boards = driver.findElements(boardsLocator);
        if (boards.size() <= OPPONENT_BOARD) {
            return 0;
        }
        return boards.get(OPPONENT_BOARD).findElements(By.cssSelector(".hit")).size();
    }

    @SuppressWarnings("unchecked")
    private List<String> snapshotBoardCellSignatures(int boardIndex) {
        try {
            List<WebElement> boards = driver.findElements(boardsLocator);
            if (boards.size() <= boardIndex) {
                return List.of();
            }
            Object result = ((JavascriptExecutor) driver).executeScript(
                    "const cells = arguments[0].querySelectorAll('td[class*=\"cell-\"]');"
                            + "const list = cells.length >= 100 ? cells : arguments[0].querySelectorAll('td');"
                            + "return Array.from(list, td => td.className + '|' + td.childElementCount);",
                    boards.get(boardIndex));
            if (result instanceof List<?> list) {
                return list.stream().map(String::valueOf).collect(Collectors.toList());
            }
        } catch (Exception ignored) {
            // Ignora erro transitório durante re-renderização
        }
        return List.of();
    }

    private boolean hasBoardCellsChanged(int boardIndex, List<String> before) {
        if (before.isEmpty()) {
            return false;
        }
        List<String> current = snapshotBoardCellSignatures(boardIndex);
        return !current.isEmpty() && !current.equals(before);
    }

    /**
     * Verifica se o botão do míssil simples (primeiro botão de arma) está selecionado.
     *
     * @return {@code true} se o míssil simples tiver a classe {@code is-selected}
     */
    public boolean isSimpleMissileSelected() {
        return Boolean.TRUE.equals(wait.ignoring(StaleElementReferenceException.class).until(d -> {
            List<WebElement> buttons = d.findElements(weaponButtonsLocator);
            if (buttons.isEmpty()) {
                return false;
            }
            String classes = buttons.get(0).getAttribute("class");
            return classes != null && classes.contains("is-selected");
        }));
    }

    /**
     * Verifica se o botão do míssil grande está selecionado.
     *
     * @return {@code true} se o botão do míssil grande tiver a classe {@code is-selected}
     */
    public boolean isBigMissileSelected() {
        WebElement bigBtn = wait.ignoring(StaleElementReferenceException.class)
                .until(ExpectedConditions.visibilityOfElementLocated(bigMissileButtonLocator));
        String classes = bigBtn.getAttribute("class");
        return classes != null && classes.contains("is-selected");
    }

    private boolean isBigMissileSelectedNow() {
        List<WebElement> buttons = driver.findElements(bigMissileButtonLocator);
        if (buttons.isEmpty()) {
            return false;
        }
        try {
            String classes = buttons.get(0).getAttribute("class");
            return classes != null && classes.contains("is-selected");
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    /**
     * Lê o contador numérico apresentado no badge do botão do míssil grande.
     *
     * @return número de mísseis grandes disponíveis (0 se o badge não existir ou estiver vazio)
     */
    public int getBigMissileCount() {
        WebElement bigBtn = wait.ignoring(StaleElementReferenceException.class)
                .until(ExpectedConditions.visibilityOfElementLocated(bigMissileButtonLocator));
        List<WebElement> badges = bigBtn.findElements(By.cssSelector(".badge"));
        if (badges.isEmpty() || !badges.get(0).isDisplayed()) {
            return 0;
        }
        String digits = badges.get(0).getText().replaceAll("\\D+", "");
        return digits.isEmpty() ? 0 : Integer.parseInt(digits);
    }

    /** Clica no botão do míssil grande durante a vez do jogador e confirma que fica selecionado. */
    public void selectBigMissile() {
        waitForMyTurn();
        dismissCookiesIfPresent();
        for (int attempt = 0; attempt < 2; attempt++) {
            WebElement bigBtn = wait.until(ExpectedConditions.elementToBeClickable(bigMissileButtonLocator));
            clickElement(bigBtn);
            try {
                new WebDriverWait(driver, Duration.ofSeconds(4))
                        .ignoring(StaleElementReferenceException.class)
                        .until(d -> isBigMissileSelectedNow());
                sleepSilently(200);
                return;
            } catch (TimeoutException ignored) {
                dismissCookiesIfPresent();
            }
        }
        wait.ignoring(StaleElementReferenceException.class).until(d -> isBigMissileSelectedNow());
        sleepSilently(200);
    }

    /** Tenta clicar no botão do míssil grande mesmo quando o contador está a zero. */
    public void tryClickBigMissileWhenEmpty() {
        waitForMyTurn();
        dismissCookiesIfPresent();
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
        List<String> myBoardBefore = snapshotBoardCellSignatures(MY_BOARD);
        int opponentMarkersBefore = countOpponentMarkers();
        int opponentHitsBefore = countOpponentHits();
        clickOpponentCell(row, col);

        try {
            new WebDriverWait(driver, Duration.ofMillis(2000))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> isOpponentCellMarked(row, col));
        } catch (TimeoutException ignored) {
            if (countOpponentMarkers() == opponentMarkersBefore && !isOpponentCellMarked(row, col)) {
                clickOpponentCell(row, col);
            }
            wait.ignoring(StaleElementReferenceException.class)
                    .until(d -> isOpponentCellMarked(row, col));
        }

        waitForOpponentBoardToSettle();
        if (isGameOver()) {
            return;
        }

        boolean hitShip = countOpponentHits() > opponentHitsBefore;
        if (!hitShip) {
            final long afterSettleMs = System.currentTimeMillis();
            try {
                roomWait.ignoring(StaleElementReferenceException.class).until(d -> {
                    dismissCookiesIfPresent();
                    if (isGameOver()) {
                        return true;
                    }
                    if (countMarkersOnMyBoard() > myMarkersBefore
                            || hasBoardCellsChanged(MY_BOARD, myBoardBefore)) {
                        return true;
                    }
                    if (countOpponentHits() > opponentHitsBefore) {
                        return true;
                    }
                    long waitedMs = System.currentTimeMillis() - afterSettleMs;
                    if (waitedMs >= 2500 && hasAttackPrompt() && !isOpponentBoardBlocked()) {
                        return true;
                    }
                    return waitedMs >= 9000 && !isOpponentBoardBlocked();
                });
            } catch (TimeoutException e) {
                throw new TimeoutException(
                        "Timeout após disparo em (" + row + "," + col + "). Estado: "
                                + buildTurnDiagnosticState()
                                + ", cell=(" + describeOpponentCell(row, col) + ")",
                        e);
            }

            if (isGameOver()) {
                return;
            }
            if (countMarkersOnMyBoard() > myMarkersBefore || hasBoardCellsChanged(MY_BOARD, myBoardBefore)) {
                waitForMyTurn();
            }
            return;
        }

        sleepSilently(600);
        if (isGameOver()) {
            return;
        }
        if (countMarkersOnMyBoard() > myMarkersBefore || hasBoardCellsChanged(MY_BOARD, myBoardBefore)) {
            waitForMyTurn();
        } else if (!hasAttackPrompt() && isOpponentBoardBlocked()) {
            waitForMyTurn();
        }
    }

    private void waitForOpponentBoardToSettle() {
        List<String> previous = snapshotBoardCellSignatures(OPPONENT_BOARD);
        long stableSince = System.currentTimeMillis();
        long deadline = stableSince + 2500;
        while (System.currentTimeMillis() < deadline) {
            sleepSilently(200);
            List<String> current = snapshotBoardCellSignatures(OPPONENT_BOARD);
            if (!current.equals(previous)) {
                previous = current;
                stableSince = System.currentTimeMillis();
            } else if (System.currentTimeMillis() - stableSince >= 450) {
                return;
            }
        }
    }

    private void clickOpponentCell(int row, int col) {
        for (int attempt = 0; attempt < 3; attempt++) {
            dismissCookiesIfPresent();
            try {
                List<WebElement> boards = driver.findElements(boardsLocator);
                if (boards.size() <= OPPONENT_BOARD) {
                    sleepSilently(200);
                    continue;
                }
                WebElement board = boards.get(OPPONENT_BOARD);
                WebElement cell = board.findElement(By.cssSelector(String.format("td.cell-%d-%d", row, col)));
                cell.click();
                return;
            } catch (ElementClickInterceptedException e) {
                dismissCookiesIfPresent();
                sleepSilently(200);
                if (attempt == 2) {
                    WebElement board = driver.findElements(boardsLocator).get(OPPONENT_BOARD);
                    WebElement cell = board.findElement(By.cssSelector(String.format("td.cell-%d-%d", row, col)));
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cell);
                }
            } catch (StaleElementReferenceException e) {
                sleepSilently(150);
            }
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
        List<WebElement> boards = driver.findElements(boardsLocator);
        if (boards.size() <= OPPONENT_BOARD) {
            return false;
        }
        List<WebElement> cells = boards.get(OPPONENT_BOARD)
                .findElements(By.cssSelector(String.format("td.cell-%d-%d", row, col)));
        if (cells.isEmpty()) {
            return false;
        }
        return !cells.get(0).findElements(By.cssSelector(".hit, .no-hit")).isEmpty();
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
            WebDriverWait crossWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            crossWait.ignoring(StaleElementReferenceException.class)
                    .until(d -> hasFiveCrossClasses(row, col));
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

    private String buildTurnDiagnosticState() {
        try {
            String attackTexts = driver.findElements(attackTextLocator).stream()
                    .map(el -> "'" + el.getText() + "'(vis=" + el.isDisplayed() + ")")
                    .collect(Collectors.joining(", "));
            String bigBtnClass = driver.findElements(bigMissileButtonLocator).stream()
                    .map(el -> el.getAttribute("class"))
                    .findFirst()
                    .orElse("<ausente>");
            return String.format(
                    "url=%s, gameOver=%s, attackText=[%s], myMarkers=%d, oppMarkers=%d, oppHits=%d, oppBlocked=%s, bigBtnClass='%s'",
                    driver.getCurrentUrl(),
                    isGameOver(),
                    attackTexts,
                    countMarkersOnMyBoard(),
                    countOpponentMarkers(),
                    countOpponentHits(),
                    isOpponentBoardBlocked(),
                    bigBtnClass);
        } catch (Exception ex) {
            return "<erro ao recolher diagnóstico: " + ex.getMessage() + ">";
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