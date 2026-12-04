package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Page Test Class da user story US17 – Ler as regras do jogo.
 * <p>
 * Testes de aceitação (caixa-preta) derivados do cenário {@code UserStoryTest17}
 * do ficheiro {@code TestSuite_129862.side}.
 * </p>
 */
class UserStory17Test {

    private WebDriver driver;
    private UserStory17 page;

    /** Abre o Chrome com largura superior a 1280 px e aceita cookies se surgirem. */
    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().setSize(new Dimension(1440, 900));
        page = new UserStory17(driver);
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
     * CA17.1 – Dado que abro a página do jogo, então existe a secção Rules of Battleship game online.
     */
    @Test
    @DisplayName("CA17.1 – A secção Rules of Battleship game online está visível")
    void ca17_1_seccaoRegrasVisivel() {
        assertTrue(page.isRulesSectionDisplayed(),
                "A secção 'Rules of Battleship game online' deve estar visível");
    }

    /**
     * CA17.2 – Dado que leio as regras, então é explicado que a grelha é de 10x10
     * e que a frota tem navios de 5, 4, 3, 3 e 2 casas.
     */
    @Test
    @DisplayName("CA17.2 – As regras explicam a grelha 10x10 e a composição da frota")
    void ca17_2_grelhaEFrotaExplicadas() {
        assertTrue(page.hasGridAndFleetRules(),
                "As regras devem mencionar a grelha 10x10 e os navios de 5, 4, 3, 3 e 2 casas");
    }

    /**
     * CA17.3 – Dado que leio as regras, então é explicado que um acerto dá direito
     * a novo disparo e que vence quem afundar toda a frota adversária.
     */
    @Test
    @DisplayName("CA17.3 – As regras explicam o disparo extra após acerto e a condição de vitória")
    void ca17_3_disparoExtraEVitoriaExplicados() {
        assertTrue(page.hasTurnAndVictoryRules(),
                "As regras devem explicar o disparo extra após acerto e a vitória ao afundar a frota");
    }

    /**
     * CA17.4 – Dado que leio as regras, então as secções Gifts e Weapons descrevem
     * os presentes e as quatro armas (Simple missile, Big missile, Missile rain e Nuclear missile).
     */
    @Test
    @DisplayName("CA17.4 – As subsecções Gifts e Weapons descrevem os presentes e as 4 armas")
    void ca17_4_giftsEWeaponsDescritos() {
        assertTrue(page.areGiftsAndWeaponsSubsectionsDisplayed(),
                "As subsecções 'Gifts' e 'Weapons' devem estar visíveis");
        assertTrue(page.areAllFourWeaponsDescribed(),
                "As quatro armas devem estar descritas nas regras");
    }
}