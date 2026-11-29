package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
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

/**
 * Page Object Class da user story US19 – Navegar para outros jogos.
 * <p>
 * Concentra as operações sobre o menu lateral do site (papergames.io) que usam
 * localizadores CSS/XPath e que são necessárias para consultar a secção
 * <em>Games</em>, ver qual é o jogo destacado e abrir a página de outro jogo.
 * A classe de teste {@code UserStory19Test} só chama os métodos desta classe e
 * valida os resultados.
 * </p>
 * <p>
 * Em janelas largas o menu lateral está sempre visível; em janelas estreitas fica
 * escondido e abre-se no botão ☰. O método {@link #openSideMenuIfHidden()} trata
 * dos dois casos.
 * </p>
 */
public class UserStory19 {

    /** Endereço da página do jogo. */
    public static final String URL = "https://papergames.io/en/battleship";

    /** Tempo máximo de espera por um elemento. */
    private static final Duration TIMEOUT = Duration.ofSeconds(15);

    /** Pequena pausa entre ações, para a execução se parecer com a de uma pessoa. */
    private static final long HUMAN_PAUSE_MS = 700;

    /** XPath da lista do menu lateral cujo título (caption) é "Games". */
    private static final String GAMES_LIST_XPATH = "//ul[caption[normalize-space()='Games']]";

    // ---------------------------------------------------------------------
    // Localizadores
    // ---------------------------------------------------------------------

    /** Botão "Consent" da janela de consentimento de cookies. */
    private static final By COOKIE_CONSENT_BUTTON = By.cssSelector("button.fc-cta-consent");

    /** Título "Games" da secção do menu lateral. */
    private static final By GAMES_CAPTION = By.xpath(GAMES_LIST_XPATH + "/caption");

    /** Links dos jogos da secção Games. */
    private static final By GAME_LINKS = By.xpath(GAMES_LIST_XPATH + "//li/a");

    /** Link destacado (jogo atual) da secção Games. */
    private static final By ACTIVE_GAME_LINK = By.xpath(GAMES_LIST_XPATH + "//a[@aria-current='page']");

    /** Botão ☰ que abre o menu lateral em janelas estreitas. */
    private static final By MENU_BUTTON = By.xpath("//button[.//*[name()='svg' and @data-icon='bars']]");

    private final WebDriver driver;
    private final WebDriverWait wait;

    /**
     * Cria o Page Object.
     *
     * @param driver o WebDriver já iniciado
     */
    public UserStory19(WebDriver driver) {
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
     * Garante que o menu lateral está à vista. Em janelas estreitas o menu está
     * fora do ecrã e é preciso clicar no botão ☰ para o abrir.
     */
    public void openSideMenuIfHidden() {
        wait.until(ExpectedConditions.presenceOfElementLocated(GAMES_CAPTION));
        if (!isInViewport(driver.findElement(GAMES_CAPTION))) {
            click(MENU_BUTTON);
            wait.until(d -> isInViewport(d.findElement(GAMES_CAPTION)));
        }
    }

    /**
     * Clica num jogo da secção Games do menu lateral.
     *
     * @param gameName o nome do jogo, tal como aparece no menu (ex.: "Connect 4")
     */
    public void clickGame(String gameName) {
        openSideMenuIfHidden();
        click(gameLink(gameName));
    }

    // ---------------------------------------------------------------------
    // Consultas (usadas nas asserções dos testes)
    // ---------------------------------------------------------------------

    /** @return {@code true} se o título "Games" do menu lateral está visível */
    public boolean isGamesSectionDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(GAMES_CAPTION));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** @return os nomes de todos os jogos listados na secção Games, pela ordem do menu */
    public List<String> getGameNames() {
        wait.until(d -> !d.findElements(GAME_LINKS).isEmpty());
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                List<String> names = new ArrayList<>();
                for (WebElement link : driver.findElements(GAME_LINKS)) {
                    names.add(link.getText().trim());
                }
                return names;
            } catch (StaleElementReferenceException e) {
                // O menu foi redesenhado enquanto lia; lê outra vez.
            }
        }
        return new ArrayList<>();
    }

    /**
     * Devolve o nome do jogo destacado na secção Games (o jogo da página atual).
     *
     * @return o nome do jogo destacado, ou "" se nenhum estiver destacado
     */
    public String getHighlightedGame() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(ACTIVE_GAME_LINK))
                    .getText().trim();
        } catch (TimeoutException e) {
            return "";
        }
    }

    /**
     * Espera que o jogo indicado passe a ser o destacado (depois de mudar de página).
     *
     * @param gameName o nome do jogo esperado
     * @return {@code true} se ficou destacado dentro do tempo limite
     */
    public boolean waitForHighlightedGame(String gameName) {
        try {
            return wait.ignoring(StaleElementReferenceException.class)
                    .until(d -> gameName.equals(d.findElement(ACTIVE_GAME_LINK).getText().trim()));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Espera que o endereço do browser passe a conter o caminho indicado.
     *
     * @param path o caminho esperado (ex.: "/en/connect4")
     * @return {@code true} se o endereço passou a conter o caminho dentro do tempo limite
     */
    public boolean waitForUrlContaining(String path) {
        try {
            return wait.until(ExpectedConditions.urlContains(path));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** @return o endereço atual do browser */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * Espera que o título da página contenha o texto indicado e devolve o título atual.
     *
     * @param text o texto esperado no título
     * @return o título da página no fim da espera
     */
    public String waitForTitleContaining(String text) {
        try {
            wait.until(ExpectedConditions.titleContains(text));
        } catch (TimeoutException e) {
            // Devolve o título que existir; o teste decide.
        }
        return driver.getTitle();
    }

    // ---------------------------------------------------------------------
    // Auxiliares
    // ---------------------------------------------------------------------

    /** Localizador do link de um jogo da secção Games, pelo nome. */
    private static By gameLink(String gameName) {
        return By.xpath(String.format("%s//li/a[normalize-space()='%s']", GAMES_LIST_XPATH, gameName));
    }

    /** Indica se o elemento está dentro da área visível da janela (o menu escondido fica à esquerda). */
    private boolean isInViewport(WebElement element) {
        Object inside = ((JavascriptExecutor) driver).executeScript(
                "var r = arguments[0].getBoundingClientRect();"
                        + "return r.width > 0 && r.height > 0 && r.left >= 0 && r.right <= window.innerWidth;",
                element);
        return Boolean.TRUE.equals(inside);
    }

    /**
     * Clica no elemento quando estiver clicável. Se um anúncio ou outro
     * elemento tapar o clique, repete o clique por JavaScript.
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
