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
 * Page Object Class da user story US18 – Consultar as perguntas frequentes.
 * <p>
 * Encapsula a consulta da secção "Frequently asked questions" e das suas
 * 7 perguntas e respostas visíveis na página do Battleship.
 * </p>
 */
public class UserStory18 {

    private static final String URL = "https://papergames.io/en/battleship";

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By acceptCookiesButton = By.cssSelector("button.fc-cta-consent");
    private final By faqHeading = By.xpath(
            "//*[self::h1 or self::h2 or self::h3][contains(translate(normalize-space(.), " +
                    "'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'frequently asked questions')]");

    /**
     * Constrói o Page Object para a US18.
     *
     * @param driver instância ativa do {@link WebDriver}
     */
    public UserStory18(WebDriver driver) {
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
     * Verifica se a secção "Frequently asked questions" está visível.
     *
     * @return {@code true} se o título da FAQ estiver visível
     */
    public boolean isFaqSectionDisplayed() {
        WebElement heading = wait.until(ExpectedConditions.visibilityOfElementLocated(faqHeading));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", heading);
        return heading.isDisplayed();
    }

    /**
     * Devolve o contentor da secção FAQ.
     *
     * @return {@link WebElement} que envolve as perguntas e respostas
     */
    private WebElement getFaqContainer() {
        WebElement heading = wait.until(ExpectedConditions.visibilityOfElementLocated(faqHeading));
        return heading.findElement(By.xpath("./ancestor::*[self::section or self::div][1]"));
    }

    /**
     * Obtém a lista de elementos de pergunta ({@code h3}) dentro da secção FAQ.
     *
     * @return lista de {@link WebElement} correspondentes às perguntas
     */
    public List<WebElement> getFaqQuestions() {
        WebElement container = getFaqContainer();
        return container.findElements(By.xpath(".//h3[contains(normalize-space(.), '?')]"));
    }

    /**
     * Conta o número de perguntas apresentadas na FAQ.
     *
     * @return número de perguntas encontradas
     */
    public int getFaqQuestionCount() {
        return getFaqQuestions().size();
    }

    /**
     * Verifica se todas as perguntas da FAQ têm a respetiva resposta visível logo abaixo.
     *
     * @return {@code true} se todas as respostas estiverem visíveis e não vazias
     */
    public boolean areAllAnswersVisibleBelowQuestions() {
        List<WebElement> questions = getFaqQuestions();
        if (questions.isEmpty()) {
            return false;
        }
        for (WebElement question : questions) {
            if (!question.isDisplayed()) {
                return false;
            }
            List<WebElement> followingAnswers = question.findElements(
                    By.xpath("./following-sibling::*[self::p or self::dd or self::div][1]"));
            if (followingAnswers.isEmpty()) {
                // Caso a pergunta esteja dentro de um wrapper próprio, procura no irmão seguinte do pai
                followingAnswers = question.findElements(
                        By.xpath("./parent::*/following-sibling::*[self::p or self::dd or self::div][1]"));
            }
            if (followingAnswers.isEmpty()
                    || !followingAnswers.get(0).isDisplayed()
                    || followingAnswers.get(0).getText().trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Obtém o texto da resposta à pergunta "Is Battleship free on papergames.io?".
     *
     * @return texto da resposta em minúsculas, ou string vazia se não for encontrada
     */
    public String getFreeToPlayAnswerLowerCase() {
        WebElement container = getFaqContainer();
        List<WebElement> matches = container.findElements(By.xpath(
                ".//h3[contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), " +
                        "'is battleship free on papergames.io?')]"));
        if (matches.isEmpty()) {
            return "";
        }
        WebElement question = matches.get(0);
        List<WebElement> answer = question.findElements(
                By.xpath("./following-sibling::*[self::p or self::dd or self::div][1]"));
        if (answer.isEmpty()) {
            answer = question.findElements(
                    By.xpath("./parent::*/following-sibling::*[self::p or self::dd or self::div][1]"));
        }
        return answer.isEmpty() ? "" : answer.get(0).getText().toLowerCase(Locale.ROOT);
    }
}