package iscteiul.ista.blackbattleship.suite129825.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.ex.UIAssertionError;
import io.qameta.allure.Step;
import org.openqa.selenium.support.FindBy;

import java.time.Duration;
import java.util.List;

import static com.codeborne.selenide.ClickOptions.usingJavaScript;
import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.exist;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.page;
import static com.codeborne.selenide.Selenide.sleep;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;

/**
 * Page Object da página do jogo de batalha naval (papergames.io), versão Selenide.
 * <p>
 * Junta numa só classe as zonas da página usadas pelas user stories US2, US7, US13 e US15:
 * a janela de cookies, o modo <em>Play vs robot</em>, a janela <em>Who are you?</em> que pede
 * o nickname, o menu lateral, a classificação diária e o botão <em>Create tournament</em>.
 * </p>
 * <p>
 * Os elementos são declarados com {@link FindBy} e inicializados pela Page Factory do Selenide
 * ({@code Selenide.open(url, HomePage.class)} ou {@code Selenide.page(HomePage.class)}). Ao
 * contrário da Page Factory do Selenium, cada {@link SelenideElement} é procurado de novo
 * sempre que é usado e espera automaticamente pelas condições, por isso não são precisos
 * {@code WebDriverWait} nem tratamento de {@code StaleElementReferenceException}.
 * </p>
 * <p>
 * Os métodos de consulta devolvem os elementos e são os testes que fazem as asserções, com as
 * condições do Selenide ({@code shouldBe}, {@code shouldHave}).
 * </p>
 */
public class HomePage {

    /** Endereço da página do jogo. */
    public static final String URL = "https://papergames.io/en/battleship";

    /** Pequena pausa entre ações, para a execução se parecer com a de uma pessoa. */
    private static final long HUMAN_PAUSE_MS = 700;

    // ---------------------------------------------------------------------
    // Cookies e modo de jogo
    // ---------------------------------------------------------------------

    @FindBy(css = "button.fc-cta-consent")
    private SelenideElement cookieConsentButton;

    @FindBy(xpath = "//button[contains(normalize-space(.), 'Play vs robot')]")
    private SelenideElement playVsRobotButton;

    // ---------------------------------------------------------------------
    // Janela "Who are you?" (US2)
    // ---------------------------------------------------------------------

    @FindBy(css = "app-guest-registration-dialog")
    private SelenideElement nicknameDialog;

    @FindBy(css = "app-guest-registration-dialog h2")
    private SelenideElement nicknameDialogTitle;

    @FindBy(css = "app-guest-registration-dialog input[placeholder='Nickname']")
    private SelenideElement nicknameInput;

    @FindBy(xpath = "//app-guest-registration-dialog"
            + "//*[contains(normalize-space(text()), 'Please choose a respectful username')]")
    private SelenideElement respectfulUsernameHint;

    @FindBy(css = "app-guest-registration-dialog button[type='submit']")
    private SelenideElement continueButton;

    // ---------------------------------------------------------------------
    // Menu lateral (US2)
    // ---------------------------------------------------------------------

    @FindBy(css = "app-sidenav")
    private SelenideElement sideMenu;

    @FindBy(xpath = "//app-sidenav//button[normalize-space(.)='Login']")
    private SelenideElement sideMenuLoginButton;

    @FindBy(css = "app-sidenav app-user-menu .name-credit .text-truncate")
    private SelenideElement sideMenuNickname;

    // ---------------------------------------------------------------------
    // Classificação diária (US13)
    // ---------------------------------------------------------------------

    @FindBy(xpath = "//div[contains(@class,'area-buttons')]"
            + "//span[contains(normalize-space(.), 'Daily leaderboard, ends in')]")
    private SelenideElement dailyLeaderboardLabel;

    @FindBy(css = "div.area-buttons countdown.count-down")
    private SelenideElement countdown;

    @FindBy(css = "div.area-buttons app-tournament-leaderboard tr.item")
    private ElementsCollection leaderboardRows;

    @FindBy(css = "div.area-buttons app-tournament-leaderboard tr.item td:first-child")
    private ElementsCollection leaderboardPositions;

    @FindBy(css = "div.area-buttons app-tournament-leaderboard tr.item .player-name")
    private ElementsCollection leaderboardPlayerNames;

    @FindBy(css = "div.area-buttons app-tournament-leaderboard tr.item td.text-end")
    private ElementsCollection leaderboardScores;

    @FindBy(xpath = "//div[contains(@class,'area-buttons')]//a[normalize-space(.)='See all']")
    private SelenideElement seeAllLink;

    // ---------------------------------------------------------------------
    // Torneios (US15)
    // ---------------------------------------------------------------------

