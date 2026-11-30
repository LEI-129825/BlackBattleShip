package iscteiul.ista.blackbattleship.suite104983.tests;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import iscteiul.ista.blackbattleship.suite104983.pages.HomePage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

/**
 * Classe base da test suite Selenide do membro 104983 (US14, US19, US16 e US4).
 * <p>
 * Configura o Selenide e o listener do Allure uma vez por classe e, antes de cada teste,
 * abre um browser limpo na página do jogo e fecha a janela de cookies. No fim de cada
 * teste fecha o browser.
 * </p>
 */
abstract class BaseTest {

    /** Nickname usado nos testes. */
    protected static final String NICKNAME = "TesteGoncalo";

    /** Tamanho da janela, igual ao do cenário do Selenium IDE (TestSuite_104983.side). */
    protected static final String BROWSER_SIZE = "1552x832";

    /** Página do jogo, pronta a usar em cada teste. */
    protected HomePage homePage;

    /**
     * Configura o Selenide e regista o listener do Allure, que acrescenta os passos e
     * capturas de ecrã ao relatório. Usa a estratégia de carregamento "eager" porque as
     * páginas das salas carregam anúncios que nunca terminam.
     */
    @BeforeAll
    static void configureSelenide() {
        Configuration.browser = "chrome";
        Configuration.browserSize = BROWSER_SIZE;
        Configuration.timeout = 15_000;
        Configuration.pageLoadStrategy = "eager";
        SelenideLogger.addListener("AllureSelenide",
                new AllureSelenide().screenshots(true).savePageSource(false));
    }

    /** Remove o listener do Allure e repõe a estratégia de carregamento por omissão. */
    @AfterAll
    static void restoreConfiguration() {
        SelenideLogger.removeListener("AllureSelenide");
        Configuration.pageLoadStrategy = "normal";
    }

    /** Abre um browser limpo na página do jogo e aceita os cookies. */
    @BeforeEach
    void openGamePage() {
        homePage = Selenide.open(HomePage.URL, HomePage.class);
        homePage.acceptCookiesIfPresent();
    }

    /** Fecha o browser depois de cada teste. */
    @AfterEach
    void closeBrowser() {
        Selenide.closeWebDriver();
    }
}
