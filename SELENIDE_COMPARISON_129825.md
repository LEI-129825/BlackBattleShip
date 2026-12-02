# Selenium WebDriver vs Selenide – test suite 129825

Comparação entre a versão **Selenium WebDriver** (Parte 1) e a versão **Selenide** (Parte 2) da
test suite de Pedro Coelho (129825), que cobre as user stories **US2, US7, US13 e US15**.

A versão Selenide foi gerada com o auxílio de um LLM (Claude), a partir das Page Object Classes e
Page Test Classes da Parte 1, e depois executada e revista. Os critérios de aceitação, os
localizadores e as asserções são os mesmos nas duas versões, para que a comparação seja só sobre
a ferramenta.

| | Parte 1 – Selenium WebDriver | Parte 2 – Selenide |
|---|---|---|
| Page Objects | `src/main/java/.../UserStory{2,7,13,15}.java` (um por user story) | `src/test/java/.../suite129825/pages/` – `HomePage`, `GamePage`, `TournamentCreationPage` (um por página) |
| Testes | `src/test/java/.../UserStory{2,7,13,15}Test.java` | `src/test/java/.../suite129825/tests/UserStory{2,7,13,15}SelenideTest.java` + `BaseTest` |
| Localização dos elementos | constantes `By` + `driver.findElement` | Page Factory: campos `@FindBy` do tipo `SelenideElement` / `ElementsCollection` |
| Relatório | só Surefire | Allure, com passos (`@Step`) e capturas de ecrã: `reports/suite129825_allure-report_2026-12-01_09-35-04/` |

---

## 1. Resultados da execução

As duas versões foram executadas a 1 de dezembro de 2026, no Chrome, com `mvn test`
(JDK 25, janela de 1552×832).

| User story | Testes | Selenium (Parte 1) | Selenide (Parte 2) |
|---|:-:|:-:|:-:|
| US2 – Escolher um nickname | 4 | ✅ 4/4 · 31,0 s | ✅ 4/4 · 30,9 s |
| US7 – Colocação automática dos navios | 3 | ✅ 3/3 · 39,6 s | ✅ 3/3 · 34,3 s |
| US13 – Consultar a classificação diária | 5 | ✅ 5/5 · 27,5 s | ✅ 5/5 · 24,6 s |
| US15 – Criar um torneio privado | 5 | ✅ 5/5 · 37,7 s | ✅ 5/5 · 26,8 s |
| **Total** | **17** | **✅ 17/17 · 135,9 s** | **✅ 17/17 · 116,6 s** |

A versão Selenide foi cerca de 14 % mais rápida. A diferença vem sobretudo de duas coisas: as
condições do Selenide terminam logo que se verificam (na Parte 1 havia esperas fixas, como o ciclo
que esperava que a animação dos navios parasse) e algumas ações deixaram de ter um `pause()` extra.
Como o site é real e tem publicidade, os tempos variam de execução para execução.

Para correr só esta suite:

```bash
./mvnw test -Dtest='iscteiul.ista.blackbattleship.suite129825.**.*Test'
./mvnw allure:report        # gera target/site/allure-maven-plugin
```

---

## 2. Tamanho do código

Linhas de código contadas sem linhas em branco, comentários, Javadoc, `package` e `import`
(entre parênteses, o total de linhas do ficheiro).

| | Selenium | Selenide | Diferença |
|---|:-:|:-:|:-:|
| Page Objects | 506 (1118) | 278 (683) | **−45 %** |
| Testes (inclui `BaseTest`) | 282 (536) | 257 (533) | −9 % |
| **Total** | **788 (1654)** | **535 (1216)** | **−32 %** |

Por user story, nos testes: US2 59 → 42, US7 83 → 70, US13 78 → 69, US15 62 → 50.

A maior redução está nos Page Objects. Na Parte 1, cada um dos quatro repetia o mesmo código de
apoio: construtor com `WebDriverWait`, `open()`, `acceptCookiesIfPresent()`, `click()` com
alternativa por JavaScript, `isVisible()` e `pause()`. No Selenide, quase tudo isso deixa de ser
preciso. Além disso, como os Page Objects passaram a ser organizados por página e não por user
story, a página do jogo tem uma única classe, `HomePage`, em vez de quatro cópias.

Uso de APIs de baixo nível (ocorrências no código):

| | Selenium | Selenide |
|---|:-:|:-:|
| `WebDriverWait` / `ExpectedConditions` | 18 / 38 | 0 / 0 |
| `catch (TimeoutException …)` | 18 | 0 |
| `StaleElementReferenceException` | 9 | 0 |
| `JavascriptExecutor` | 10 | 0 |
| `Thread.sleep` | 5 | 0 |
| `assert…` do JUnit | 73 | 25 |
| `should…` do Selenide | – | 37 |

---

