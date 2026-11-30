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
 * Page Object Class da user story US14 – Consultar o ranking RANKA.
 * <p>
 * Concentra as operações sobre a página do jogo de batalha naval (papergames.io)
 * que usam localizadores CSS/XPath e que são necessárias para consultar a secção
 * <em>RANKA</em> (ranking geral dos últimos 30 dias) e abrir a sua explicação
 * através do link <em>Learn more</em>. A classe de teste {@code UserStory14Test}
 * só chama os métodos desta classe e valida os resultados.
 * </p>
 * <p>
 * As linhas do ranking são carregadas de forma assíncrona depois de a página abrir,
 * por isso as consultas esperam até que existam.
 * </p>
 */
public class UserStory14 {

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

    /** Cartão da secção RANKA. */
    private static final By RANKA_SECTION = By.cssSelector("div.area-ranka");

    /** Título "RANKA" da secção. */
    private static final By RANKA_TITLE = By.cssSelector("div.area-ranka > label");

    /** Parágrafo "General ranking since 30 days." (inclui o link Learn more). */
    private static final By RANKA_DESCRIPTION = By.cssSelector("div.area-ranka > p");

    /** Link "Learn more" da secção RANKA. */
    private static final By LEARN_MORE_LINK = By.cssSelector("div.area-ranka a[href='/en/blog/ranka']");

    /** Linhas do ranking (uma por jogador; a linha de cabeçalho não tem a classe item). */
    private static final By RANKING_ROWS = By.cssSelector("div.area-ranka tr.item");

    /** Dentro de uma linha: a primeira célula, com a posição (ex.: "1."). */
    private static final By ROW_POSITION = By.cssSelector("td:first-child");

    /** Dentro de uma linha: o nome do jogador. */
    private static final By ROW_PLAYER_NAME = By.cssSelector(".player-name");

    /** Dentro de uma linha: a pontuação (última célula, alinhada à direita). */
    private static final By ROW_SCORE = By.cssSelector("td.text-end");

    private final WebDriver driver;
    private final WebDriverWait wait;

    /**
     * Cria o Page Object.
     *
     * @param driver o WebDriver já iniciado
     */
    public UserStory14(WebDriver driver) {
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

    /** Desloca a página até à secção RANKA, como faria uma pessoa a ler a página. */
    public void scrollToRanka() {
        WebElement section = wait.until(ExpectedConditions.presenceOfElementLocated(RANKA_SECTION));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'});", section);
        pause();
    }

    /** Clica no link "Learn more" da secção RANKA. */
    public void clickLearnMore() {
        scrollToRanka();
        WebElement link = wait.until(ExpectedConditions.elementToBeClickable(LEARN_MORE_LINK));
        try {
            link.click();
        } catch (ElementClickInterceptedException e) {
            // Um anúncio tapou o link: clica por JavaScript.
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", link);
        }
        pause();
    }

    // ---------------------------------------------------------------------
    // Consultas (usadas nas asserções dos testes)
    // ---------------------------------------------------------------------

    /** @return {@code true} se a secção RANKA está visível */
    public boolean isRankaSectionDisplayed() {
        return isVisible(RANKA_SECTION);
    }

    /** @return o texto do título da secção (deve ser "RANKA") */
    public String getRankaTitle() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(RANKA_TITLE)).getText().trim();
    }

    /** @return o texto descritivo da secção (inclui "General ranking since 30 days.") */
    public String getRankaDescription() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(RANKA_DESCRIPTION)).getText().trim();
    }

    /** @return {@code true} se o link "Learn more" está visível na secção RANKA */
    public boolean isLearnMoreLinkDisplayed() {
        return isVisible(LEARN_MORE_LINK);
    }

    /**
     * Lê as linhas do ranking. Espera até que exista pelo menos uma linha,
     * porque o ranking é carregado depois de a página abrir.
     *
     * @return uma lista com uma entrada por linha: {posição, nome, pontuação}
     */
    public List<String[]> getRankingRows() {
        scrollToRanka();
        try {
            wait.ignoring(StaleElementReferenceException.class)
                    .until(d -> !d.findElements(RANKING_ROWS).isEmpty());
        } catch (TimeoutException e) {
            return new ArrayList<>();
        }
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                List<String[]> rows = new ArrayList<>();
                for (WebElement row : driver.findElements(RANKING_ROWS)) {
                    rows.add(new String[] {
                            textOf(row, ROW_POSITION),
                            textOf(row, ROW_PLAYER_NAME),
                            textOf(row, ROW_SCORE)
                    });
                }
                return rows;
            } catch (StaleElementReferenceException e) {
                // A tabela foi atualizada enquanto lia; lê outra vez.
            }
        }
        return new ArrayList<>();
    }

    /**
     * Espera que o browser abra a página da explicação do RANKA.
     *
     * @return {@code true} se o endereço passou a conter {@code /en/blog/ranka}
     */
    public boolean waitForRankaBlogPage() {
        try {
            return wait.until(ExpectedConditions.urlContains("/en/blog/ranka"));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** @return o endereço atual do browser */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * Espera que o título da página seja o indicado e devolve o título atual.
     *
     * @param expected o título esperado
     * @return o título da página no fim da espera
     */
    public String waitForTitle(String expected) {
        try {
            wait.until(ExpectedConditions.titleIs(expected));
        } catch (TimeoutException e) {
            // Devolve o título que existir; o teste decide.
        }
        return driver.getTitle();
    }

    // ---------------------------------------------------------------------
    // Auxiliares
    // ---------------------------------------------------------------------

    /** Texto (sem espaços nas pontas) de um elemento dentro de uma linha, ou "" se não existir. */
    private static String textOf(WebElement row, By locator) {
        List<WebElement> found = row.findElements(locator);
        return found.isEmpty() ? "" : found.get(0).getText().trim();
    }

    /** Espera que o elemento fique visível; devolve {@code false} se não ficar dentro do tempo limite. */
    private boolean isVisible(By locator) {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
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
