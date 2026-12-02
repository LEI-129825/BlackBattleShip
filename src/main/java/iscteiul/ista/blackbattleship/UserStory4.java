package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.function.Function;

/**
 * Page Object Class da user story US4 – Jogar com um amigo.
 * <p>
 * Concentra as operações sobre o site (papergames.io) que usam localizadores
 * CSS/XPath e que são necessárias para criar uma sala com <em>Play with a friend</em>,
 * ler o link de convite e, noutro browser, entrar na sala através desse link.
 * Cada jogador (anfitrião e amigo) usa a sua própria instância desta classe, com o
 * seu próprio WebDriver. A classe de teste {@code UserStory4Test} só chama os
 * métodos desta classe e valida os resultados.
 * </p>
 * <p>
 * Observações feitas no site:
 * </p>
 * <ul>
 *   <li>o amigo carrega em <em>Play</em>, escolhe o nickname e tem de carregar em
 *       <em>Play</em> outra vez para entrar na partida;</li>
 *   <li>nas salas pode aparecer um segundo aviso de privacidade (<em>We value your
 *       privacy</em>), que é fechado com <em>DISAGREE</em>;</li>
 *   <li>as páginas das salas carregam anúncios que nunca terminam, por isso o
 *       WebDriver deve usar a estratégia de carregamento {@code EAGER}.</li>
 * </ul>
 */
public class UserStory4 {

    /** Endereço da página do jogo. */
    public static final String URL = "https://papergames.io/en/battleship";

    /** Tempo máximo de espera por um elemento. */
    private static final Duration TIMEOUT = Duration.ofSeconds(20);

    /** Pequena pausa entre ações, para a execução se parecer com a de uma pessoa. */
    private static final long HUMAN_PAUSE_MS = 700;

    // ---------------------------------------------------------------------
    // Localizadores
    // ---------------------------------------------------------------------

    /** Botão "Consent" da janela de consentimento de cookies da página do jogo. */
    private static final By COOKIE_CONSENT_BUTTON = By.cssSelector("button.fc-cta-consent");

    /** Botão "DISAGREE" do aviso "We value your privacy" que aparece nas salas. */
    private static final By PRIVACY_DISAGREE_BUTTON = By.xpath("//button[normalize-space(.)='DISAGREE']");

    /** Botão "Play with a friend" (a página tem cópias escondidas; usa-se a visível). */
    private static final By PLAY_WITH_FRIEND_BUTTON =
            By.xpath("//button[contains(normalize-space(.), 'Play with a friend')]");

    /** Campo de texto "Nickname" da janela "Who are you?". */
    private static final By NICKNAME_INPUT =
            By.cssSelector("app-guest-registration-dialog input[type='text']");

    /** Botão "Continue" da janela do nickname. */
    private static final By CONTINUE_BUTTON =
            By.cssSelector("app-guest-registration-dialog button[type='submit']");

    /** Link de convite da sala (formato https://papergames.io/en/r/&lt;sala&gt;/&lt;código&gt;). */
    private static final By INVITE_LINK = By.cssSelector("app-invite-friend app-copy-text span");

    /** Código QR da sala. */
    private static final By QR_CODE = By.cssSelector("app-invite-friend qrcode canvas");

    /** Botão "Leave room". */
    private static final By LEAVE_ROOM_BUTTON = By.xpath("//button[normalize-space(.)='Leave room']");

    /** Página de entrada na sala, vista por quem abre o link de convite. */
    private static final By JOIN_ROOM_PAGE = By.cssSelector("app-join-private-room");

    /** Mensagem "&lt;nickname&gt; wants to play with you!". */
    private static final By INVITATION_MESSAGE = By.cssSelector("app-join-private-room h1");

    /** Campo "Secret code" da página de entrada na sala. */
    private static final By SECRET_CODE_INPUT =
            By.cssSelector("app-join-private-room input[name='secretCode']");

    /** Botão "Play" da página de entrada na sala. */
    private static final By PLAY_BUTTON = By.xpath("//app-join-private-room//button[normalize-space(.)='Play']");

    /** Barra do topo do ecrã de jogo, com os jogadores e os relógios. */
    private static final By PLAYERS_BAR = By.cssSelector("app-room-players");

