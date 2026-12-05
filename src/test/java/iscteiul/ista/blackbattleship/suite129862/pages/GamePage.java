package iscteiul.ista.blackbattleship.suite129862.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.ex.UIAssertionError;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.CollectionCondition.sizeGreaterThanOrEqual;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.executeJavaScript;
import static com.codeborne.selenide.Selenide.sleep;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;

/**
 * Page Object da sala de jogo do Battleship (US9 e US11),
 * encapsulando as grelhas, disparos, turnos e o míssil grande.
 */
public class GamePage {

    public static final int MY_BOARD = 0;
    public static final int OPPONENT_BOARD = 1;
    private static final String DEFAULT_NICKNAME = "TesteJoao129862";

    private List<String> myBoardBaseline = List.of();

    @FindBy(css = "button.fc-cta-consent, .fc-consent-root button.fc-primary-button, button[aria-label='Consent']")
    private ElementsCollection cookieConsentButtons;

    @FindBy(css = "table.table-board")
    private ElementsCollection boards;

    @FindBy(css = ".attack-text")
    private ElementsCollection attackTexts;

    @FindBy(css = "button.weapon-button")
    private ElementsCollection weaponButtons;

    @FindBy(css = ".weapon-button:nth-child(2)")
    private SelenideElement bigMissileButton;

    @FindBy(xpath = "//button[contains(normalize-space(.), 'Play again') or contains(normalize-space(.), 'Rematch')]")
    private ElementsCollection gameOverButtons;

    @Step("Aguardar pelo carregamento das grelhas e armas")
    public void waitUntilBoardsReady() {
        webdriver().shouldHave(urlContaining("/en/r/"), Duration.ofSeconds(35));
        boards.shouldHave(sizeGreaterThanOrEqual(2), Duration.ofSeconds(35));
        boards.get(MY_BOARD).$$("td").shouldHave(size(100), Duration.ofSeconds(35));
        boards.get(OPPONENT_BOARD).$$("td").shouldHave(size(100), Duration.ofSeconds(35));
        weaponButtons.shouldHave(sizeGreaterThanOrEqual(1), Duration.ofSeconds(20));
        bigMissileButton.shouldBe(visible, Duration.ofSeconds(20));
        sleep(400);
        myBoardBaseline = snapshotBoardCells(MY_BOARD);
        waitForMyTurn();
    }

    @Step("Aguardar pela vez do jogador")
    public void waitForMyTurn() {
        long startMs = System.currentTimeMillis();
        long deadline = startMs + 35_000L;
        int lastMyMarkers = countMarkersOnMyBoard();
        List<String> lastSnapshot = snapshotBoardCellSignatures(MY_BOARD);
        long lastBoardChangeMs = startMs;

        while (System.currentTimeMillis() < deadline) {
            dismissCookiesIfPresent();
            if (isGameOver()) {
                return;
            }
            long now = System.currentTimeMillis();
            int currentMarkers = countMarkersOnMyBoard();
            List<String> currentSnapshot = snapshotBoardCellSignatures(MY_BOARD);
            if (currentMarkers != lastMyMarkers || !currentSnapshot.equals(lastSnapshot)) {
                lastMyMarkers = currentMarkers;
                lastSnapshot = currentSnapshot;
                lastBoardChangeMs = now;
            }
            if (!isOpponentBoardBlocked()) {
                if (hasAttackPrompt() && ((now - lastBoardChangeMs) >= 600 || (now - startMs) >= 1200)) {
                    return;
                }
                if ((currentMarkers > 0 && (now - lastBoardChangeMs) >= 2000)
                        || ((now - startMs) >= 6500 && (now - lastBoardChangeMs) >= 2000)) {
                    return;
                }
            }
            sleep(150);
        }
        throw new AssertionError("Timeout à espera da vez do jogador. Estado: " + buildTurnDiagnosticState());
    }

    public boolean isMyTurnNow() {
        return hasAttackPrompt() && !isOpponentBoardBlocked();
    }

    public boolean isGameOver() {
        return !gameOverButtons.filter(visible).isEmpty();
    }

    public SelenideElement getCell(int boardIndex, int row, int col) {
        return boards.get(boardIndex).$(String.format("td.cell-%d-%d", row, col));
    }

    public ElementsCollection getAllOpponentCells() {
        return boards.get(OPPONENT_BOARD).$$("td");
    }

    public boolean isOpponentCellMarked(int row, int col) {
        return isOpponentCellHitFire(row, col) || isOpponentCellMiss(row, col);
    }

