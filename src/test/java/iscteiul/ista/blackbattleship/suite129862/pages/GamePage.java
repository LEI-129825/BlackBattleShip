package iscteiul.ista.blackbattleship.suite129862.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import org.openqa.selenium.support.FindBy;

import static com.codeborne.selenide.Condition.visible;

public class GamePage {

    // Mapeamento dos elementos da interface com @FindBy (Page Factory)
    @FindBy(css = "SELETOR_ELEMENTO")
    private SelenideElement elementoPrincipal;

    @FindBy(css = "SELETOR_LISTA")
    private ElementsCollection listaElementos;

    // Métodos de interação encapsulados no Page Object
    public void clicarElementoPrincipal() {
        elementoPrincipal.shouldBe(visible).click();
    }

    public SelenideElement getElementoPrincipal() {
        return elementoPrincipal;
    }

    public ElementsCollection getListaElementos() {
        return listaElementos;
    }
}