## 3. Diferenças no código, lado a lado

### 3.1 Ciclo de vida do browser

Na Parte 1, cada classe de teste repetia o `setUp`/`tearDown` e criava o `ChromeDriver` à mão:

```java
// Selenium – repetido em UserStory2Test, 7Test, 13Test e 15Test
@BeforeEach
void setUp() {
    driver = new ChromeDriver();
    page = new UserStory2(driver);
    page.open();                    // setSize(1552x832) + driver.get(URL)
    page.acceptCookiesIfPresent();
}

@AfterEach
void tearDown() {
    if (driver != null) {
        driver.quit();
    }
}
```

No Selenide fica uma vez em `BaseTest`, e o tamanho da janela, o browser e o timeout são
configuração:

```java
// Selenide – BaseTest
Configuration.browser = "chrome";
Configuration.browserSize = "1552x832";
Configuration.timeout = 15_000;

homePage = Selenide.open(HomePage.URL, HomePage.class);   // abre e aplica a Page Factory
homePage.acceptCookiesIfPresent();
...
Selenide.closeWebDriver();
```

### 3.2 Localizar elementos: `By` vs Page Factory

```java
// Selenium
private static final By NICKNAME_INPUT =
        By.cssSelector("app-guest-registration-dialog input[placeholder='Nickname']");
...
WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(NICKNAME_INPUT));
```

```java
// Selenide (Page Factory)
@FindBy(css = "app-guest-registration-dialog input[placeholder='Nickname']")
private SelenideElement nicknameInput;
...
nicknameInput.setValue(nickname);   // espera que esteja visível, limpa e escreve
```

Na Page Factory do Selenium, um `WebElement` fica guardado e pode dar
`StaleElementReferenceException` quando o Angular redesenha a página. O `SelenideElement` é um
proxy que volta a procurar o elemento sempre que é usado, por isso os ciclos de três tentativas
que a Parte 1 tinha para a grelha e para a classificação deixaram de ser precisos.

### 3.3 Esperas e asserções

Na Parte 1, o Page Object devolvia `boolean`/`String` e o teste fazia a asserção com o JUnit. Cada
consulta precisava de uma espera explícita e de um `try/catch`:

```java
// Selenium – Page Object
public boolean isSeeAllLinkDisplayed() {
    try {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(SEE_ALL_LINK)).isDisplayed();
    } catch (TimeoutException e) {
        return false;
    }
}
// Selenium – teste
assertTrue(page.isSeeAllLinkDisplayed(), "O link See all deve estar visível");
```

No Selenide, o Page Object devolve o elemento e o teste usa uma condição que espera e, se
falhar, já explica porquê (elemento, condição, valor encontrado e captura de ecrã):

```java
// Selenide – teste
homePage.seeAllLink().shouldBe(visible);
```

Exemplos do mesmo critério nas duas versões:

| Critério | Selenium | Selenide |
|---|---|---|
| CA2.2 – Continue inativo | `assertFalse(page.isContinueEnabled(), "...")` | `continueButton().shouldBe(disabled)` |
| CA2.4 – sem botão Login | `assertFalse(page.isSideMenuLoginButtonDisplayed(), "...")` | `sideMenuLoginButton().shouldBe(hidden)` |
| CA7.1 – 17 casas com navio | `assertEquals(17, page.countMyShipCells(), "...")` | `myShipCells().shouldHave(size(17))` |
| CA15.4 – nome escrito | `assertEquals(NAME, page.getTournamentName(), "...")` | `tournamentNameInput().shouldHave(exactValue(NAME))` |
| CA15.5 – rádio marcado | `assertTrue(page.isModeChecked("Bracket"), "...")` | `modeRadio("Bracket").shouldBe(checked)` |

### 3.4 Esperar que a animação dos navios termine (US7)

```java
// Selenium – ciclo manual até o número de casas deixar de mudar
wait.until(ExpectedConditions.urlContains("/en/r/"));
wait.until(ExpectedConditions.presenceOfElementLocated(MY_SHIP_CELLS));
int previous = -1;
int current = countMyShipCells();
while (current != previous) {
    pause();
    previous = current;
    current = countMyShipCells();
}
```

```java
// Selenide – a condição repete a contagem até ser 17 (ou até ao timeout)
game.myShipCells().shouldHave(size(17));
```

### 3.5 Ler muitos elementos (US7 e US13)

```java
// Selenium – ciclo, findElements por linha e tratamento de stale
for (int attempt = 1; attempt <= 3; attempt++) {
    try {
        for (WebElement row : driver.findElements(LEADERBOARD_ROWS)) {
            rows.add(new String[] {
                    text(row.findElement(ROW_POSITION)),
                    text(row.findElement(ROW_PLAYER_NAME)),
                    text(row.findElement(ROW_SCORE)) });
        }
        return rows;
    } catch (StaleElementReferenceException e) { pause(); }
}
```

