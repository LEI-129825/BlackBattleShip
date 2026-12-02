package iscteiul.ista.blackbattleship.suite104983.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import iscteiul.ista.blackbattleship.suite104983.pages.MyTournamentsPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;

/**
 * Testes de aceitação da user story US16 – Ver os meus torneios (versão Selenide).
 * Cada teste é um critério de aceitação e começa num browser limpo, ou seja, numa sessão
 * nova, sem torneios. Sem nickname, a página My tournaments só mostra
 * "You are not authenticated", por isso os testes CA16.2 e CA16.3 criam primeiro uma
 * sessão de convidado.
 */
@Epic("BlackBattleship")
@Feature("US16 – Ver os meus torneios")
class UserStory16SelenideTest extends BaseTest {

    /** CA16.1 – O menu lateral tem a opção My tournaments. */
    @Test
    @Story("CA16.1")
    @DisplayName("CA16.1 – O menu lateral tem a opção My tournaments")
    void ca16_1_sideMenuHasMyTournaments() {
        homePage.myTournamentsLink().shouldBe(visible).shouldHave(exactText("My tournaments"));
    }

    /** CA16.2 – Clicar em My tournaments abre a página com o título My tournaments. */
    @Test
    @Story("CA16.2")
    @DisplayName("CA16.2 – Clicar em My tournaments abre a página com o título My tournaments")
    void ca16_2_clickOpensMyTournamentsPage() {
        MyTournamentsPage myTournaments = homePage.createGuestSession(NICKNAME).clickMyTournaments();

        webdriver().shouldHave(urlContaining("/en/t/my-tournaments"));
        myTournaments.heading().shouldHave(exactText("My tournaments"));
    }

    /**
     * CA16.3 – Numa sessão nova, sem torneios, é mostrada a mensagem
     * "You don't have any tournaments yet." e o botão Create tournament.
     */
    @Test
    @Story("CA16.3")
    @DisplayName("CA16.3 – Sessão nova: mensagem 'You don't have any tournaments yet.' e botão Create tournament")
    void ca16_3_newSessionHasNoTournaments() {
        MyTournamentsPage myTournaments = homePage.createGuestSession(NICKNAME).clickMyTournaments();

        myTournaments.noTournamentsMessage().shouldHave(text("You don't have any tournaments yet."));
        myTournaments.createTournamentButton().shouldBe(visible).shouldHave(exactText("Create tournament"));
    }
}
