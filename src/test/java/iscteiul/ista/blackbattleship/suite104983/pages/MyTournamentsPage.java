package iscteiul.ista.blackbattleship.suite104983.pages;

import com.codeborne.selenide.SelenideElement;
import org.openqa.selenium.support.FindBy;

/**
 * Página-objeto da página <em>My tournaments</em> ({@code /en/t/my-tournaments}),
 * que reúne os torneios associados ao jogador.
 * <p>
 * Os elementos são declarados com {@link FindBy} e inicializados pela Page Factory do
 * Selenide ({@code Selenide.page(MyTournamentsPage.class)}).
 * </p>
 */
public class MyTournamentsPage {

    @FindBy(css = "app-list-tournaments h1")
    private SelenideElement heading;

    @FindBy(xpath = "//app-list-tournaments//*[contains(text(), \"You don't have any tournaments yet\")]")
    private SelenideElement noTournamentsMessage;

    @FindBy(css = "app-list-tournaments a[href='/en/t/create-tournament']")
    private SelenideElement createTournamentButton;

    /** @return o título (h1) da página */
    public SelenideElement heading() {
        return heading;
    }

    /** @return a mensagem "You don't have any tournaments yet." (só existe quando não há torneios) */
    public SelenideElement noTournamentsMessage() {
        return noTournamentsMessage;
    }

    /** @return o botão "Create tournament" da página */
    public SelenideElement createTournamentButton() {
        return createTournamentButton;
    }
}
