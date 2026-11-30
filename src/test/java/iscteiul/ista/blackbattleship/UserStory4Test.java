package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Page Test Class da user story US4 – Jogar com um amigo.
 * <p>
 * Testes de aceitação (caixa-preta) derivados do cenário {@code UserStoryTest4}
 * do ficheiro {@code TestSuite_104983.side}. Cada teste corresponde a um
 * critério de aceitação do Product Backlog. O cenário do Selenium IDE só controla
 * um browser, por isso cobre a criação da sala (CA4.1 e CA4.2); os critérios
 * CA4.3 e CA4.4 precisam de um segundo browser, que faz de amigo, e só existem
 * nesta classe.
 * </p>
 */
class UserStory4Test {

    /** Nickname de quem cria a sala. */
    private static final String HOST_NICKNAME = "AnfitriaoGoncalo";

    /** Nickname do amigo que entra pelo link. */
    private static final String FRIEND_NICKNAME = "AmigoGoncalo";

    private WebDriver hostDriver;
    private WebDriver friendDriver;
    private UserStory4 host;

    /** Abre o browser do anfitrião na página do jogo e fecha a janela de cookies. */
    @BeforeEach
    void setUp() {
        hostDriver = newBrowser();
        host = new UserStory4(hostDriver);
        host.open();
        host.acceptCookiesIfPresent();
    }

    /** Fecha os browsers no fim de cada teste. */
    @AfterEach
    void tearDown() {
        if (friendDriver != null) {
            friendDriver.quit();
        }
        if (hostDriver != null) {
            hostDriver.quit();
        }
    }

    /**
     * CA4.1 – Dado que abro a página do jogo, então existe o botão Play with a friend.
     */
    @Test
    @DisplayName("CA4.1 – Existe o botão Play with a friend")
    void ca4_1_existeBotaoPlayWithAFriend() {
        assertTrue(host.isPlayWithFriendButtonDisplayed(), "O botão Play with a friend deve estar visível");
    }

    /**
     * CA4.2 – Dado que estou na página do jogo, quando clico em Play with a friend,
     * então são mostrados o link da sala, um código QR e o botão Leave room.
     */
    @Test
    @DisplayName("CA4.2 – Play with a friend mostra o link da sala, o código QR e Leave room")
    void ca4_2_salaComLinkQrELeaveRoom() {
        host.createRoom(HOST_NICKNAME);

        String link = host.getInviteLink();
        assertTrue(link.matches("https://papergames\\.io/en/r/[^/]+/[^/]+"),
                "O link da sala deve ser do tipo /en/r/<sala>/<código>, mas é '" + link + "'");
        assertTrue(host.isQrCodeDisplayed(), "Deve ser mostrado o código QR da sala");
        assertTrue(host.isLeaveRoomButtonDisplayed(), "Deve existir o botão Leave room");
    }

    /**
     * CA4.3 – Dado que outro jogador abre o link noutro browser, então vê a mensagem
     * &lt;o meu nickname&gt; wants to play with you! e o botão Play (com o código secreto
     * já preenchido).
     */
    @Test
    @DisplayName("CA4.3 – Quem abre o link vê '<nickname> wants to play with you!' e o botão Play")
    void ca4_3_amigoVeConvite() {
        host.createRoom(HOST_NICKNAME);
        String link = host.getInviteLink();
        assertFalse(link.isEmpty(), "A sala deve mostrar o link de convite");

        UserStory4 friend = openFriendBrowser();
        friend.openInviteLink(link);

        assertEquals(HOST_NICKNAME + " wants to play with you!", friend.getInvitationMessage(),
                "O amigo deve ver a mensagem de convite com o nickname do anfitrião");
        assertTrue(friend.isPlayButtonDisplayed(), "O amigo deve ver o botão Play");
        assertTrue(link.endsWith("/" + friend.getSecretCode()),
                "O código secreto deve vir preenchido com o código do link " + link);
    }

    /**
     * CA4.4 – Dado que o amigo clica em Play e escolhe um nickname, então a partida
     * começa para os dois e cada um vê o nickname do outro no topo do ecrã.
     */
    @Test
    @DisplayName("CA4.4 – A partida começa e cada jogador vê o nickname do outro no topo")
    void ca4_4_partidaComecaParaOsDois() {
        host.createRoom(HOST_NICKNAME);
        String link = host.getInviteLink();
        assertFalse(link.isEmpty(), "A sala deve mostrar o link de convite");

        UserStory4 friend = openFriendBrowser();
        friend.openInviteLink(link);
        friend.joinRoom(FRIEND_NICKNAME);

        assertTrue(friend.waitForPlayerInTopBar(HOST_NICKNAME),
                "O amigo deve ver o nickname do anfitrião no topo do ecrã de jogo");
        assertTrue(host.waitForPlayerInTopBar(FRIEND_NICKNAME),
                "O anfitrião deve ver o nickname do amigo no topo do ecrã de jogo");
    }

    // ---------------------------------------------------------------------
    // Auxiliares
    // ---------------------------------------------------------------------

    /** Abre o segundo browser (o do amigo), noutra sessão, e devolve o seu Page Object. */
    private UserStory4 openFriendBrowser() {
        friendDriver = newBrowser();
        UserStory4 friend = new UserStory4(friendDriver);
        friend.open();
        friend.acceptCookiesIfPresent();
        return friend;
    }

    /**
     * Cria um Chrome novo. Usa a estratégia EAGER porque as páginas das salas carregam
     * anúncios que nunca terminam e o carregamento normal esgotaria o tempo.
     */
    private static WebDriver newBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        return driver;
    }
}