    public boolean isOpponentCellHitFire(int row, int col) {
        if (boards.size() <= OPPONENT_BOARD) {
            return false;
        }
        SelenideElement cell = getCell(OPPONENT_BOARD, row, col);
        if (!cell.exists()) {
            return false;
        }
        String cellClass = cell.getAttribute("class");
        if (cellClass != null && cellClass.contains("hit") && !cellClass.contains("no-hit")) {
            return true;
        }
        return !cell.$$(".hit").isEmpty();
    }

    public boolean isOpponentCellMiss(int row, int col) {
        if (boards.size() <= OPPONENT_BOARD) {
            return false;
        }
        SelenideElement cell = getCell(OPPONENT_BOARD, row, col);
        if (!cell.exists()) {
            return false;
        }
        String cellClass = cell.getAttribute("class");
        if (cellClass != null && cellClass.contains("no-hit")) {
            return true;
        }
        return !cell.$$(".no-hit").isEmpty();
    }

    public int countMarkersOnMyBoard() {
        if (boards.size() <= MY_BOARD) {
            return 0;
        }
        SelenideElement myBoard = boards.get(MY_BOARD);
        int cssMarkers = myBoard.$$(".hit, .no-hit").size();
        if (myBoardBaseline.isEmpty()) {
            return cssMarkers;
        }
        int domChanges = countBoardChangesAgainstBaseline(myBoard, myBoardBaseline);
        return Math.max(cssMarkers, domChanges);
    }

    @Step("Disparar na casa ({row}, {col}) e medir tempo de resposta")
    public long fireAndMeasureResponseMs(int row, int col) {
        long deadline = System.currentTimeMillis() + 18_000L;
        while (System.currentTimeMillis() < deadline) {
            dismissCookiesIfPresent();
            if (isGameOver()) {
                throw new IllegalStateException("A partida terminou antes de concluir o disparo.");
            }
            if (isOpponentBoardBlocked() || !hasAttackPrompt()) {
                sleep(200);
                continue;
            }
            long attemptStart = System.currentTimeMillis();
            try {
                getCell(OPPONENT_BOARD, row, col).click();
            } catch (Exception ignored) {
                dismissCookiesIfPresent();
                sleep(200);
                continue;
            }

            long pollEnd = Math.min(deadline, attemptStart + 1_500L);
            while (System.currentTimeMillis() < pollEnd) {
                if (isOpponentCellMarked(row, col)) {
                    return System.currentTimeMillis() - attemptStart;
                }
                sleep(80);
            }
        }
        throw new AssertionError("A casa (" + row + "," + col + ") não recebeu marcador.");
    }

