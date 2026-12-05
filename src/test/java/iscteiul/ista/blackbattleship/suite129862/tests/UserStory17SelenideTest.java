package iscteiul.ista.blackbattleship.suite129862.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import iscteiul.ista.blackbattleship.suite129862.pages.RulesAndFaqPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("BlackBattleShip")
@Feature("US17 - Ler as regras do jogo")
public class UserStory17SelenideTest extends BaseTest {

    @Test
    @Story("US17 - Visibilidade da secção de regras")
    @DisplayName("Validar que a secção 'Rules of Battleship game online' está visível")
    public void testRulesSectionIsDisplayed() {
        RulesAndFaqPage rulesPage = homePage.getRulesAndFaqPage();
        assertTrue(rulesPage.isRulesSectionDisplayed(),
                "A secção de regras do Battleship deve estar visível na página.");
    }

    @Test
    @Story("US17 - Regras da grelha, frota, turnos e vitória")
    @DisplayName("Validar que as regras explicam a grelha 10x10, frota, turno extra e vitória")
    public void testGridFleetTurnAndVictoryRulesAreExplained() {
        RulesAndFaqPage rulesPage = homePage.getRulesAndFaqPage();
        assertTrue(rulesPage.isRulesSectionDisplayed());

        assertTrue(rulesPage.hasGridAndFleetRules(),
                "As regras devem mencionar a grelha 10x10 e os tamanhos dos navios (5, 4, 3, 2).");
        assertTrue(rulesPage.hasTurnAndVictoryRules(),
                "As regras devem explicar o disparo extra após acerto e a condição de vitória.");
    }

    @Test
    @Story("US17 - Subsecções Gifts e Weapons")
    @DisplayName("Validar que as subsecções Gifts e Weapons descrevem as 4 armas do jogo")
    public void testGiftsWeaponsSubsectionsAndFourWeaponsAreDescribed() {
        RulesAndFaqPage rulesPage = homePage.getRulesAndFaqPage();
        assertTrue(rulesPage.isRulesSectionDisplayed());

        assertTrue(rulesPage.areGiftsAndWeaponsSubsectionsDisplayed(),
                "As subsecções 'Gifts' e 'Weapons' devem estar visíveis.");
        assertTrue(rulesPage.areAllFourWeaponsDescribed(),
                "As 4 armas (Simple, Big, Missile rain e Nuclear missile) devem estar descritas.");
    }
}