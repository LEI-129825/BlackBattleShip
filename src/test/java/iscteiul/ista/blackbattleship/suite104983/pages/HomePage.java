package iscteiul.ista.blackbattleship.suite104983.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.ex.UIAssertionError;
import io.qameta.allure.Step;
import org.openqa.selenium.support.FindBy;

import java.time.Duration;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.executeJavaScript;
import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.page;
import static com.codeborne.selenide.Selenide.sleep;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;

/**
 * Página-objeto da página do jogo de batalha naval (papergames.io).
 * <p>
 * Inclui a janela de consentimento de cookies, a secção <em>RANKA</em>, o menu lateral
 * (secção <em>Games</em> e opção <em>My tournaments</em>), o botão <em>Play with a friend</em>
 * e a janela do nickname (<em>Who are you?</em>).
 * </p>
 * <p>
 * Os elementos são declarados com {@link FindBy} e inicializados pela Page Factory do
 * Selenide ({@code Selenide.open(url, HomePage.class)} ou {@code Selenide.page(HomePage.class)}).
 * Os elementos que o site duplica no DOM (com cópias escondidas) são declarados como
 * {@link ElementsCollection} e usa-se o primeiro visível.
 * </p>
 */
public class HomePage {

    /** Endereço da página do jogo. */
    public static final String URL = "https://papergames.io/en/battleship";

    /** Pequena pausa entre ações, para a execução se parecer com a de uma pessoa. */
    private static final long HUMAN_PAUSE_MS = 700;

    /** XPath da lista do menu lateral cujo título (caption) é "Games". */
    private static final String GAMES_LIST = "//ul[caption[normalize-space()='Games']]";

    @FindBy(css = "button.fc-cta-consent")
    private SelenideElement cookieConsentButton;

    // --- Secção RANKA (US14) ---

    @FindBy(css = "div.area-ranka")
    private SelenideElement rankaSection;

    @FindBy(css = "div.area-ranka > label")
    private SelenideElement rankaTitle;

    @FindBy(css = "div.area-ranka > p")
    private SelenideElement rankaDescription;

    @FindBy(css = "div.area-ranka a[href='/en/blog/ranka']")
    private SelenideElement learnMoreLink;

    @FindBy(css = "div.area-ranka tr.item")
    private ElementsCollection rankingRows;

    // --- Menu lateral (US19 e US16) ---

    @FindBy(xpath = GAMES_LIST + "/caption")
    private SelenideElement gamesCaption;

    @FindBy(xpath = GAMES_LIST + "//li/a")
    private ElementsCollection gameLinks;

    @FindBy(xpath = GAMES_LIST + "//a[@aria-current='page']")
    private SelenideElement highlightedGame;

    @FindBy(xpath = "//button[.//*[name()='svg' and @data-icon='bars']]")
    private ElementsCollection menuButtons;

    @FindBy(css = "a[href='/en/t/my-tournaments']")
    private ElementsCollection myTournamentsLinks;

    // --- Jogar com um amigo e nickname (US4 e US16) ---

    @FindBy(xpath = "//button[contains(normalize-space(.), 'Play with a friend')]")
    private ElementsCollection playWithFriendButtons;

    @FindBy(css = "app-guest-registration-dialog input[type='text']")
    private ElementsCollection nicknameInputs;

    @FindBy(css = "app-guest-registration-dialog button[type='submit']")
    private ElementsCollection continueButtons;

    // ---------------------------------------------------------------------
    // Ações
    // ---------------------------------------------------------------------

    /**
     * Aceita o consentimento de cookies, se a janela aparecer.
     * Se não aparecer em 10 segundos, o método termina sem falhar.
     *
     * @return esta página
     */
    @Step("Aceitar o consentimento de cookies, se aparecer")
    public HomePage acceptCookiesIfPresent() {
        try {
            cookieConsentButton.shouldBe(visible, Duration.ofSeconds(10)).click();
            pause();
        } catch (UIAssertionError e) {
            // A janela de cookies não apareceu; não é preciso fechá-la.
        }
        return this;
    }

    /** Desloca a página até à secção RANKA, como faria uma pessoa a ler a página. */
    @Step("Deslocar a página até à secção RANKA")
    public void scrollToRanka() {
        rankaSection.scrollIntoView("{block: 'center'}");
        pause();
    }

    /** Clica no link "Learn more" da secção RANKA. */
    @Step("Clicar em 'Learn more' na secção RANKA")
    public void clickLearnMore() {
        scrollToRanka();
        learnMoreLink.shouldBe(visible).click();
        pause();
    }

    /**
     * Garante que o menu lateral está à vista. Em janelas estreitas o menu fica fora do
     * ecrã e é preciso carregar no botão ☰ para o abrir.
     *
     * @return esta página
     */
    @Step("Mostrar o menu lateral (abrir com ☰ se estiver escondido)")
    public HomePage openSideMenuIfHidden() {
        gamesCaption.should(com.codeborne.selenide.Condition.exist);
        Boolean inside = executeJavaScript(
                "var r = arguments[0].getBoundingClientRect();"
                        + "return r.width > 0 && r.left >= 0 && r.right <= window.innerWidth;",
                gamesCaption);
        if (!Boolean.TRUE.equals(inside)) {
            firstVisible(menuButtons).click();
            pause();
        }
        return this;
    }

