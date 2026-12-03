package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Page Test Class da user story US18 – Consultar as perguntas frequentes.
 * <p>
 * Testes de aceitação (caixa-preta) derivados do cenário {@code UserStoryTest18}
 * do ficheiro {@code TestSuite_129862.side}.
 * </p>
 */
class UserStory18Test {

    private WebDriver driver;
    private UserStory18 page;

    /** Abre o Chrome com largura superior a 1280 px e aceita cookies se surgirem. */
    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().setSize(new Dimension(1440, 900));
        page = new UserStory18(driver);
        page.open();
        page.acceptCookiesIfPresent();
    }

    /** Fecha o browser no fim de cada teste. */
    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * CA18.1 – Dado que abro a página do jogo, então existe a secção
     * Frequently asked questions, com 7 perguntas.
     */
    @Test
    @DisplayName("CA18.1 – A secção Frequently asked questions existe e tem 7 perguntas")
    void ca18_1_seccaoFaqComSetePerguntas() {
        assertTrue(page.isFaqSectionDisplayed(),
                "A secção 'Frequently asked questions' deve estar visível");
        assertEquals(7, page.getFaqQuestionCount(),
                "A FAQ deve conter exatamente 7 perguntas");
    }

    /**
     * CA18.2 – Dado que vejo a FAQ, então cada pergunta tem a resposta visível logo abaixo.
     */
    @Test
    @DisplayName("CA18.2 – Cada pergunta tem a resposta visível logo abaixo")
    void ca18_2_todasAsRespostasVisiveis() {
        assertTrue(page.areAllAnswersVisibleBelowQuestions(),
                "Todas as 7 perguntas devem ter a respetiva resposta visível logo abaixo");
    }

    /**
     * CA18.3 – Dado que leio a pergunta Is Battleship free on papergames.io?,
     * então a resposta indica que o jogo é gratuito e que se pode jogar como convidado.
     */
    @Test
    @DisplayName("CA18.3 – A resposta indica que o jogo é gratuito e jogável como convidado")
    void ca18_3_respostaGratuitoEConvidado() {
        String answer = page.getFreeToPlayAnswerLowerCase();
        assertTrue(answer.contains("free"),
                "A resposta deve indicar que o jogo é gratuito ('free')");
        assertTrue(answer.contains("guest"),
                "A resposta deve indicar que se pode jogar como convidado ('guest')");
    }
}