    private final WebDriver driver;
    private final WebDriverWait wait;

    /**
     * Cria o Page Object.
     *
     * @param driver o WebDriver já iniciado (de preferência com pageLoadStrategy EAGER)
     */
    public UserStory4(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TIMEOUT);
    }

    // ---------------------------------------------------------------------
    // Ações do anfitrião
    // ---------------------------------------------------------------------

    /** Abre a página do jogo. */
    public void open() {
        driver.get(URL);
    }

    /**
     * Aceita o consentimento de cookies, se a janela aparecer.
     * Se não aparecer dentro do tempo limite, segue em frente sem falhar.
     */
    public void acceptCookiesIfPresent() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.elementToBeClickable(COOKIE_CONSENT_BUTTON))
                    .click();
            pause();
        } catch (TimeoutException e) {
            // A janela de cookies não apareceu; não é necessário fechá-la.
        }
    }

    /** Fecha o aviso "We value your privacy" com DISAGREE, se estiver aberto neste momento. */
    public void dismissPrivacyNoticeIfPresent() {
        for (WebElement button : driver.findElements(PRIVACY_DISAGREE_BUTTON)) {
            try {
                if (button.isDisplayed()) {
                    button.click();
                    pause();
                    return;
                }
            } catch (StaleElementReferenceException | ElementClickInterceptedException e) {
                // O aviso mudou enquanto o fechava; tenta o próximo botão.
            }
        }
    }

    /**
     * Clica em "Play with a friend" e espera que a janela do nickname abra.
     * O primeiro clique por vezes perde-se, por isso é repetido (até 3 vezes).
     */
    public void clickPlayWithFriend() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            clickFirstVisible(PLAY_WITH_FRIEND_BUTTON);
            if (waitUntil(ExpectedConditions.visibilityOfElementLocated(NICKNAME_INPUT), 6)) {
                return;
            }
        }
    }

    /**
     * Escreve o nickname na janela "Who are you?" e confirma com "Continue".
     *
     * @param nickname o nickname a usar
     */
    public void chooseNickname(String nickname) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(NICKNAME_INPUT));
                input.clear();
                input.sendKeys(nickname);
                break;
            } catch (StaleElementReferenceException e) {
                // A janela foi redesenhada enquanto escrevia; escreve outra vez.
            }
        }
        pause();
        clickFirstVisible(CONTINUE_BUTTON);
        waitUntil(ExpectedConditions.invisibilityOfElementLocated(NICKNAME_INPUT), 8);
    }

    /**
     * Cria uma sala para jogar com um amigo: escolhe "Play with a friend", escreve o
     * nickname e confirma. Espera que o endereço passe a ser o da sala (/en/r/...).
     *
     * @param nickname o nickname do anfitrião
     */
    public void createRoom(String nickname) {
        clickPlayWithFriend();
        chooseNickname(nickname);
        waitUntil(ExpectedConditions.urlContains("/en/r/"), TIMEOUT.toSeconds());
    }

    // ---------------------------------------------------------------------
    // Ações do amigo
    // ---------------------------------------------------------------------

    /**
     * Abre o link de convite (no browser do amigo).
     *
     * @param inviteLink o link copiado da sala do anfitrião
     */
    public void openInviteLink(String inviteLink) {
        driver.get(inviteLink);
    }

    /**
     * Entra na sala como convidado: carrega em "Play", escolhe o nickname e, como o
     * site volta a mostrar a página de entrada, carrega em "Play" outra vez.
     *
     * @param nickname o nickname do amigo
     */
    public void joinRoom(String nickname) {
        dismissPrivacyNoticeIfPresent();
        clickFirstVisible(PLAY_BUTTON);
        if (waitUntil(ExpectedConditions.visibilityOfElementLocated(NICKNAME_INPUT), 8)) {
            chooseNickname(nickname);
        }
        for (int attempt = 1; attempt <= 3; attempt++) {
            pause();
            if (driver.findElements(JOIN_ROOM_PAGE).isEmpty()) {
                return;
            }
            dismissPrivacyNoticeIfPresent();
            clickFirstVisible(PLAY_BUTTON);
            if (waitUntil(ExpectedConditions.invisibilityOfElementLocated(JOIN_ROOM_PAGE), 8)) {
                return;
            }
        }
    }

    // ---------------------------------------------------------------------
    // Consultas (usadas nas asserções dos testes)
    // ---------------------------------------------------------------------

    /** @return {@code true} se o botão "Play with a friend" está visível */
    public boolean isPlayWithFriendButtonDisplayed() {
        return waitUntil(d -> d.findElements(PLAY_WITH_FRIEND_BUTTON).stream().anyMatch(WebElement::isDisplayed),
                TIMEOUT.toSeconds());
    }

    /** @return o link de convite mostrado na sala, ou "" se não aparecer */
    public String getInviteLink() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(INVITE_LINK)).getText().trim();
        } catch (TimeoutException e) {
            return "";
        }
    }

    /** @return {@code true} se o código QR da sala está visível */
    public boolean isQrCodeDisplayed() {
        return waitUntil(ExpectedConditions.visibilityOfElementLocated(QR_CODE), TIMEOUT.toSeconds());
    }

    /** @return {@code true} se o botão "Leave room" está visível */
    public boolean isLeaveRoomButtonDisplayed() {
        return waitUntil(d -> d.findElements(LEAVE_ROOM_BUTTON).stream().anyMatch(WebElement::isDisplayed),
                TIMEOUT.toSeconds());
    }

    /** @return o texto da mensagem "&lt;nickname&gt; wants to play with you!", ou "" se não aparecer */
    public String getInvitationMessage() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(INVITATION_MESSAGE)).getText().trim();
        } catch (TimeoutException e) {
            return "";
        }
    }

    /** @return o valor do campo "Secret code" da página de entrada na sala */
    public String getSecretCode() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(SECRET_CODE_INPUT))
                .getDomProperty("value");
    }

    /** @return {@code true} se o botão "Play" da página de entrada está visível */
    public boolean isPlayButtonDisplayed() {
        return waitUntil(d -> d.findElements(PLAY_BUTTON).stream().anyMatch(WebElement::isDisplayed),
                TIMEOUT.toSeconds());
    }

    /**
     * Espera que a partida comece e que o topo do ecrã mostre o nickname indicado.
     *
     * @param nickname o nickname esperado na barra dos jogadores
     * @return {@code true} se o nickname apareceu no topo dentro do tempo limite
     */
    public boolean waitForPlayerInTopBar(String nickname) {
        return waitUntil(d -> {
            dismissPrivacyNoticeIfPresent();
            return d.findElements(PLAYERS_BAR).stream()
                    .anyMatch(bar -> bar.isDisplayed() && bar.getText().contains(nickname));
        }, 30);
    }

    /** @return o endereço atual do browser */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    // ---------------------------------------------------------------------
    // Auxiliares
    // ---------------------------------------------------------------------

    /** Espera por uma condição durante os segundos indicados; devolve {@code false} se não se verificar. */
    private boolean waitUntil(Function<WebDriver, ?> condition, long seconds) {
        try {
            Object result = new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .ignoring(StaleElementReferenceException.class)
                    .until(condition::apply);
            return result != null && !Boolean.FALSE.equals(result);
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Clica no primeiro elemento visível que corresponde ao localizador. Se um anúncio
     * ou outro elemento tapar o clique, repete o clique por JavaScript. Se a página
     * redesenhar o elemento entre a procura e o clique (elemento "stale"), procura-o
     * outra vez e repete (até 3 vezes).
     */
    private void clickFirstVisible(By locator) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            WebElement element = wait.ignoring(StaleElementReferenceException.class)
                    .until(d -> d.findElements(locator).stream()
                            .filter(e -> e.isDisplayed() && e.isEnabled())
                            .findFirst()
                            .orElse(null));
            try {
                try {
                    element.click();
                } catch (ElementClickInterceptedException e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
                }
                pause();
                return;
            } catch (StaleElementReferenceException e) {
                // O elemento foi redesenhado; procura-o outra vez.
            }
        }
    }

    /** Pausa curta entre ações. */
    private void pause() {
        try {
            Thread.sleep(HUMAN_PAUSE_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
