package iscteiul.ista.blackbattleship.suite129862.tests;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import iscteiul.ista.blackbattleship.suite129862.pages.HomePage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

/**
 * Classe base da test suite Selenide do aluno 129862.
 * Configura o Selenide e o listener do Allure, abre a página do jogo
 * antes de cada teste e fecha o browser no final de cada execução.
 */
public abstract class BaseTest {

    protected static final String NICKNAME = "TesteJoao129862";
    protected HomePage homePage;

    @BeforeAll
    static void configureSelenide() {
        Configuration.browser = "chrome";
        Configuration.browserSize = "1400x900";
        Configuration.timeout = 15_000;
        SelenideLogger.addListener("AllureSelenide",
                new AllureSelenide().screenshots(true).savePageSource(false));
    }

    @AfterAll
    static void removeAllureListener() {
        SelenideLogger.removeListener("AllureSelenide");
    }

    @BeforeEach
    void openGamePage() {
        homePage = Selenide.open(HomePage.URL, HomePage.class);
        homePage.acceptCookiesIfPresent();
    }

    @AfterEach
    void closeBrowser() {
        Selenide.closeWebDriver();
    }
}