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
 * Page Object Class da user story US15 – Criar um torneio privado.
 * <p>
 * Concentra as operações sobre a página do jogo de batalha naval (papergames.io)
 * e sobre a página <em>Tournament creation</em> que usam localizadores CSS/XPath:
 * o botão <em>Create tournament</em> do cartão dos modos de jogo, o campo do nome
 * do torneio, o jogo selecionado, o modo (<em>Leaderboard</em> ou <em>Bracket</em>)
 * e o botão <em>Create and share</em>. A classe de teste {@code UserStory15Test}
 * só chama os métodos desta classe e valida os resultados.
 * </p>
 * <p>
 * Esta classe <strong>não</strong> tem nenhum método que clique em
 * <em>Create and share</em>, porque isso criaria um torneio real em cada execução.
 * O botão <em>Create tournament</em> usado é o do cartão dos modos de jogo
 * (abre o formulário já com o Battleship), e não o do menu lateral (que abre o
 * formulário com outro jogo).
 * </p>
 */
public class UserStory15 {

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

    /** Botão "Create tournament" do cartão dos modos de jogo. */
    private static final By CREATE_TOURNAMENT_BUTTON =
            By.cssSelector("div.area-buttons a[href*='create-tournament']");

    /** Título "Tournament creation" da página de criação. */
    private static final By PAGE_TITLE = By.xpath("//h1[normalize-space(.)='Tournament creation']");

    /** Campo "Tournament name". */
    private static final By TOURNAMENT_NAME_INPUT = By.id("tf-name");

    /** Jogo selecionado no grupo "Game". */
    private static final By SELECTED_GAME = By.cssSelector(
            "app-choice-group[formcontrolname='type'] label.choice--selected .choice__label");

    /** Opção selecionada no grupo "Mode" (tipo de torneio). */
    private static final By SELECTED_MODE = By.cssSelector(
            "app-choice-group[arialabel='Tournament type'] label.choice--selected .choice__label");

    /** Botão "Create and share" (nunca é clicado nos testes). */
    private static final By CREATE_AND_SHARE_BUTTON = By.cssSelector("button.tf__cta-btn");

    /** Indicação por baixo do botão "Create and share". */
    private static final By CREATE_AND_SHARE_NOTE = By.cssSelector(".tf__cta-note");

    private final WebDriver driver;
    private final WebDriverWait wait;

    /**
     * Cria o Page Object.
     *
     * @param driver o WebDriver já iniciado
     */
    public UserStory15(WebDriver driver) {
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

    /** Clica em "Create tournament" e espera que a página de criação abra. */
    public void clickCreateTournament() {
        click(CREATE_TOURNAMENT_BUTTON);
        wait.until(ExpectedConditions.visibilityOfElementLocated(TOURNAMENT_NAME_INPUT));
        pause();
    }

    /**
     * Escreve o nome do torneio.
     *
     * @param name o nome a escrever
     */
    public void typeTournamentName(String name) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(TOURNAMENT_NAME_INPUT));
        input.clear();
        input.sendKeys(name);
        pause();
    }

    /**
     * Escolhe um modo de torneio no grupo "Mode".
     *
     * @param mode o nome do modo, tal como aparece na página ("Leaderboard" ou "Bracket")
     */
    public void chooseMode(String mode) {
        click(modeOption(mode));
    }

    // ---------------------------------------------------------------------
    // Consultas (usadas nas asserções dos testes)
    // ---------------------------------------------------------------------

    /** @return {@code true} se o botão "Create tournament" está visível */
    public boolean isCreateTournamentButtonDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(CREATE_TOURNAMENT_BUTTON)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** @return o texto do botão "Create tournament" */
    public String getCreateTournamentButtonText() {
        return driver.findElement(CREATE_TOURNAMENT_BUTTON).getText().trim();
    }

    /** @return {@code true} se o título "Tournament creation" está visível */
    public boolean isTournamentCreationPageDisplayed() {
        return isVisible(PAGE_TITLE);
    }

    /** @return o endereço atual do browser */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /** @return o nome do jogo selecionado (esperado: "Battleship") */
    public String getSelectedGame() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(SELECTED_GAME)).getText().trim();
    }

    /** @return o texto atual do campo "Tournament name" */
    public String getTournamentName() {
        return driver.findElement(TOURNAMENT_NAME_INPUT).getAttribute("value");
    }

    /** @return {@code true} se o botão "Create and share" está ativo */
    public boolean isCreateAndShareEnabled() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(CREATE_AND_SHARE_BUTTON)).isEnabled();
    }

    /** @return o texto da indicação por baixo do botão "Create and share" */
    public String getCreateAndShareNote() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(CREATE_AND_SHARE_NOTE)).getText().trim();
    }

    /** @return o modo de torneio selecionado ("Leaderboard" ou "Bracket") */
    public String getSelectedMode() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(SELECTED_MODE)).getText().trim();
    }

    /**
     * Indica se o botão de rádio de um modo está marcado.
     *
     * @param mode o nome do modo ("Leaderboard" ou "Bracket")
     * @return {@code true} se o rádio desse modo está marcado
     */
    public boolean isModeChecked(String mode) {
        return driver.findElement(modeOption(mode)).findElement(By.cssSelector("input[type='radio']")).isSelected();
    }

    // ---------------------------------------------------------------------
    // Auxiliares
    // ---------------------------------------------------------------------

    /** @return o localizador da opção de um modo de torneio, pelo texto */
    private By modeOption(String mode) {
        return By.xpath(String.format(
                "//app-choice-group[@arialabel='Tournament type']//label[.//span[normalize-space(.)='%s']]", mode));
    }

    /**
     * Clica num elemento quando estiver clicável. Se um anúncio ou outra camada
     * intercetar o clique, faz o clique por JavaScript.
     */
    private void click(By locator) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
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