    @FindBy(css = "div.area-buttons a[href*='create-tournament']")
    private SelenideElement createTournamentButton;

    // =====================================================================
    // Ações
    // =====================================================================

    /**
     * Aceita o consentimento de cookies, se a janela aparecer.
     * Se não aparecer dentro de 10 segundos, segue em frente sem falhar.
     */
    @Step("Aceitar os cookies, se a janela aparecer")
    public void acceptCookiesIfPresent() {
        try {
            cookieConsentButton.shouldBe(visible, Duration.ofSeconds(10)).click();
            pause();
        } catch (UIAssertionError e) {
            // A janela de cookies não apareceu; não é necessário fechá-la.
        }
    }

    /**
     * Volta a abrir a página do jogo no mesmo browser (mantendo a sessão) e espera
     * que o menu lateral esteja carregado.
     *
     * @return a página do jogo
     */
    @Step("Voltar a abrir a página do jogo")
    public HomePage reopen() {
        HomePage home = Selenide.open(URL, HomePage.class);
        home.sideMenu.should(exist);
        pause();
        return home;
    }

    /**
     * Clica em "Play vs robot" e espera que a janela do nickname abra. Como o primeiro clique
     * por vezes perde-se (a página ainda não está pronta), repete-o até 3 vezes.
     */
    @Step("Clicar em 'Play vs robot'")
    public void clickPlayVsRobot() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            playVsRobotButton.click();
            try {
                nicknameDialog.shouldBe(visible, Duration.ofSeconds(6));
                pause();
                return;
            } catch (UIAssertionError e) {
                // A janela não abriu; tenta outra vez.
            }
        }
    }

    /**
     * Escreve o nickname no campo "Nickname" da janela "Who are you?".
     *
     * @param nickname o nickname a escrever
     */
    @Step("Escrever o nickname {nickname}")
    public void typeNickname(String nickname) {
        nicknameInput.setValue(nickname);
        pause();
    }

    /** Clica em "Continue" na janela do nickname. */
    @Step("Clicar em 'Continue'")
    public void clickContinue() {
        continueButton.click();
        pause();
    }

    /**
     * Escolhe o modo contra o robot, escreve o nickname e confirma (US2).
     *
     * @param nickname o nickname a usar
     * @return o ecrã de jogo
     */
    @Step("Escolher o nickname {nickname} e começar uma partida contra o robot")
    public GamePage chooseNicknameAndStartGame(String nickname) {
        clickPlayVsRobot();
        typeNickname(nickname);
        clickContinue();
        return waitForGameToStart(nickname);
    }

    /**
     * Começa uma partida contra o robot (US7). Se a janela "Who are you?" abrir (primeira partida
     * do browser), escreve o nickname e confirma; nas partidas seguintes a janela já não aparece.
     *
     * @param nickname o nickname a usar, se for pedido
     * @return o ecrã de jogo
     */
    @Step("Começar uma partida contra o robot")
    public GamePage startRobotGame(String nickname) {
        requestRobotGame(nickname);
        return waitForGameToStart(nickname);
    }

    /**
     * Volta à página do jogo e começa outra partida contra o robot (US7).
     *
     * @param nickname o nickname a usar, se for pedido
     * @return o ecrã da nova partida
     */
    @Step("Voltar à página do jogo e começar outra partida contra o robot")
    public GamePage startAnotherRobotGame(String nickname) {
        HomePage home = Selenide.open(URL, HomePage.class);
        home.playVsRobotButton.shouldBe(visible);
        pause();
        return home.startRobotGame(nickname);
    }

    /** Clica no link "See all" da classificação diária e espera pela página do torneio (US13). */
    @Step("Clicar em 'See all' na classificação diária")
    public void clickSeeAll() {
        seeAllLink.scrollIntoView("{block: 'center'}");
        pause();
        seeAllLink.click(usingJavaScript());
        webdriver().shouldHave(urlContaining("/en/t/"));
    }

    /**
     * Clica em "Create tournament" e espera que a página de criação abra (US15).
     *
     * @return a página "Tournament creation"
     */
    @Step("Clicar em 'Create tournament'")
    public TournamentCreationPage clickCreateTournament() {
        createTournamentButton.scrollIntoView("{block: 'center'}").click();
        TournamentCreationPage creation = page(TournamentCreationPage.class);
        creation.waitUntilLoaded();
        pause();
        return creation;
    }

    // =====================================================================
    // Elementos (as asserções são feitas nos testes, com as condições do Selenide)
    // =====================================================================

    /** @return a janela "Who are you?" */
    public SelenideElement nicknameDialog() {
        return nicknameDialog;
    }

    /** @return o título da janela do nickname */
    public SelenideElement nicknameDialogTitle() {
        return nicknameDialogTitle;
    }

    /** @return o campo "Nickname" */
    public SelenideElement nicknameInput() {
        return nicknameInput;
    }

    /** @return o aviso "Please choose a respectful username" */
    public SelenideElement respectfulUsernameHint() {
        return respectfulUsernameHint;
    }

    /** @return o botão "Continue" da janela do nickname */
    public SelenideElement continueButton() {
        return continueButton;
    }

    /** @return o botão "Login" do menu lateral */
    public SelenideElement sideMenuLoginButton() {
        return sideMenuLoginButton;
    }

    /** @return o nickname mostrado no menu lateral */
    public SelenideElement sideMenuNickname() {
        return sideMenuNickname;
    }

    /** @return o texto "Daily leaderboard, ends in" */
    public SelenideElement dailyLeaderboardLabel() {
        return dailyLeaderboardLabel;
    }

    /** @return a contagem decrescente até ao fim do torneio diário */
    public SelenideElement countdown() {
        return countdown;
    }

    /** @return as linhas da classificação diária */
    public ElementsCollection leaderboardRows() {
        return leaderboardRows;
    }

    /** @return o link "See all" */
    public SelenideElement seeAllLink() {
        return seeAllLink;
    }

    /** @return o botão "Create tournament" */
    public SelenideElement createTournamentButton() {
        return createTournamentButton;
    }

    // =====================================================================
    // Leituras de valores (para asserções que comparam números)
    // =====================================================================

    /** @return a contagem decrescente sem espaços (ex.: "18:53:11") */
    public String countdownText() {
        return countdown.shouldBe(visible).getAttribute("textContent").replaceAll("\\s", "");
    }

    /**
     * Lê as linhas da classificação diária. Cada linha é um array com três textos:
     * posição (ex.: "1."), nome do jogador e pontuação. Usa {@code textContent} porque as
     * linhas podem estar fora da zona visível do cartão (que tem scroll).
     *
     * @return as linhas da classificação, pela ordem em que aparecem
     */
    public List<String[]> leaderboardTable() {
        leaderboardRows.shouldHave(sizeGreaterThan(0));
        List<String> positions = leaderboardPositions.attributes("textContent");
        List<String> names = leaderboardPlayerNames.attributes("textContent");
        List<String> scores = leaderboardScores.attributes("textContent");
        return java.util.stream.IntStream.range(0, positions.size())
                .mapToObj(i -> new String[] {positions.get(i).trim(), names.get(i).trim(), scores.get(i).trim()})
                .toList();
    }

    /**
     * Converte uma contagem no formato hh:mm:ss em segundos.
     *
     * @param countdown a contagem, por exemplo "18:53:11"
     * @return o total de segundos
     */
    public static int toSeconds(String countdown) {
        String[] parts = countdown.split(":");
        return Integer.parseInt(parts[0]) * 3600 + Integer.parseInt(parts[1]) * 60 + Integer.parseInt(parts[2]);
    }

    // =====================================================================
    // Auxiliares
    // =====================================================================

    /**
     * Clica em "Play vs robot" e, se a janela "Who are you?" abrir, escreve o nickname e confirma.
     *
     * @param nickname o nickname a usar, se for pedido
     */
    private void requestRobotGame(String nickname) {
        playVsRobotButton.shouldBe(visible).click();
        pause();
        try {
            nicknameInput.shouldBe(visible, Duration.ofSeconds(5)).setValue(nickname);
            pause();
            continueButton.click();
        } catch (UIAssertionError e) {
            // O nickname já foi escolhido antes; a partida começa diretamente.
        }
    }

    /**
     * Espera que a partida contra o robot comece: o endereço passa a {@code /en/r/<código>} e
     * aparecem as grelhas.
     * <p>
     * Por vezes o site aceita o clique mas não chega a abrir a partida (a página fica parada, com
     * os botões dos modos de jogo a carregar), ou abre a sala mas fica preso no ícone de
     * carregamento. Nesses casos volta a abrir a página do jogo e pede outra vez a partida, até
     * 3 tentativas.
     * </p>
     *
     * @param nickname o nickname a usar, se for pedido de novo
     * @return o ecrã de jogo
     */
    private GamePage waitForGameToStart(String nickname) {
        GamePage game = page(GamePage.class);
        for (int attempt = 1; ; attempt++) {
            try {
                game.waitForGameScreen();
                return game;
            } catch (UIAssertionError e) {
                if (attempt == 3) {
                    throw e;
                }
                Selenide.open(URL);
                requestRobotGame(nickname);
            }
        }
    }

    /** Pausa curta entre ações. */
    private static void pause() {
        sleep(HUMAN_PAUSE_MS);
    }
}
