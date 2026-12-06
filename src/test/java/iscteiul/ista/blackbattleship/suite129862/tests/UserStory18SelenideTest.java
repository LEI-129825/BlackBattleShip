package iscteiul.ista.blackbattleship.suite129862.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import iscteiul.ista.blackbattleship.suite129862.pages.RulesAndFaqPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("BlackBattleShip")
@Feature("US18 - Consultar as perguntas frequentes")
public class UserStory18SelenideTest extends BaseTest {

    @Test
    @Story("US18 - Secção FAQ e contagem de perguntas")
    @DisplayName("Validar que a secção FAQ está visível e apresenta 7 perguntas")
    public void testFaqSectionIsDisplayedWithSevenQuestions() {
        RulesAndFaqPage faqPage = homePage.getRulesAndFaqPage();

        assertTrue(faqPage.isFaqSectionDisplayed(),
                "A secção 'Frequently asked questions' deve estar visível na página.");
        assertEquals(7, faqPage.getFaqQuestionCount(),
                "A secção FAQ deve conter exatamente 7 perguntas.");
    }

    @Test
    @Story("US18 - Visibilidade das respostas na FAQ")
    @DisplayName("Validar que todas as perguntas da FAQ têm resposta visível logo abaixo")
    public void testAllFaqAnswersAreVisibleBelowQuestions() {
        RulesAndFaqPage faqPage = homePage.getRulesAndFaqPage();
        assertTrue(faqPage.isFaqSectionDisplayed());

        assertTrue(faqPage.areAllAnswersVisibleBelowQuestions(),
                "Todas as perguntas da FAQ devem apresentar a respetiva resposta visível logo abaixo.");
    }

    @Test
    @Story("US18 - Pergunta sobre gratuitidade do jogo")
    @DisplayName("Validar que a FAQ confirma que o Battleship é gratuito no papergames.io")
    public void testFreeToPlayQuestionExplainsGameIsFree() {
        RulesAndFaqPage faqPage = homePage.getRulesAndFaqPage();
        assertTrue(faqPage.isFaqSectionDisplayed());

        String answer = faqPage.getFreeToPlayAnswerLowerCase();
        assertFalse(answer.isEmpty(),
                "A resposta à pergunta 'Is Battleship free on papergames.io?' não deve estar vazia.");
        assertTrue(answer.contains("free"),
                "A resposta deve indicar que o jogo é gratuito ('free').");
    }
}