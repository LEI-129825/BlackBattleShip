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
import java.util.List;

/**
 * Page Object Class da user story US2 – Escolher um nickname.
 * <p>
 * Concentra as operações sobre a página do jogo de batalha naval (papergames.io)
 * que usam localizadores CSS/XPath e que são necessárias para escolher o nickname
 * de convidado: abrir a janela <em>Who are you?</em> através de um modo de jogo,
 * preencher o campo <em>Nickname</em>, confirmar com <em>Continue</em> e consultar
 * onde o nickname passa a aparecer (topo do ecrã de jogo e menu lateral).
 * A classe de teste {@code UserStory2Test} só chama os métodos desta classe e
 * valida os resultados.
 * </p>
 * <p>
 * O menu lateral ({@code app-sidenav}) só fica visível em janelas largas, por isso
 * o tamanho da janela é fixado em {@link #WINDOW_SIZE}, o mesmo do cenário gravado
 * no Selenium IDE.
 * </p>
 */
public class UserStory2 {

    /** Endereço da página do jogo. */
    public static final String URL = "https://papergames.io/en/battleship";

    /** Tamanho da janela usado na gravação do cenário no Selenium IDE. */
    public static final Dimension WINDOW_SIZE = new Dimension(1552, 832);

    /** Tempo máximo de espera por um elemento. */
    private static final Duration TIMEOUT = Duration.ofSeconds(15);

    /** Pequena pausa entre ações, para a execução se parecer com a de uma pessoa. */
    private static final long HUMAN_PAUSE_MS = 700;

    // ---------------------------------------------------------------------
    // Localizadores
    // ---------------------------------------------------------------------

    /** Botão "Consent" da janela de consentimento de cookies. */
    private static final By COOKIE_CONSENT_BUTTON = By.cssSelector("button.fc-cta-consent");

    /** Botão "Play vs robot" (modo de jogo usado para abrir a janela do nickname). */
    private static final By PLAY_VS_ROBOT_BUTTON =
            By.xpath("//button[contains(normalize-space(.), 'Play vs robot')]");

    /** Janela "Who are you?" que pede o nickname. */
    private static final By NICKNAME_DIALOG = By.cssSelector("app-guest-registration-dialog");

    /** Título da janela ("Who are you?"). */
    private static final By NICKNAME_DIALOG_TITLE = By.cssSelector("app-guest-registration-dialog h2");

    /** Campo de texto "Nickname". */
    private static final By NICKNAME_INPUT =
            By.cssSelector("app-guest-registration-dialog input[placeholder='Nickname']");

    /** Aviso "Please choose a respectful username". */
    private static final By RESPECTFUL_USERNAME_HINT = By.xpath(
            "//app-guest-registration-dialog//*[contains(normalize-space(text()), 'Please choose a respectful username')]");

    /** Botão "Continue" da janela do nickname. */
    private static final By CONTINUE_BUTTON =
            By.cssSelector("app-guest-registration-dialog button[type='submit']");

    /** Grelhas do ecrã de jogo (só existem depois de a partida começar). */
    private static final By GAME_BOARD = By.cssSelector("table.table-board");

    /** Menu lateral da página. */
    private static final By SIDE_MENU = By.cssSelector("app-sidenav");

    /** Botão "Login" do menu lateral (só aparece enquanto não há nickname). */
    private static final By SIDE_MENU_LOGIN_BUTTON =
            By.xpath("//app-sidenav//button[normalize-space(.)='Login']");

    /** Nickname mostrado no menu do utilizador, no menu lateral. */
    private static final By SIDE_MENU_NICKNAME =
            By.cssSelector("app-sidenav app-user-menu .name-credit .text-truncate");

    private final WebDriver driver;
    private final WebDriverWait wait;

    /**
     * Cria o Page Object.
     *
     * @param driver o WebDriver já iniciado
     */
    public UserStory2(WebDriver driver) {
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
     * Volta a abrir a página do jogo (no mesmo browser, mantendo a sessão)
     * e espera que o menu lateral esteja carregado.
     */
    public void reopen() {
        driver.get(URL);
        wait.until(ExpectedConditions.presenceOfElementLocated(SIDE_MENU));
        pause();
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
     * Clica no modo de jogo "Play vs robot" e espera que a janela do nickname abra.
     * Como a página por vezes ainda não está pronta no primeiro clique (e o clique
     * perde-se), repete o clique até 3 vezes se a janela não aparecer.
     */
    public void clickPlayVsRobot() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            click(PLAY_VS_ROBOT_BUTTON);
            try {
                new WebDriverWait(driver, Duration.ofSeconds(6))
                        .until(ExpectedConditions.visibilityOfElementLocated(NICKNAME_DIALOG));
                return;
            } catch (TimeoutException e) {
                // A janela não abriu; tenta outra vez.
            }
        }
    }

