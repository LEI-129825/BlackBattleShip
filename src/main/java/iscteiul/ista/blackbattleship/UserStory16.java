package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object Class da user story US16 – Ver os meus torneios.
 * <p>
 * Concentra as operações sobre o site (papergames.io) que usam localizadores
 * CSS/XPath e que são necessárias para abrir a página <em>My tournaments</em>
 * a partir do menu lateral e consultar o seu conteúdo. A classe de teste
 * {@code UserStory16Test} só chama os métodos desta classe e valida os resultados.
 * </p>
 * <p>
 * Num browser sem sessão, a página <em>My tournaments</em> mostra apenas
 * <em>You are not authenticated</em>. A lista de torneios só aparece depois de o
 * site criar uma sessão de convidado, o que acontece quando o jogador escolhe um
 * nickname. Por isso existe o método {@link #createGuestSession(String)}.
 * </p>
 */
public class UserStory16 {

    /** Endereço da página do jogo. */
    public static final String URL = "https://papergames.io/en/battleship";

    /** Tempo máximo de espera por um elemento. */
    private static final Duration TIMEOUT = Duration.ofSeconds(15);

    /** Pequena pausa entre ações, para a execução se parecer com a de uma pessoa. */
    private static final long HUMAN_PAUSE_MS = 700;

    // ---------------------------------------------------------------------
    // Localizadores
    // ---------------------------------------------------------------------

    /** Botão "Consent" da janela de consentimento de cookies. */
    private static final By COOKIE_CONSENT_BUTTON = By.cssSelector("button.fc-cta-consent");

    /** Opção "My tournaments" do menu lateral. */
    private static final By MY_TOURNAMENTS_LINK = By.cssSelector("a[href='/en/t/my-tournaments']");

    /** Botão "Play with a friend" (a página tem cópias escondidas; usa-se a visível). */
    private static final By PLAY_WITH_FRIEND_BUTTON =
            By.xpath("//button[contains(normalize-space(.), 'Play with a friend')]");

    /** Campo de texto "Nickname" da janela "Who are you?". */
    private static final By NICKNAME_INPUT =
            By.cssSelector("app-guest-registration-dialog input[type='text']");

    /** Botão "Continue" da janela do nickname. */
    private static final By CONTINUE_BUTTON =
            By.cssSelector("app-guest-registration-dialog button[type='submit']");

    /** Título (h1) da página My tournaments. */
    private static final By PAGE_HEADING = By.cssSelector("app-list-tournaments h1");

    /** Mensagem mostrada quando o jogador ainda não tem torneios. */
    private static final By NO_TOURNAMENTS_MESSAGE =
            By.xpath("//app-list-tournaments//*[contains(text(), \"You don't have any tournaments yet\")]");

    /** Botão "Create tournament" da página My tournaments. */
    private static final By CREATE_TOURNAMENT_BUTTON =
            By.cssSelector("app-list-tournaments a[href='/en/t/create-tournament']");

    private final WebDriver driver;
    private final WebDriverWait wait;

    /**
     * Cria o Page Object.
     *
     * @param driver o WebDriver já iniciado
     */
    public UserStory16(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TIMEOUT);
    }

    // ---------------------------------------------------------------------
    // Ações
    // ---------------------------------------------------------------------

    /** Abre a página do jogo. */
    public void open() {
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
     * Cria uma sessão de convidado: escolhe "Play with a friend", escreve o nickname
     * e confirma. O site cria então uma sala (endereço /en/r/...) e a sessão fica
     * guardada no browser. No fim, volta à página do jogo.
     * <p>
     * Os cliques em "Play with a friend" e em "Continue" por vezes perdem-se porque a
     * página ainda não está pronta, por isso são repetidos (até 3 vezes) quando não
     * têm efeito.
     * </p>
     *
     * @param nickname o nickname a usar
     */
    public void createGuestSession(String nickname) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            clickFirstVisible(PLAY_WITH_FRIEND_BUTTON);
            if (waitUntil(ExpectedConditions.visibilityOfElementLocated(NICKNAME_INPUT), 6)) {
                break;
            }
        }
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(NICKNAME_INPUT));
        input.clear();
        input.sendKeys(nickname);
        pause();
        for (int attempt = 1; attempt <= 3; attempt++) {
            if (!driver.findElements(CONTINUE_BUTTON).isEmpty()) {
                clickFirstVisible(CONTINUE_BUTTON);
            }
            if (waitUntil(ExpectedConditions.urlContains("/en/r/"), 8)) {
                break;
            }
        }
        open();
    }

    /** Clica na opção "My tournaments" do menu lateral. */
    public void clickMyTournaments() {
        clickFirstVisible(MY_TOURNAMENTS_LINK);
    }

    // ---------------------------------------------------------------------
    // Consultas (usadas nas asserções dos testes)
    // ---------------------------------------------------------------------

    /** @return {@code true} se a opção "My tournaments" do menu lateral está visível */
    public boolean isMyTournamentsLinkDisplayed() {
        return waitUntil(d -> d.findElements(MY_TOURNAMENTS_LINK).stream().anyMatch(WebElement::isDisplayed),
                TIMEOUT.toSeconds());
    }

    /** @return o texto da opção "My tournaments" do menu lateral */
    public String getMyTournamentsLinkText() {
        return driver.findElements(MY_TOURNAMENTS_LINK).stream()
                .filter(WebElement::isDisplayed)
                .map(e -> e.getText().trim())
                .findFirst()
                .orElse("");
    }

    /**
     * Espera que o endereço do browser passe a conter o caminho indicado.
     *
     * @param path o caminho esperado (ex.: "/en/t/my-tournaments")
     * @return {@code true} se o endereço passou a conter o caminho dentro do tempo limite
     */
    public boolean waitForUrlContaining(String path) {
        return waitUntil(ExpectedConditions.urlContains(path), TIMEOUT.toSeconds());
    }

    /** @return o endereço atual do browser */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /** @return o título (h1) da página My tournaments, ou "" se não aparecer */
    public String getPageHeading() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_HEADING)).getText().trim();
        } catch (TimeoutException e) {
            return "";
        }
    }

    /** @return o texto da mensagem "You don't have any tournaments yet.", ou "" se não aparecer */
    public String getNoTournamentsMessage() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(NO_TOURNAMENTS_MESSAGE))
                    .getText().trim();
        } catch (TimeoutException e) {
            return "";
        }
    }

    /** @return {@code true} se o botão "Create tournament" da página está visível */
    public boolean isCreateTournamentButtonDisplayed() {
        return waitUntil(ExpectedConditions.visibilityOfElementLocated(CREATE_TOURNAMENT_BUTTON),
                TIMEOUT.toSeconds());
    }

    /** @return o texto do botão "Create tournament" da página */
    public String getCreateTournamentButtonText() {
        return driver.findElement(CREATE_TOURNAMENT_BUTTON).getText().trim();
    }

    // ---------------------------------------------------------------------
    // Auxiliares
    // ---------------------------------------------------------------------

    /** Espera por uma condição durante os segundos indicados; devolve {@code false} se não se verificar. */
    private boolean waitUntil(java.util.function.Function<WebDriver, ?> condition, long seconds) {
        try {
            Object result = new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(condition::apply);
            return result != null && !Boolean.FALSE.equals(result);
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Clica no primeiro elemento visível que corresponde ao localizador. Se um anúncio
     * ou outro elemento tapar o clique, repete o clique por JavaScript.
     */
    private void clickFirstVisible(By locator) {
        WebElement element = wait.until(d -> d.findElements(locator).stream()
                .filter(e -> e.isDisplayed() && e.isEnabled())
                .findFirst()
                .orElse(null));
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
