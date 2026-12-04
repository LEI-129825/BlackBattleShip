package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Locale;

/**
 * Page Object Class da user story US17 – Ler as regras do jogo.
 * <p>
 * Encapsula a interação com a secção "Rules of Battleship game online"
 * e as respetivas subsecções "Gifts" e "Weapons".
 * </p>
 */
public class UserStory17 {

    private static final String URL = "https://papergames.io/en/battleship";

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By acceptCookiesButton = By.cssSelector("button.fc-cta-consent");
    private final By rulesHeading = By.xpath(
            "//*[self::h1 or self::h2 or self::h3][contains(translate(normalize-space(.), " +
                    "'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'rules of battleship game online')]");
    private final By giftsHeading = By.xpath(
            "//*[self::h2 or self::h3 or self::h4][contains(translate(normalize-space(.), " +
                    "'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'gifts')]");
    private final By weaponsHeading = By.xpath(
            "//*[self::h2 or self::h3 or self::h4][contains(translate(normalize-space(.), " +
                    "'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'weapons')]");

    /**
     * Constrói o Page Object para a US17.
     *
     * @param driver instância ativa do {@link WebDriver}
     */
    public UserStory17(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    /** Abre a página principal do Battleship. */
    public void open() {
        driver.get(URL);
    }

    /** Fecha a janela de consentimento de cookies caso esteja visível. */
    public void acceptCookiesIfPresent() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(4));
            WebElement btn = shortWait.until(ExpectedConditions.elementToBeClickable(acceptCookiesButton));
            btn.click();
        } catch (TimeoutException ignored) {
            // O banner de cookies pode não surgir em todas as execuções
        }
    }

    /**
     * Verifica se a secção "Rules of Battleship game online" está visível.
     *
     * @return {@code true} se o título das regras estiver apresentado
     */
    public boolean isRulesSectionDisplayed() {
        WebElement heading = wait.until(ExpectedConditions.visibilityOfElementLocated(rulesHeading));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", heading);
        return heading.isDisplayed();
    }

    /**
     * Obtém todo o texto normalizado da secção de regras.
     *
     * @return texto das regras em minúsculas
     */
    public String getRulesSectionTextLowerCase() {
        WebElement heading = wait.until(ExpectedConditions.visibilityOfElementLocated(rulesHeading));
        WebElement container = heading.findElement(By.xpath("./ancestor::*[self::section or self::div][1]"));
        return container.getText().toLowerCase(Locale.ROOT);
    }

    /**
     * Verifica se a grelha 10x10 e os tamanhos da frota (5, 4, 3, 3 e 2) são explicados.
     *
     * @return {@code true} se a dimensão da grelha e os navios constarem nas regras
     */
    public boolean hasGridAndFleetRules() {
        String text = getRulesSectionTextLowerCase();
        boolean hasGrid = text.contains("10×10") || text.contains("10x10") || text.contains("10 by 10");
        boolean hasShips = text.contains("5") && text.contains("4") && text.contains("3") && text.contains("2");
        return hasGrid && hasShips;
    }

    /**
     * Verifica se as regras explicam o novo disparo após acerto e a condição de vitória.
     *
     * @return {@code true} se ambas as mecânicas estiverem descritas
     */
    public boolean hasTurnAndVictoryRules() {
        String text = getRulesSectionTextLowerCase();
        boolean hasExtraShot = text.contains("hit") && (text.contains("again") || text.contains("another") || text.contains("extra"));
        boolean hasVictory = text.contains("sink") || text.contains("sunk") || text.contains("fleet");
        return hasExtraShot && hasVictory;
    }

    /**
     * Verifica se as subsecções "Gifts" e "Weapons" estão visíveis.
     *
     * @return {@code true} se ambas as subsecções existirem e estiverem visíveis
     */
    public boolean areGiftsAndWeaponsSubsectionsDisplayed() {
        List<WebElement> gifts = driver.findElements(giftsHeading);
        List<WebElement> weapons = driver.findElements(weaponsHeading);
        return !gifts.isEmpty() && gifts.get(0).isDisplayed()
                && !weapons.isEmpty() && weapons.get(0).isDisplayed();
    }

    /**
     * Verifica se as quatro armas são descritas nas regras.
     *
     * @return {@code true} se Simple missile, Big missile, Missile rain e Nuclear missile surgirem no texto
     */
    public boolean areAllFourWeaponsDescribed() {
        String text = getRulesSectionTextLowerCase();
        return text.contains("simple missile")
                && text.contains("big missile")
                && text.contains("missile rain")
                && text.contains("nuclear missile");
    }
}