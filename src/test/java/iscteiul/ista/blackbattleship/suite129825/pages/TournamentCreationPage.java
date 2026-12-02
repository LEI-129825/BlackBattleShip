package iscteiul.ista.blackbattleship.suite129825.pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.support.FindBy;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.sleep;

/**
 * Page Object da página <em>Tournament creation</em> (US15), versão Selenide.
 * <p>
 * Tem o campo do nome do torneio, o jogo selecionado, o modo (<em>Leaderboard</em> ou
 * <em>Bracket</em>) e o botão <em>Create and share</em>. Esta classe <strong>não</strong> tem
 * nenhum método que clique em <em>Create and share</em>, porque isso criaria um torneio real em
 * cada execução.
 * </p>
 */
public class TournamentCreationPage {

    /** Pequena pausa entre ações, para a execução se parecer com a de uma pessoa. */
    private static final long HUMAN_PAUSE_MS = 700;

    @FindBy(xpath = "//h1[normalize-space(.)='Tournament creation']")
    private SelenideElement pageTitle;

    @FindBy(id = "tf-name")
    private SelenideElement tournamentNameInput;

    @FindBy(css = "app-choice-group[formcontrolname='type'] label.choice--selected .choice__label")
    private SelenideElement selectedGame;

    @FindBy(css = "app-choice-group[arialabel='Tournament type'] label.choice--selected .choice__label")
    private SelenideElement selectedMode;

    @FindBy(css = "button.tf__cta-btn")
    private SelenideElement createAndShareButton;

    @FindBy(css = ".tf__cta-note")
    private SelenideElement createAndShareNote;

    // ---------------------------------------------------------------------
    // Ações
    // ---------------------------------------------------------------------

    /** Espera que o formulário esteja carregado (campo do nome visível). */
    void waitUntilLoaded() {
        tournamentNameInput.shouldBe(visible);
    }

    /**
     * Escreve o nome do torneio.
     *
     * @param name o nome a escrever
     */
    @Step("Escrever o nome do torneio {name}")
    public void typeTournamentName(String name) {
        tournamentNameInput.setValue(name);
        sleep(HUMAN_PAUSE_MS);
    }

    /**
     * Escolhe um modo de torneio no grupo "Mode".
     *
     * @param mode o nome do modo, tal como aparece na página ("Leaderboard" ou "Bracket")
     */
    @Step("Escolher o modo {mode}")
    public void chooseMode(String mode) {
        modeOption(mode).scrollIntoView("{block: 'center'}").click();
        sleep(HUMAN_PAUSE_MS);
    }

    // ---------------------------------------------------------------------
    // Elementos
    // ---------------------------------------------------------------------

    /** @return o título "Tournament creation" */
    public SelenideElement pageTitle() {
        return pageTitle;
    }

    /** @return o campo "Tournament name" */
    public SelenideElement tournamentNameInput() {
        return tournamentNameInput;
    }

    /** @return o jogo selecionado */
    public SelenideElement selectedGame() {
        return selectedGame;
    }

    /** @return o modo de torneio selecionado */
    public SelenideElement selectedMode() {
        return selectedMode;
    }

    /** @return o botão "Create and share" (nunca é clicado) */
    public SelenideElement createAndShareButton() {
        return createAndShareButton;
    }

    /** @return a indicação por baixo do botão "Create and share" */
    public SelenideElement createAndShareNote() {
        return createAndShareNote;
    }

    /**
     * Devolve o botão de rádio de um modo de torneio. Como depende do texto do modo, não pode
     * ser declarado com {@link FindBy}; é procurado com {@code $x}.
     *
     * @param mode o nome do modo ("Leaderboard" ou "Bracket")
     * @return o rádio desse modo
     */
    public SelenideElement modeRadio(String mode) {
        return modeOption(mode).$("input[type='radio']");
    }

    /** @return a opção (label) de um modo de torneio, pelo texto */
    private static SelenideElement modeOption(String mode) {
        return $x(String.format(
                "//app-choice-group[@arialabel='Tournament type']//label[.//span[normalize-space(.)='%s']]", mode));
    }
}
