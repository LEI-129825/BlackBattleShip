package iscteiul.ista.blackbattleship.suite104983.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.ex.UIAssertionError;
import io.qameta.allure.Step;
import org.openqa.selenium.support.FindBy;

import java.time.Duration;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.sleep;

/**
 * Página-objeto de uma sala de jogo com um amigo ({@code /en/r/<sala>}).
 * <p>
 * Vista pelo anfitrião, a sala mostra o link de convite, o código QR e o botão
 * <em>Leave room</em>. Vista por quem abre o link de convite, mostra a página de entrada
 * (<em>&lt;nickname&gt; wants to play with you!</em>, o código secreto e o botão
 * <em>Play</em>). Quando a partida começa, o topo mostra os dois jogadores.
 * </p>
 * <p>
 * Esta página não usa métodos estáticos que dependam do browser atual: só usa os seus
 * elementos. Por isso funciona tanto no browser por omissão do Selenide como num segundo
 * browser ({@code SelenideDriver}), aberto com {@code friend.open(link, RoomPage.class)}.
 * </p>
 */
public class RoomPage {

    /** Pequena pausa entre ações, para a execução se parecer com a de uma pessoa. */
    private static final long HUMAN_PAUSE_MS = 700;

    // --- Vista do anfitrião ---

    @FindBy(css = "app-invite-friend app-copy-text span")
    private SelenideElement inviteLink;

    @FindBy(css = "app-invite-friend qrcode canvas")
    private SelenideElement qrCode;

    @FindBy(xpath = "//button[normalize-space(.)='Leave room']")
    private ElementsCollection leaveRoomButtons;

    // --- Vista de quem abre o link de convite ---

    @FindBy(css = "app-join-private-room")
    private ElementsCollection joinRoomPages;

    @FindBy(css = "app-join-private-room h1")
    private SelenideElement invitationMessage;

    @FindBy(css = "app-join-private-room input[name='secretCode']")
    private SelenideElement secretCode;

    @FindBy(xpath = "//app-join-private-room//button[normalize-space(.)='Play']")
    private ElementsCollection playButtons;

    @FindBy(css = "app-guest-registration-dialog input[type='text']")
    private ElementsCollection nicknameInputs;

    @FindBy(css = "app-guest-registration-dialog button[type='submit']")
    private ElementsCollection continueButtons;

    // --- Partida e avisos ---

    @FindBy(css = "app-room-players")
    private ElementsCollection playersBars;

    @FindBy(xpath = "//button[normalize-space(.)='DISAGREE']")
    private ElementsCollection privacyDisagreeButtons;

    // ---------------------------------------------------------------------
    // Ações
    // ---------------------------------------------------------------------

    /** Fecha o aviso "We value your privacy" com DISAGREE, se estiver aberto neste momento. */
    @Step("Fechar o aviso de privacidade (DISAGREE), se aparecer")
    public void dismissPrivacyNoticeIfPresent() {
        ElementsCollection visibleButtons = privacyDisagreeButtons.filter(visible);
        if (!visibleButtons.isEmpty()) {
            visibleButtons.first().click();
            pause();
        }
    }

    /**
     * Entra na sala como convidado: carrega em "Play", escolhe o nickname e, como o site
     * volta a mostrar a página de entrada, carrega em "Play" outra vez.
     *
     * @param nickname o nickname do amigo
     */
    @Step("Entrar na sala como {nickname}")
    public void joinRoom(String nickname) {
        dismissPrivacyNoticeIfPresent();
        playButton().click();
        pause();
        try {
            SelenideElement input = nicknameInputs.filter(visible).first().shouldBe(visible, Duration.ofSeconds(8));
            input.setValue(nickname);
            pause();
            continueButtons.filter(visible).first().click();
            nicknameInputs.filter(visible).shouldHave(size(0), Duration.ofSeconds(8));
        } catch (UIAssertionError e) {
            // Não foi pedido nickname (o browser já tinha sessão).
        }
        for (int attempt = 1; attempt <= 3; attempt++) {
            pause();
            if (joinRoomPages.filter(visible).isEmpty()) {
                return;
            }
            dismissPrivacyNoticeIfPresent();
            playButton().click();
            try {
                joinRoomPages.filter(visible).shouldHave(size(0), Duration.ofSeconds(8));
                return;
            } catch (UIAssertionError e) {
                // Ainda está na página de entrada; tenta outra vez.
            }
        }
    }

    // ---------------------------------------------------------------------
    // Elementos (as asserções são escritas nos testes, com condições do Selenide)
    // ---------------------------------------------------------------------

    /** @return o link de convite da sala (formato https://papergames.io/en/r/&lt;sala&gt;/&lt;código&gt;) */
    public SelenideElement inviteLink() {
        return inviteLink;
    }

    /** @return o código QR da sala */
    public SelenideElement qrCode() {
        return qrCode;
    }

    /** @return o primeiro botão "Leave room" visível */
    public SelenideElement leaveRoomButton() {
        return leaveRoomButtons.filter(visible).first();
    }

    /** @return a mensagem "&lt;nickname&gt; wants to play with you!" */
    public SelenideElement invitationMessage() {
        return invitationMessage;
    }

    /** @return o campo "Secret code" da página de entrada */
    public SelenideElement secretCode() {
        return secretCode;
    }

    /** @return o primeiro botão "Play" visível da página de entrada */
    public SelenideElement playButton() {
        return playButtons.filter(visible).first();
    }

    /** @return a barra do topo do ecrã de jogo, com os jogadores e os relógios */
    public SelenideElement playersBar() {
        return playersBars.filter(visible).first();
    }

    // ---------------------------------------------------------------------
    // Auxiliares
    // ---------------------------------------------------------------------

    /** Pausa curta entre ações. */
    private static void pause() {
        sleep(HUMAN_PAUSE_MS);
    }
}
