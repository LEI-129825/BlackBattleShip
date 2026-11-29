package iscteiul.ista.blackbattleship.suite129873.tests;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import iscteiul.ista.blackbattleship.suite129873.pages.HomePage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

/**
 * Base class of the Selenide test suite of member 129873.
 * <p>
 * Configures Selenide and the Allure listener once, and before each test opens a clean browser
 * on the game page and closes the cookie consent dialog. After each test the browser is closed.
 * </p>
 */
abstract class BaseTest {

    /** Nickname used in the tests. */
    protected static final String NICKNAME = "TesteMartim";

    /** Home page of the game, ready to use in each test. */
    protected HomePage homePage;

    /** Configures Selenide and registers the Allure listener, which adds steps and screenshots to the report. */
    @BeforeAll
    static void configureSelenide() {
        Configuration.browser = "chrome";
        Configuration.browserSize = "1400x900";
        Configuration.timeout = 15_000;
        SelenideLogger.addListener("AllureSelenide",
                new AllureSelenide().screenshots(true).savePageSource(false));
    }

    /** Removes the Allure listener after all the tests of the class. */
    @AfterAll
    static void removeAllureListener() {
        SelenideLogger.removeListener("AllureSelenide");
    }

    /** Opens a clean browser on the game page and accepts the cookies. */
    @BeforeEach
    void openGamePage() {
        homePage = Selenide.open(HomePage.URL, HomePage.class);
        homePage.acceptCookiesIfPresent();
    }

    /** Closes the browser after each test. */
    @AfterEach
    void closeBrowser() {
        Selenide.closeWebDriver();
    }
}
