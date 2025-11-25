import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class FailCrudUITest {
    private static WebDriver driver;

    @BeforeAll
    static void setupClass() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
    }

    @AfterAll
    static void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }


    @BeforeEach
    void isolateBrowser(TestInfo info) {

        // 1 — limpar alertas presos (os negativos deixam alertas abertos)
        try {
            driver.switchTo().alert().dismiss();
        } catch (Exception ignored) {}

        // 2 — limpar cookies e storage
        try {
            driver.manage().deleteAllCookies();
        } catch (Exception ignored) {}

        // 3 — reiniciar o driver nos testes negativos
        if (info.getTags().contains("negativo")) {
            if (driver != null) driver.quit();

            driver = new ChromeDriver();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        }
    }

    @Test
    @Order(10)
    void testCriarItemNomeVazio() {
        driver.get("http://localhost:7000/create.html");

        WebElement nomeInput = driver.findElement(By.id("nome"));
        nomeInput.sendKeys("");

        driver.findElement(By.tagName("button")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());

        Assertions.assertTrue(alert.getText().toLowerCase().contains("nome"));
        alert.accept();
    }

    @Test
    @Order(11)
    void testCriarJsonInvalido() {
        driver.get("http://localhost:7000/create.html");

        JavascriptExecutor js = (JavascriptExecutor) driver;

        Object status = js.executeAsyncScript(
                "let done = arguments[0];" +
                        "fetch('/items', {" +
                        "method: 'POST'," +
                        "headers: { 'Content-Type': 'application/json'}," +
                        "body: 'INVALID_JSON'" +
                        "}).then(r => done(r.status));"
        );

        int codigo = ((Long) status).intValue();

        Assertions.assertTrue(codigo >= 400,
                "O backend deveria retornar erro (400 ou 500)");
    }

    @Test
    @Order(12)
    void testEditarItemInexistente() {
        driver.get("http://localhost:7000/edit.html?id=9999");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());

        Assertions.assertTrue(
                alert.getText().toLowerCase().contains("erro")
        );

        alert.accept();
    }

    @Test
    @Order(13)
    void testVisualizarItemInexistente() {
        driver.get("http://localhost:7000/view.html?id=9999");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());

        Assertions.assertTrue(alert.getText().contains("Erro"));
        alert.accept();
    }

    @Test
    @Order(14)
    void testExcluirItemInexistente() {
        JavascriptExecutor js = (JavascriptExecutor) driver;

        Object status = js.executeAsyncScript(
                "let done = arguments[0];" +
                        "fetch('/items/99999', { method: 'DELETE' })" +
                        "  .then(r => done(r.status));"
        );

        Assertions.assertNotNull(status);
        Assertions.assertEquals(404, ((Long) status).intValue());
    }

    @Test
    @Order(15)
    void testListarSemItens() {
        driver.get("http://localhost:7000/index.html");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("table")));

        int linhas = driver.findElements(By.cssSelector("table tbody tr")).size();

        Assertions.assertEquals(0, linhas,
                "A tabela deveria estar vazia quando não há itens");
    }
}