    @Step("Disparar até obter acerto na grelha adversária")
    public long[] fireUntilHit() {
        List<int[]> targets = buildSpreadCheckerboardTargets();
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                waitForMyTurn();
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
                            waitForRobotTurnQuick(myMarkersBefore);
                            waitForMyTurn();
                        }
                    }
                }
            } catch (IllegalStateException gameEnded) {
                HomePage home = Selenide.open(HomePage.URL, HomePage.class);
                home.acceptCookiesIfPresent();
                home.startRobotGameAsGuest(DEFAULT_NICKNAME);
                waitUntilBoardsReady();
            }
        }
        throw new AssertionError("Não foi encontrado nenhum navio adversário na grelha.");
    }

    @Step("Disparar até obter falhanço na grelha adversária")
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

    @Step("Aguardar pelo disparo do robot na grelha do jogador")
    public boolean waitForRobotShotOnMyBoard(int previousMarkers) {
        long deadline = System.currentTimeMillis() + 35_000L;
        while (System.currentTimeMillis() < deadline) {
            if (countMarkersOnMyBoard() > previousMarkers) {
                return true;
            }
            if (isGameOver()) {
                return false;
            }
            sleep(150);
        }
        return false;
    }

    // ---------------------------------------------------------------------
    // Métodos específicos da US11 (Míssil Grande)
    // ---------------------------------------------------------------------

    public boolean isSimpleMissileSelected() {
        String classes = weaponButtons.first().shouldBe(visible).getAttribute("class");
        return classes != null && classes.contains("is-selected");
    }

    public boolean isBigMissileSelected() {
        String classes = bigMissileButton.shouldBe(visible).getAttribute("class");
        return classes != null && classes.contains("is-selected");
    }

    public int getBigMissileCount() {
        SelenideElement badge = bigMissileButton.shouldBe(visible).$(".badge");
        if (!badge.exists() || !badge.isDisplayed()) {
            return 0;
        }
        String digits = badge.getText().replaceAll("\\D+", "");
        return digits.isEmpty() ? 0 : Integer.parseInt(digits);
    }

    @Step("Selecionar o míssil grande")
    public void selectBigMissile() {
        waitForMyTurn();
        dismissCookiesIfPresent();
        for (int attempt = 0; attempt < 3; attempt++) {
            bigMissileButton.shouldBe(visible).click();
            sleep(250);
            if (isBigMissileSelected()) {
                return;
            }
            dismissCookiesIfPresent();
        }
        if (!isBigMissileSelected()) {
            throw new AssertionError("O botão do míssil grande não ficou selecionado.");
        }
    }

    @Step("Tentar clicar no míssil grande quando o contador está a zero")
    public void tryClickBigMissileWhenEmpty() {
        waitForMyTurn();
        dismissCookiesIfPresent();
        if (bigMissileButton.isDisplayed() && bigMissileButton.isEnabled()) {
            try {
                bigMissileButton.click();
            } catch (Exception ignored) {
                // O botão ignora cliques quando o contador é zero
            }
        }
    }

    @Step("Disparar na casa adversária ({row}, {col})")
    public void fireAtOpponentCell(int row, int col) {
        waitForMyTurn();
        int myMarkersBefore = countMarkersOnMyBoard();
        List<String> myBoardBefore = snapshotBoardCellSignatures(MY_BOARD);
        int opponentHitsBefore = countOpponentHits();

        clickOpponentCell(row, col);

        long markDeadline = System.currentTimeMillis() + 5_000L;
        while (System.currentTimeMillis() < markDeadline && !isOpponentCellMarked(row, col)) {
            sleep(100);
        }
        if (!isOpponentCellMarked(row, col)) {
            clickOpponentCell(row, col);
        }

        waitForOpponentBoardToSettle();
        if (isGameOver()) {
            return;
        }

        boolean hitShip = countOpponentHits() > opponentHitsBefore;
        if (!hitShip) {
            long afterSettleMs = System.currentTimeMillis();
            long turnDeadline = afterSettleMs + 25_000L;
            while (System.currentTimeMillis() < turnDeadline) {
                dismissCookiesIfPresent();
                if (isGameOver()
                        || countMarkersOnMyBoard() > myMarkersBefore
                        || hasBoardCellsChanged(MY_BOARD, myBoardBefore)
                        || countOpponentHits() > opponentHitsBefore) {
                    break;
                }
                long waitedMs = System.currentTimeMillis() - afterSettleMs;
                if (waitedMs >= 2500 && hasAttackPrompt() && !isOpponentBoardBlocked()) {
                    break;
                }
                sleep(150);
            }
            if (!isGameOver() && (countMarkersOnMyBoard() > myMarkersBefore || hasBoardCellsChanged(MY_BOARD, myBoardBefore))) {
                waitForMyTurn();
            }
            return;
        }

        sleep(600);
        if (!isGameOver()) {
            if (countMarkersOnMyBoard() > myMarkersBefore || hasBoardCellsChanged(MY_BOARD, myBoardBefore)) {
                waitForMyTurn();
            } else if (!hasAttackPrompt() && isOpponentBoardBlocked()) {
                waitForMyTurn();
            }
        }
    }

    public boolean isFiveCrossMarked(int row, int col) {
        long deadline = System.currentTimeMillis() + 5_000L;
        while (System.currentTimeMillis() < deadline) {
            if (hasFiveCrossClasses(row, col)) {
                return true;
            }
            sleep(120);
        }
        return hasFiveCrossClasses(row, col);
    }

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

    // ---------------------------------------------------------------------
    // Auxiliares internos
    // ---------------------------------------------------------------------

    private void dismissCookiesIfPresent() {
        for (SelenideElement btn : cookieConsentButtons) {
            try {
                if (btn.isDisplayed()) {
                    btn.click();
                    sleep(200);
                }
            } catch (Exception ignored) {
                // Ignora se desaparecer entretanto
            }
        }
    }

    private boolean hasAttackPrompt() {
        for (SelenideElement el : attackTexts) {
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
            } catch (StaleElementReferenceException | UIAssertionError ignored) {
                // Tenta na próxima iteração
            }
        }
        return false;
    }

    private boolean isOpponentBoardBlocked() {
        try {
            if (boards.size() <= OPPONENT_BOARD) {
                return true;
            }
            WebElement opponentBoard = boards.get(OPPONENT_BOARD).toWebElement();
            if (!opponentBoard.isDisplayed()) {
                return true;
            }
            Boolean blocked = executeJavaScript(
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

    private int countOpponentHits() {
        if (boards.size() <= OPPONENT_BOARD) {
            return 0;
        }
        return boards.get(OPPONENT_BOARD).$$(".hit").size();
    }

    private void waitForRobotTurnQuick(int previousMarkers) {
        long deadline = System.currentTimeMillis() + 8_000L;
        while (System.currentTimeMillis() < deadline) {
            if (countMarkersOnMyBoard() > previousMarkers || isGameOver()) {
                return;
            }
            sleep(120);
        }
    }

    private void clickOpponentCell(int row, int col) {
        for (int attempt = 0; attempt < 3; attempt++) {
            dismissCookiesIfPresent();
            try {
                SelenideElement cell = getCell(OPPONENT_BOARD, row, col);
                cell.click();
                return;
            } catch (Exception e) {
                sleep(200);
                if (attempt == 2) {
                    WebElement rawCell = getCell(OPPONENT_BOARD, row, col).toWebElement();
                    executeJavaScript("arguments[0].click();", rawCell);
                }
            }
        }
    }

    private void waitForOpponentBoardToSettle() {
        List<String> previous = snapshotBoardCellSignatures(OPPONENT_BOARD);
        long stableSince = System.currentTimeMillis();
        long deadline = stableSince + 2_500L;
        while (System.currentTimeMillis() < deadline) {
            sleep(200);
            List<String> current = snapshotBoardCellSignatures(OPPONENT_BOARD);
            if (!current.equals(previous)) {
                previous = current;
                stableSince = System.currentTimeMillis();
            } else if (System.currentTimeMillis() - stableSince >= 450) {
                return;
            }
        }
    }

    private boolean hasFiveCrossClasses(int row, int col) {
        return isOpponentCellMarked(row, col)
                && isOpponentCellMarked(row - 1, col)
                && isOpponentCellMarked(row + 1, col)
                && isOpponentCellMarked(row, col - 1)
                && isOpponentCellMarked(row, col + 1);
    }

    private List<String> snapshotBoardCells(int boardIndex) {
        try {
            if (boards.size() <= boardIndex) {
                return List.of();
            }
            List<?> result = executeJavaScript(
                    "const cells = arguments[0].querySelectorAll('td[class*=\"cell-\"]');"
                            + "const list = cells.length >= 100 ? cells : arguments[0].querySelectorAll('td');"
                            + "return Array.from(list, td => td.childElementCount + '|' + (td.className || ''));",
                    boards.get(boardIndex).toWebElement());
            if (result != null) {
                return result.stream().map(String::valueOf).collect(Collectors.toList());
            }
        } catch (Exception ignored) {
            // Ignora erro transitório
        }
        return List.of();
    }

    private int countBoardChangesAgainstBaseline(SelenideElement board, List<String> baseline) {
        try {
            Number result = executeJavaScript(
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
                    board.toWebElement(), baseline);
            return result != null ? result.intValue() : 0;
        } catch (Exception ignored) {
            return 0;
        }
    }

    private List<String> snapshotBoardCellSignatures(int boardIndex) {
        try {
            if (boards.size() <= boardIndex) {
                return List.of();
            }
            List<?> result = executeJavaScript(
                    "const cells = arguments[0].querySelectorAll('td[class*=\"cell-\"]');"
                            + "const list = cells.length >= 100 ? cells : arguments[0].querySelectorAll('td');"
                            + "return Array.from(list, td => td.className + '|' + td.childElementCount);",
                    boards.get(boardIndex).toWebElement());
            if (result != null) {
                return result.stream().map(String::valueOf).collect(Collectors.toList());
            }
        } catch (Exception ignored) {
            // Ignora erro transitório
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

    private String buildTurnDiagnosticState() {
        try {
            return String.format(
                    "url=%s, gameOver=%s, myMarkers=%d, oppHits=%d, oppBlocked=%s",
                    webdriver().object().getCurrentUrl(),
                    isGameOver(),
                    countMarkersOnMyBoard(),
                    countOpponentHits(),
                    isOpponentBoardBlocked());
        } catch (Exception ex) {
            return "<erro ao recolher diagnóstico: " + ex.getMessage() + ">";
        }
    }
}