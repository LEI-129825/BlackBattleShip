package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Page Test Class da user story US16 – Ver os meus torneios.
 * <p>
 * Testes de aceitação (caixa-preta) derivados do cenário {@code UserStoryTest16}
 * do ficheiro {@code TestSuite_104983.side}. Cada teste corresponde a um
 * critério de aceitação do Product Backlog e começa num browser limpo, ou seja,
 * numa sessão nova, sem torneios.
 * </p>
 */
class UserStory16Test {

    /** Nickname usado para criar a sessão de convidado. */
    private static final String NICKNAME = "TesteGoncalo";

    private WebDriver driver;
    private UserStory16 page;

    /** Abre um browser novo, a página do jogo e fecha a janela de cookies. */
    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        page = new UserStory16(driver);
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
     * CA16.1 – Dado que estou no site, então o menu lateral tem a opção My tournaments.
     */
    @Test
    @DisplayName("CA16.1 – O menu lateral tem a opção My tournaments")
    void ca16_1_menuTemMyTournaments() {
        assertTrue(page.isMyTournamentsLinkDisplayed(), "O menu lateral deve ter a opção My tournaments");
        assertEquals("My tournaments", page.getMyTournamentsLinkText(),
                "A opção do menu lateral deve chamar-se My tournaments");
    }

    /**
     * CA16.2 – Dado que estou no site, quando clico em My tournaments, então abre a
     * página com o título My tournaments. O jogador escolhe primeiro um nickname,
     * porque sem sessão o site mostra apenas "You are not authenticated".
     */
    @Test
    @DisplayName("CA16.2 – Clicar em My tournaments abre a página com o título My tournaments")
    void ca16_2_abrePaginaMyTournaments() {
        page.createGuestSession(NICKNAME);

        page.clickMyTournaments();

        assertTrue(page.waitForUrlContaining("/en/t/my-tournaments"),
                "Deve abrir /en/t/my-tournaments, mas o endereço é " + page.getCurrentUrl());
        assertEquals("My tournaments", page.getPageHeading(),
                "A página deve ter o título My tournaments");
    }

    /**
     * CA16.3 – Dado que uso uma sessão nova, sem torneios, quando abro My tournaments,
     * então é mostrada a mensagem You don't have any tournaments yet. e o botão
     * Create tournament.
     */
    @Test
    @DisplayName("CA16.3 – Sessão nova: mensagem 'You don't have any tournaments yet.' e botão Create tournament")
    void ca16_3_sessaoNovaSemTorneios() {
        page.createGuestSession(NICKNAME);

        page.clickMyTournaments();

        assertTrue(page.getNoTournamentsMessage().contains("You don't have any tournaments yet."),
                "Deve aparecer a mensagem You don't have any tournaments yet.");
        assertTrue(page.isCreateTournamentButtonDisplayed(), "Deve existir o botão Create tournament");
        assertEquals("Create tournament", page.getCreateTournamentButtonText(),
                "O botão deve chamar-se Create tournament");
    }
}
