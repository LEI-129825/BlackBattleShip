package iscteiul.ista.blackbattleship.suite104983.tests;

import com.codeborne.selenide.SelenideConfig;
import com.codeborne.selenide.SelenideDriver;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import io.qameta.allure.Story;
import iscteiul.ista.blackbattleship.suite104983.pages.HomePage;
import iscteiul.ista.blackbattleship.suite104983.pages.RoomPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.matchText;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de aceitação da user story US4 – Jogar com um amigo (versão Selenide).
 * <p>
 * O anfitrião usa o browser por omissão do Selenide. Nos critérios CA4.3 e CA4.4, o amigo
 * usa um segundo browser, criado com {@link SelenideDriver}, que é a forma do Selenide
 * controlar vários browsers ao mesmo tempo. As páginas-objeto abertas com
 * {@code friend.open(url, RoomPage.class)} ficam ligadas a esse segundo browser.
 * </p>
 */
@Epic("BlackBattleship")
@Feature("US4 – Jogar com um amigo")
class UserStory4SelenideTest extends BaseTest {

    /** Nickname de quem cria a sala. */
    private static final String HOST_NICKNAME = "AnfitriaoGoncalo";

    /** Nickname do amigo que entra pelo link. */
    private static final String FRIEND_NICKNAME = "AmigoGoncalo";

    /** Browser do amigo (só existe nos testes que precisam dele). */
    private SelenideDriver friend;

    /** Fecha o browser do amigo, se tiver sido aberto. */
    @AfterEach
    void closeFriendBrowser() {
        if (friend != null) {
            friend.close();
            friend = null;
        }
    }

    /** CA4.1 – Existe o botão Play with a friend. */
    @Test
    @Story("CA4.1")
    @DisplayName("CA4.1 – Existe o botão Play with a friend")
    void ca4_1_playWithFriendButtonExists() {
        homePage.playWithFriendButton().shouldBe(visible);
    }

    /** CA4.2 – Play with a friend mostra o link da sala, um código QR e o botão Leave room. */
    @Test
    @Story("CA4.2")
    @DisplayName("CA4.2 – Play with a friend mostra o link da sala, o código QR e Leave room")
    void ca4_2_roomShowsLinkQrCodeAndLeaveRoom() {
        RoomPage room = homePage.createRoom(HOST_NICKNAME);

        room.inviteLink().shouldHave(matchText("^https://papergames\\.io/en/r/[^/]+/[^/]+$"));
        room.qrCode().shouldBe(visible);
        room.leaveRoomButton().shouldBe(visible);
    }

    /**
     * CA4.3 – Quem abre o link noutro browser vê "&lt;nickname&gt; wants to play with you!"
     * e o botão Play, com o código secreto já preenchido.
     */
    @Test
    @Story("CA4.3")
    @DisplayName("CA4.3 – Quem abre o link vê '<nickname> wants to play with you!' e o botão Play")
    void ca4_3_friendSeesInvitation() {
        String link = homePage.createRoom(HOST_NICKNAME).inviteLink().shouldBe(visible).getText().trim();

        RoomPage friendRoom = openLinkInFriendBrowser(link);

        friendRoom.invitationMessage().shouldHave(exactText(HOST_NICKNAME + " wants to play with you!"));
        friendRoom.playButton().shouldBe(visible);
        String code = friendRoom.secretCode().getValue();
        assertTrue(link.endsWith("/" + code),
                "O código secreto (" + code + ") deve vir preenchido com o código do link " + link);
    }

    /** CA4.4 – O amigo entra, a partida começa e cada jogador vê o nickname do outro no topo. */
    @Test
    @Story("CA4.4")
    @DisplayName("CA4.4 – A partida começa e cada jogador vê o nickname do outro no topo")
    void ca4_4_gameStartsForBoth() {
        RoomPage hostRoom = homePage.createRoom(HOST_NICKNAME);
        String link = hostRoom.inviteLink().shouldBe(visible).getText().trim();

        RoomPage friendRoom = openLinkInFriendBrowser(link);
        friendRoom.joinRoom(FRIEND_NICKNAME);

        friendRoom.playersBar().shouldHave(text(HOST_NICKNAME), Duration.ofSeconds(30));
        hostRoom.playersBar().shouldHave(text(FRIEND_NICKNAME), Duration.ofSeconds(30));
    }

    /**
     * Abre um segundo browser (o do amigo), aceita os cookies na página do jogo e abre o
     * link de convite.
     *
     * @param link o link de convite da sala
     * @return a página da sala, ligada ao browser do amigo
     */
    @Step("Abrir o link de convite noutro browser (o do amigo)")
    private RoomPage openLinkInFriendBrowser(String link) {
        friend = new SelenideDriver(new SelenideConfig()
                .browser("chrome")
                .browserSize(BROWSER_SIZE)
                .pageLoadStrategy("eager")
                .timeout(15_000));
        friend.open(HomePage.URL, HomePage.class).acceptCookiesIfPresent();
        return friend.open(link, RoomPage.class);
    }
}
