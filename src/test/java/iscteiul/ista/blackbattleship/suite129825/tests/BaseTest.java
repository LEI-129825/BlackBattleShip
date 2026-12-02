package iscteiul.ista.blackbattleship.suite129825.tests;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import iscteiul.ista.blackbattleship.suite129825.pages.HomePage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

/**
 * Classe base da test suite Selenide do membro 129825 (US2, US13, US15 e US7).
 * <p>
 * Configura o Selenide e o listener do Allure uma vez por classe e, antes de cada teste,
 * abre um browser limpo na página do jogo e fecha a janela de cookies. No fim de cada
 * teste fecha o browser. Substitui o {@code setUp}/{@code tearDown} repetido em cada
 * Page Test Class da Parte 1.
 * </p>
 */
abstract class BaseTest {

    /** Nickname usado nos testes (entre 3 e 30 caracteres, como o campo exige). */
    protected static final String NICKNAME = "Tester129825";

    /** Tamanho da janela, igual ao do cenário do Selenium IDE (TestSuite_129825.side). */
    protected static final String BROWSER_SIZE = "1552x832";

    /** Página do jogo, pronta a usar em cada teste. */
    protected HomePage homePage;

    /** Configura o Selenide e regista o listener do Allure (passos e capturas de ecrã no relatório). */
    @BeforeAll
    static void configureSelenide() {
        Configuration.browser = "chrome";
        Configuration.browserSize = BROWSER_SIZE;
        Configuration.timeout = 15_000;
        SelenideLogger.addListener("AllureSelenide",
                new AllureSelenide().screenshots(true).savePageSource(false));
    }

    /** Remove o listener do Allure. */
    @AfterAll
    static void removeAllureListener() {
        SelenideLogger.removeListener("AllureSelenide");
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