```java
// Selenide – uma coleção por coluna e attributes() lê todos os valores de uma vez
List<String> positions = leaderboardPositions.attributes("textContent");
List<String> names     = leaderboardPlayerNames.attributes("textContent");
List<String> scores    = leaderboardScores.attributes("textContent");
```

Na US7, o seletor CSS `td:has(.ship-cell)` com `attributes("class")` substituiu o ciclo que
percorria as 100 casas e fazia um `findElements` dentro de cada uma.

### 3.6 Condições próprias (nickname no topo do ecrã, US2)

```java
// Selenium – espera com lambda e tratamento de stale
return wait.until(d -> {
    List<WebElement> labels = d.findElements(nicknameLabel);
    int topLimit = d.manage().window().getSize().getHeight() / 2;
    return labels.stream().anyMatch(e -> {
        try { return e.isDisplayed() && e.getRect().getY() < topLimit; }
        catch (StaleElementReferenceException ex) { return false; }
    });
});
```

```java
// Selenide – Condition.match com um nome, que aparece na mensagem de erro e no Allure
return $$x(xpath).findBy(match("visível na metade de cima do ecrã",
        e -> e.isDisplayed() && e.getRect().getY() < topLimit));
```

### 3.7 Cliques e JavaScript

Na Parte 1, o `click()` de apoio fazia `scrollIntoView` e `executeScript("arguments[0].click()")`
com `JavascriptExecutor` sempre que um anúncio intercetava o clique. No Selenide:

```java
seeAllLink.scrollIntoView("{block: 'center'}");
seeAllLink.click(usingJavaScript());
```

Os cliques normais (`element.click()`) voltam a tentar automaticamente enquanto o elemento não
estiver clicável, por isso a maior parte dos casos dispensou a alternativa por JavaScript.

### 3.8 Endereço da página

```java
// Selenium
wait.until(ExpectedConditions.urlContains("/en/r/"));
// Selenide
webdriver().shouldHave(urlContaining("/en/r/"));
```

---

## 4. Conclusões

**Vantagens do Selenide observadas nesta suite**

- **Menos código e menos repetição:** −32 % de linhas de código no total e −45 % nos Page
  Objects. O código que gere o driver, as esperas e as exceções desaparece.
- **Esperas implícitas em todas as ações e asserções:** acabaram os `WebDriverWait`, os
  `catch (TimeoutException)` e o ciclo manual da animação dos navios. O teste fica mais estável e,
  nesta execução, cerca de 14 % mais rápido.
- **Sem `StaleElementReferenceException`:** os elementos são procurados de novo sempre que são
  usados, o que se nota num site Angular que redesenha a grelha e a classificação.
- **Asserções mais legíveis:** `shouldBe(disabled)` diz o mesmo que
  `assertFalse(page.isContinueEnabled(), "Continue não deve estar ativo…")`, sem ser preciso
  escrever a mensagem de erro.
- **Relatórios melhores:** com o `AllureSelenide`, cada ação e cada condição aparece como passo
  no relatório, com captura de ecrã quando falha.

**Limitações e cuidados**

- **Menos controlo explícito:** como as esperas estão escondidas, é preciso perceber o que cada
  condição espera. Por exemplo, `getAttribute()` e `attributes()` **não** esperam; por isso, na
  US7 o teste faz primeiro `shouldHave(size(17))` e só depois lê a disposição dos navios.
- **Os cálculos continuam no JUnit:** verificações com lógica (navios em linha reta, pontuações
  por ordem decrescente, contagem a diminuir) não têm uma condição pronta e continuam a usar
  `assertTrue`/`assertEquals` sobre valores lidos da página.
- **Estado global:** o Selenide guarda o driver numa variável por thread (`Configuration`,
  `WebDriverRunner`). É mais simples para uma suite como esta, mas menos explícito do que passar
  o `WebDriver` ao construtor do Page Object, como na Parte 1.
- **O Selenide não resolve a instabilidade do próprio site:** às vezes o papergames.io aceita
  o clique em *Play vs robot* mas não abre a partida, ou abre a sala e fica preso a carregar. As
  esperas automáticas não chegam para isso, por isso o `HomePage` volta a pedir a partida (até 3
  tentativas) quando o ecrã de jogo não aparece. Na Parte 1 o problema é o mesmo.
- **A Page Factory não aceita localizadores com parâmetros:** a opção de um modo de torneio
  (`modeRadio("Bracket")`) depende de texto e continua a ser procurada com `$x(...)`.

No geral, para testes de aceitação de caixa-preta num site dinâmico como o papergames.io, o Selenide
deu código mais curto, mais estável e mais fácil de ler, mantendo a mesma cobertura dos critérios de
aceitação (17 testes, todos a passar nas duas versões).
