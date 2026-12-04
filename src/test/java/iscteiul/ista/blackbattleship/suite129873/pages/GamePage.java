    package iscteiul.ista.blackbattleship.suite129873.pages;

    import com.codeborne.selenide.ElementsCollection;
    import com.codeborne.selenide.SelenideElement;
    import com.codeborne.selenide.WebDriverRunner;
    import io.qameta.allure.Step;
    import org.openqa.selenium.Rectangle;
    import org.openqa.selenium.support.FindBy;

    import java.time.Duration;
    import java.util.ArrayList;
    import java.util.List;
    import java.util.Map;
    import java.util.TreeMap;

    import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
    import static com.codeborne.selenide.CollectionCondition.sizeGreaterThanOrEqual;
    import static com.codeborne.selenide.Condition.visible;
    import static com.codeborne.selenide.Selenide.$$x;
    import static com.codeborne.selenide.Selenide.sleep;
    import static com.codeborne.selenide.Selenide.webdriver;
    import static com.codeborne.selenide.WebDriverConditions.urlContaining;

    /**
     * Page Object for the game screen (a match against the robot).
     * <p>
     * The screen has two boards, both {@code table.table-board}: index 0 is the player's board
     * (titled "Your boats") and index 1 is the opponent's board. Each cell is a
     * {@code td.cell-<row>-<column>}; cells with a ship contain a {@code div.ship-cell}, and a cell
     * that was already attacked contains a {@code .hit} or {@code .no-hit} marker.
     * </p>
     */
    public class GamePage {

        /** Index of the player's board. */
        public static final int MY_BOARD = 0;

        /** Index of the opponent's board. */
        public static final int OPPONENT_BOARD = 1;

        /** Short pause between actions, so the execution looks like a person using the GUI. */
        private static final long HUMAN_PAUSE_MS = 700;

        @FindBy(css = "table.table-board")
        private ElementsCollection boards;

        /** Player clocks: each one is an {@code app-timer} whose text is split into several elements. */
        @FindBy(css = "app-timer")
        private ElementsCollection clocks;

        @FindBy(xpath = "//*[not(self::script) and not(self::style) and text()[contains(., 'Paper Man')]]")
        private ElementsCollection robotNames;

        @FindBy(xpath = "//*[not(self::script) and not(self::style) and text()[contains(., 'Attack your opponent!')]]")
        private ElementsCollection attackPrompts;

        @FindBy(xpath = "//*[not(self::script) and not(self::style) and text()[contains(., 'Your boats')]]")
        private ElementsCollection yourBoatsTitles;

        @FindBy(xpath = "//button[contains(normalize-space(.), 'Abort game')]")
        private ElementsCollection abortGameButtons;

        @FindBy(xpath = "//button[contains(normalize-space(.), 'Resign')]")
        private ElementsCollection resignButtons;

        // ---------------------------------------------------------------------
        // Actions
        // ---------------------------------------------------------------------

        /**
         * Waits until the browser is on a game screen, whose address looks like {@code /en/r/<code>}.
         * Fails (with a Selenide assertion error) if that does not happen in time.
         *
         * @param timeout maximum time to wait
         */
        @Step("Wait for the game screen to open")
        public void waitForGameScreen(Duration timeout) {
            webdriver().shouldHave(urlContaining("/en/r/"), timeout);
        }

        /** Waits until both boards are drawn (100 cells each) and the player's ships are placed. */
        @Step("Wait for both boards to be drawn")
        public void waitForBoards() {
            boards.shouldHave(sizeGreaterThanOrEqual(2));
            cells(MY_BOARD).shouldHave(sizeGreaterThanOrEqual(100));
            cells(OPPONENT_BOARD).shouldHave(sizeGreaterThanOrEqual(100));
            shipCells(MY_BOARD).shouldHave(sizeGreaterThan(0));
        }

        /**
         * Fires at a cell of the opponent's board and pauses briefly.
         *
         * @param row    row of the cell, 0 to 9
         * @param column column of the cell, 0 to 9
         */
        @Step("Fire at the opponent's cell ({row}, {column})")
        public void fireAtOpponentCell(int row, int column) {
            waitForMyTurn();
            cell(OPPONENT_BOARD, row, column).click();
            sleep(HUMAN_PAUSE_MS);
        }

        /**
         * Waits until it is the player's turn. The robot may play first (and play again after a hit),
         * and clicks on the opponent's board are ignored while it is playing. The prompt
         * "Attack your opponent!" is only visible during the player's turn.
         */
        @Step("Wait for my turn")
        public void waitForMyTurn() {
            attackPrompt().shouldBe(visible, Duration.ofSeconds(25));
        }

        /**
         * Fires at a cell of the opponent's board without pausing afterwards,
         * so a test can observe the page right after the shot.
         *
         * @param row    row of the cell, 0 to 9
         * @param column column of the cell, 0 to 9
         */
        @Step("Fire quickly at the opponent's cell ({row}, {column})")
        public void fireAtOpponentCellQuickly(int row, int column) {
            cell(OPPONENT_BOARD, row, column).click();
        }

        /**
         * Clicks a cell of the player's own board (where it is not possible to fire).
         *
         * @param row    row of the cell, 0 to 9
         * @param column column of the cell, 0 to 9
         */
        @Step("Click the cell ({row}, {column}) of my own board")
        public void clickMyCell(int row, int column) {
            cell(MY_BOARD, row, column).click();
            sleep(HUMAN_PAUSE_MS);
        }

        /**
         * Waits without doing anything, to give the site time to react to a click
         * that, if the game works well, must have no effect.
         *
         * @param millis time to wait, in milliseconds
         */
        public void waitMillis(long millis) {
            sleep(millis);
        }

        // ---------------------------------------------------------------------
        // Elements and queries
        // ---------------------------------------------------------------------

        /** @return the current address of the browser */
        public String currentUrl() {
            return WebDriverRunner.url();
        }

        /**
         * Finds the element that shows a text, among the visible ones (the page may hold hidden copies).
         *
         * @param text the text to look for, without quotes
         * @return the first visible element containing the text
         */
        public SelenideElement visibleText(String text) {
            return $$x(String.format(
                    "//*[not(self::script) and not(self::style) and text()[contains(., '%s')]]", text))
                    .filter(visible).first();
        }

        /** @return the robot name (Paper Man) shown at the top of the screen */
        public SelenideElement robotName() {
            return robotNames.filter(visible).first();
        }

        /** @return the "Attack your opponent!" prompt */
        public SelenideElement attackPrompt() {
            return attackPrompts.filter(visible).first();
        }

        /** @return the "Your boats" title above the player's board */
        public SelenideElement yourBoatsTitle() {
            return yourBoatsTitles.filter(visible).first();
        }

        /** @return the "Abort game" button */
        public SelenideElement abortGameButton() {
            return abortGameButtons.filter(visible).first();
        }

        /** @return the "Resign" button */
        public SelenideElement resignButton() {
            return resignButtons.filter(visible).first();
        }

        /** @return {@code true} if the "Resign" button is visible right now (without waiting) */
        public boolean isResignButtonDisplayedNow() {
            return !resignButtons.filter(visible).isEmpty();
        }

        /** @return {@code true} if it is the player's turn, i.e. the attack prompt is visible right now */
        public boolean isMyTurnNow() {
            return !attackPrompts.filter(visible).isEmpty();
        }

        /** @return the number of boards on the screen */
        public int boardCount() {
            return boards.size();
        }

        /**
         * Tells whether the two boards are side by side: the player's board on the left
         * and both at about the same height.
         *
         * @return {@code true} if the boards are side by side
         */
        public boolean areBoardsSideBySide() {
            Rectangle mine = board(MY_BOARD).getRect();
            Rectangle opponent = board(OPPONENT_BOARD).getRect();
            return mine.getX() < opponent.getX() && Math.abs(mine.getY() - opponent.getY()) <= 20;
        }

        /**
         * Reads the two clocks, in seconds. Waits until there are two clocks showing a time.
         *
         * @return the time of each visible clock, in seconds
         */
        public List<Integer> clockSeconds() {
            clocks.filter(visible).shouldHave(sizeGreaterThanOrEqual(2));
            List<Integer> seconds = new ArrayList<>();
            for (SelenideElement clock : clocks) {
                String text = clock.getText().replaceAll("\\s", "");
                if (text.matches("\\d{2}:\\d{2}")) {
                    seconds.add(Integer.parseInt(text.substring(0, 2)) * 60 + Integer.parseInt(text.substring(3)));
                }
            }
            return seconds;
        }

        /**
         * @param board {@link #MY_BOARD} or {@link #OPPONENT_BOARD}
         * @return the board table
         */
        public SelenideElement board(int board) {
            return boards.get(board);
        }

        /**
         * @param board {@link #MY_BOARD} or {@link #OPPONENT_BOARD}
         * @return all the cells of the board
         */
        public ElementsCollection cells(int board) {
            return board(board).$$("td");
        }

        /**
         * @param board {@link #MY_BOARD} or {@link #OPPONENT_BOARD}
         * @return the number of cells in each row of the board
         */
        public List<Integer> cellsPerRow(int board) {
            List<Integer> result = new ArrayList<>();
            for (SelenideElement row : board(board).$$("tr")) {
                result.add(row.$$("td").size());
            }
            return result;
        }

        /**
         * @param board {@link #MY_BOARD} or {@link #OPPONENT_BOARD}
         * @return the cells of the board that contain a ship
         */
        public ElementsCollection shipCells(int board) {
            return board(board).$$("div.ship-cell");
        }

        /**
         * Groups the ship cells of a board by the CSS classes the site gives them (apart from the
         * position class {@code cell-<row>-<column>}), which tell the ships apart.
         *
         * @param board {@link #MY_BOARD} or {@link #OPPONENT_BOARD}
         * @return the number of cells of each group
         */
        public Map<String, Integer> shipGroups(int board) {
            Map<String, Integer> groups = new TreeMap<>();
            ElementsCollection shipTds = board(board).$$x(
                    ".//td[.//div[contains(concat(' ', normalize-space(@class), ' '), ' ship-cell ')]]");
            for (SelenideElement td : shipTds) {
                List<String> tokens = new ArrayList<>();
                for (String token : td.getAttribute("class").trim().split("\\s+")) {
                    if (!token.startsWith("cell-") && !token.equals("ng-star-inserted")) {
                        tokens.add(token);
                    }
                }
                tokens.sort(String::compareTo);
                groups.merge(tokens.isEmpty() ? "?" : String.join("+", tokens), 1, Integer::sum);
            }
            return groups;
        }

        /**
         * @param board  {@link #MY_BOARD} or {@link #OPPONENT_BOARD}
         * @param row    row of the cell, 0 to 9
         * @param column column of the cell, 0 to 9
         * @return the cell at that position
         */
        public SelenideElement cell(int board, int row, int column) {
            return board(board).$(String.format("td.cell-%d-%d", row, column));
        }

        /**
         * @param board {@link #MY_BOARD} or {@link #OPPONENT_BOARD}
         * @return the hit and miss markers of the board (one per attacked cell)
         */
        public ElementsCollection shotMarkers(int board) {
            return board(board).$$(".hit, .no-hit");
        }

        /**
         * @param board  {@link #MY_BOARD} or {@link #OPPONENT_BOARD}
         * @param row    row of the cell, 0 to 9
         * @param column column of the cell, 0 to 9
         * @return {@code true} if the cell was already attacked
         */
        public boolean isCellMarked(int board, int row, int column) {
            return !cell(board, row, column).$$(".hit, .no-hit").isEmpty();
        }

        /**
         * @param board  {@link #MY_BOARD} or {@link #OPPONENT_BOARD}
         * @param row    row of the cell, 0 to 9
         * @param column column of the cell, 0 to 9
         * @return the HTML of the cell, for failure messages
         */
        public String cellHtml(int board, int row, int column) {
            return cell(board, row, column).exists()
                    ? cell(board, row, column).getAttribute("outerHTML") : "<cell not found>";
        }
    }