    /**
     * Escreve o nickname no campo "Nickname" da janela "Who are you?".
     *
     * @param nickname o nickname a escrever
     */
    public void typeNickname(String nickname) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(NICKNAME_INPUT));
        input.clear();
        input.sendKeys(nickname);
        pause();
    }

    /** Clica no botão "Continue" da janela do nickname. */
    public void clickContinue() {
        click(CONTINUE_BUTTON);
    }

    /**
     * Escolhe o modo contra o robot, escreve o nickname, confirma e espera
     * que a partida comece.
     *
     * @param nickname o nickname a usar
     * @return {@code true} se o ecrã de jogo abriu
     */
    public boolean chooseNicknameAndStartGame(String nickname) {
        clickPlayVsRobot();
        typeNickname(nickname);
        clickContinue();
        return waitForGameScreen();
    }

    // ---------------------------------------------------------------------
    // Consultas (usadas nas asserções dos testes)
    // ---------------------------------------------------------------------

    /** @return {@code true} se a janela "Who are you?" está visível */
    public boolean isNicknameDialogDisplayed() {
        return isVisible(NICKNAME_DIALOG);
    }

    /** @return o título da janela do nickname (esperado: "Who are you?") */
    public String getNicknameDialogTitle() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(NICKNAME_DIALOG_TITLE))
                .getText().trim();
    }

    /** @return {@code true} se o campo "Nickname" está visível */
    public boolean isNicknameInputDisplayed() {
        return isVisible(NICKNAME_INPUT);
    }

    /** @return o texto atual do campo "Nickname" */
    public String getNicknameInputValue() {
        return driver.findElement(NICKNAME_INPUT).getAttribute("value");
    }

    /** @return {@code true} se o aviso "Please choose a respectful username" está visível */
    public boolean isRespectfulUsernameHintDisplayed() {
        return isVisible(RESPECTFUL_USERNAME_HINT);
    }

    /** @return {@code true} se o botão "Continue" está ativo (sem o atributo {@code disabled}) */
    public boolean isContinueEnabled() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(CONTINUE_BUTTON)).isEnabled();
    }

    /**
     * Espera que o ecrã de jogo contra o robot abra.
     *
     * @return {@code true} se o endereço passou a conter {@code /en/r/} e as grelhas apareceram
     */
    public boolean waitForGameScreen() {
        try {
            wait.until(ExpectedConditions.urlContains("/en/r/"));
            wait.until(ExpectedConditions.visibilityOfElementLocated(GAME_BOARD));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** @return o endereço atual do browser */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * Verifica se o nickname aparece no topo do ecrã de jogo, ou seja, num
     * elemento visível na metade de cima da janela.
     *
     * @param nickname o nickname escolhido
     * @return {@code true} se o nickname está visível no topo do ecrã
     */
    public boolean isNicknameShownAtTopOfGame(String nickname) {
        By nicknameLabel = By.xpath(String.format(
                "//*[not(self::script) and not(self::style) and normalize-space(text())='%s']", nickname));
        try {
            return wait.until(d -> {
                List<WebElement> labels = d.findElements(nicknameLabel);
                int topLimit = d.manage().window().getSize().getHeight() / 2;
                return labels.stream().anyMatch(e -> {
                    try {
                        return e.isDisplayed() && e.getRect().getY() < topLimit;
                    } catch (StaleElementReferenceException ex) {
                        return false;
                    }
                });
            });
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** @return {@code true} se o botão "Login" está visível no menu lateral */
    public boolean isSideMenuLoginButtonDisplayed() {
        return isVisible(SIDE_MENU_LOGIN_BUTTON);
    }

    /**
     * Devolve o nickname mostrado no menu lateral.
     *
     * @return o nickname, ou uma string vazia se o menu lateral não mostrar nenhum
     */
    public String getSideMenuNickname() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(SIDE_MENU_NICKNAME))
                    .getText().trim();
        } catch (TimeoutException e) {
            return "";
        }
    }

    // ---------------------------------------------------------------------
    // Auxiliares
    // ---------------------------------------------------------------------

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

    /** @return {@code true} se o elemento existe e está visível, sem esperar */
    private boolean isVisible(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        try {
            return !elements.isEmpty() && elements.get(0).isDisplayed();
        } catch (StaleElementReferenceException e) {
            return false;
        }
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
