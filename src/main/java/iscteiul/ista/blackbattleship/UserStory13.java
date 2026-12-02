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
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object Class da user story US13 – Consultar a classificação diária.
 * <p>
 * Concentra as operações sobre a página do jogo de batalha naval (papergames.io)
 * que usam localizadores CSS/XPath e que são necessárias para consultar a
 * classificação do torneio diário: a mensagem <em>Daily leaderboard, ends in</em>,
 * a contagem decrescente, as linhas da classificação (posição, nome e pontuação)
 * e o link <em>See all</em>, que abre a página completa do torneio diário.
 * A classe de teste {@code UserStory13Test} só chama os métodos desta classe e
 * valida os resultados.
 * </p>
 * <p>
 * A classificação fica no cartão dos modos de jogo ({@code div.area-buttons}) e
 * as linhas são carregadas de forma assíncrona depois de a página abrir, por isso
 * as consultas esperam até que existam.
 * </p>
 */
public class UserStory13 {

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

    /** Texto "Daily leaderboard, ends in". */
    private static final By DAILY_LEADERBOARD_LABEL = By.xpath(
            "//div[contains(@class,'area-buttons')]//span[contains(normalize-space(.), 'Daily leaderboard, ends in')]");

    /** Contagem decrescente até ao fim do torneio diário (hh:mm:ss). */
    private static final By COUNTDOWN = By.cssSelector("div.area-buttons countdown.count-down");

    /** Linhas da classificação diária (uma por jogador). */
    private static final By LEADERBOARD_ROWS =
            By.cssSelector("div.area-buttons app-tournament-leaderboard tr.item");

    /** Dentro de uma linha: a primeira célula, com a posição (ex.: "1."). */
    private static final By ROW_POSITION = By.cssSelector("td:first-child");

    /** Dentro de uma linha: o nome do jogador. */
    private static final By ROW_PLAYER_NAME = By.cssSelector(".player-name");

    /** Dentro de uma linha: a pontuação (última célula, alinhada à direita). */
    private static final By ROW_SCORE = By.cssSelector("td.text-end");

    /** Link "See all", que abre a página do torneio diário. */
    private static final By SEE_ALL_LINK = By.xpath(
            "//div[contains(@class,'area-buttons')]//a[normalize-space(.)='See all']");

    private final WebDriver driver;
    private final WebDriverWait wait;

    /**
     * Cria o Page Object.
     *
     * @param driver o WebDriver já iniciado
     */
    public UserStory13(WebDriver driver) {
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

    /** Clica no link "See all" da classificação diária. */
    public void clickSeeAll() {
        WebElement link = wait.until(ExpectedConditions.elementToBeClickable(SEE_ALL_LINK));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", link);
        pause();
        try {
            link.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", link);
        }
    }

    /**
     * Espera o número de segundos indicado (usado para ver a contagem a diminuir).
     *
     * @param seconds quantos segundos esperar
     */
    public void waitSeconds(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ---------------------------------------------------------------------
    // Consultas (usadas nas asserções dos testes)
    // ---------------------------------------------------------------------

    /** @return {@code true} se o texto "Daily leaderboard, ends in" está visível */
    public boolean isDailyLeaderboardLabelDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(DAILY_LEADERBOARD_LABEL)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** @return o texto da etiqueta da classificação (esperado: "Daily leaderboard, ends in") */
    public String getDailyLeaderboardLabel() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(DAILY_LEADERBOARD_LABEL)).getText().trim();
    }

    /**
     * Devolve a contagem decrescente, sem espaços (ex.: "18:53:11").
     *
     * @return o texto da contagem decrescente
     */
    public String getCountdown() {
        WebElement countdown = wait.until(ExpectedConditions.visibilityOfElementLocated(COUNTDOWN));
        return countdown.getAttribute("textContent").replaceAll("\\s", "");
    }

    /**
     * Converte uma contagem no formato hh:mm:ss em segundos.
     *
     * @param countdown a contagem, por exemplo "18:53:11"
     * @return o total de segundos
     */
    public static int toSeconds(String countdown) {
        String[] parts = countdown.split(":");
        return Integer.parseInt(parts[0]) * 3600 + Integer.parseInt(parts[1]) * 60 + Integer.parseInt(parts[2]);
    }

    /**
     * Lê as linhas da classificação diária. Cada linha é um array com três textos:
     * posição (ex.: "1."), nome do jogador e pontuação.
     *
     * @return as linhas da classificação, pela ordem em que aparecem
     */
    public List<String[]> getLeaderboardRows() {
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(LEADERBOARD_ROWS));
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                List<String[]> rows = new ArrayList<>();
                for (WebElement row : driver.findElements(LEADERBOARD_ROWS)) {
                    rows.add(new String[] {
                            text(row.findElement(ROW_POSITION)),
                            text(row.findElement(ROW_PLAYER_NAME)),
                            text(row.findElement(ROW_SCORE))
                    });
                }
                return rows;
            } catch (StaleElementReferenceException e) {
                // A classificação foi atualizada durante a leitura; lê outra vez.
                pause();
            }
        }
        throw new IllegalStateException("A classificação diária mudou durante todas as leituras");
    }

    /** @return {@code true} se o link "See all" está visível */
    public boolean isSeeAllLinkDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(SEE_ALL_LINK)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Espera que abra a página de um torneio ({@code /en/t/<código>}).
     *
     * @return {@code true} se o endereço passou a ser o de um torneio
     */
    public boolean waitForDailyTournamentPage() {
        try {
            return wait.until(ExpectedConditions.urlMatches("/en/t/[A-Za-z0-9_-]+$"));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** @return o endereço atual do browser */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    // ---------------------------------------------------------------------
    // Auxiliares
    // ---------------------------------------------------------------------

    /**
     * Devolve o texto de um elemento. Usa {@code textContent} porque as linhas da
     * classificação podem estar fora da zona visível do cartão (que tem scroll),
     * e nesse caso {@code getText()} devolve uma string vazia.
     */
    private String text(WebElement element) {
        return element.getAttribute("textContent").trim();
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