    /**
     * Clica num jogo da secção Games do menu lateral.
     *
     * @param gameName o nome do jogo, tal como aparece no menu (ex.: "Connect 4")
     */
    @Step("Escolher o jogo {gameName} na secção Games")
    public void clickGame(String gameName) {
        openSideMenuIfHidden();
        gameLinks.findBy(exactText(gameName)).shouldBe(visible).click();
        pause();
    }

    /**
     * Clica na opção "My tournaments" do menu lateral.
     *
     * @return a página My tournaments
     */
    @Step("Clicar em 'My tournaments' no menu lateral")
    public MyTournamentsPage clickMyTournaments() {
        firstVisible(myTournamentsLinks).click();
        pause();
        return page(MyTournamentsPage.class);
    }

    /**
     * Clica em "Play with a friend" e espera que a janela do nickname abra.
     * O primeiro clique por vezes perde-se, por isso é repetido (até 3 vezes).
     */
    @Step("Clicar em 'Play with a friend'")
    public void clickPlayWithFriend() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            firstVisible(playWithFriendButtons).click();
            try {
                firstVisible(nicknameInputs).shouldBe(visible, Duration.ofSeconds(6));
                return;
            } catch (UIAssertionError e) {
                // A janela não abriu; tenta outra vez.
            }
        }
    }

    /**
     * Escreve o nickname na janela "Who are you?" e confirma com "Continue".
     *
     * @param nickname o nickname a usar
     */
    @Step("Escolher o nickname {nickname}")
    public void chooseNickname(String nickname) {
        firstVisible(nicknameInputs).setValue(nickname);
        pause();
        firstVisible(continueButtons).click();
        nicknameInputs.filter(visible).shouldHave(size(0), Duration.ofSeconds(8));
    }

    /**
     * Cria uma sala para jogar com um amigo: escolhe "Play with a friend", escreve o nickname
     * e confirma. Espera que o endereço passe a ser o da sala ({@code /en/r/...}).
     *
     * @param nickname o nickname do anfitrião
     * @return a página da sala
     */
    @Step("Criar uma sala para jogar com um amigo, como {nickname}")
    public RoomPage createRoom(String nickname) {
        clickPlayWithFriend();
        chooseNickname(nickname);
        webdriver().shouldHave(urlContaining("/en/r/"), Duration.ofSeconds(15));
        return page(RoomPage.class);
    }

    /**
     * Cria uma sessão de convidado (escolhendo um nickname, o que cria uma sala) e volta
     * à página do jogo. Sem esta sessão, a página My tournaments só mostra
     * "You are not authenticated".
     *
     * @param nickname o nickname a usar
     * @return a página do jogo, já com a sessão de convidado
     */
    @Step("Criar uma sessão de convidado como {nickname}")
    public HomePage createGuestSession(String nickname) {
        createRoom(nickname);
        return open(URL, HomePage.class);
    }

    // ---------------------------------------------------------------------
    // Elementos (as asserções são escritas nos testes, com condições do Selenide)
    // ---------------------------------------------------------------------

    /** @return o cartão da secção RANKA */
    public SelenideElement rankaSection() {
        return rankaSection;
    }

    /** @return o título da secção RANKA */
    public SelenideElement rankaTitle() {
        return rankaTitle;
    }

    /** @return o texto descritivo da secção RANKA */
    public SelenideElement rankaDescription() {
        return rankaDescription;
    }

    /** @return o link "Learn more" da secção RANKA */
    public SelenideElement learnMoreLink() {
        return learnMoreLink;
    }

    /** @return as linhas do ranking RANKA (uma por jogador) */
    public ElementsCollection rankingRows() {
        return rankingRows;
    }

    /** @return o título "Games" do menu lateral */
    public SelenideElement gamesCaption() {
        return gamesCaption;
    }

    /** @return os links dos jogos da secção Games */
    public ElementsCollection gameLinks() {
        return gameLinks;
    }

    /** @return o link destacado (jogo atual) da secção Games */
    public SelenideElement highlightedGame() {
        return highlightedGame;
    }

    /** @return a primeira opção "My tournaments" visível do menu lateral */
    public SelenideElement myTournamentsLink() {
        return firstVisible(myTournamentsLinks);
    }

    /** @return o primeiro botão "Play with a friend" visível */
    public SelenideElement playWithFriendButton() {
        return firstVisible(playWithFriendButtons);
    }

    // ---------------------------------------------------------------------
    // Auxiliares
    // ---------------------------------------------------------------------

    /** Devolve o primeiro elemento visível da coleção (espera até existir um). */
    private static SelenideElement firstVisible(ElementsCollection elements) {
        return elements.filter(visible).first();
    }

    /** Pausa curta entre ações. */
    private static void pause() {
        sleep(HUMAN_PAUSE_MS);
    }
}
