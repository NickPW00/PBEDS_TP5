import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CrudUITest {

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

    @Test
    @Order(1)
    void testCriarItem() {

        driver.get("http://localhost:7000/create.html");

        WebElement nomeInput = driver.findElement(By.id("nome"));
        String nome = "ItemTest_" + System.currentTimeMillis();
        nomeInput.sendKeys(nome);

        driver.findElement(By.tagName("button")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.urlContains("index.html"));

        Assertions.assertTrue(driver.getCurrentUrl().contains("index.html"),
                "Deveria ter sido redirecionado para index.html");

        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//*[contains(text(), '" + nome + "')]")
        ));

        Assertions.assertNotNull(
                driver.findElement(By.xpath("//*[contains(text(), '" + nome + "')]")),
                "O item deveria aparecer na tabela"
        );
    }

    @Test
    @Order(2)
    void testListarItens() {
        driver.get("http://localhost:7000/index.html");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("table")));

        Assertions.assertTrue(
                driver.findElements(By.cssSelector("table tbody tr")).size() > 0,
                "A lista deveria ter ao menos um item"
        );
    }

    @Test
    @Order(3)
    void testEditarItem() {

        driver.get("http://localhost:7000/index.html");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

        WebElement editarBotao = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.xpath("//a[contains(text(), 'Editar')]"))
        );
        editarBotao.click();

        wait.until(ExpectedConditions.urlContains("edit.html"));

        WebElement input = driver.findElement(By.id("nome"));
        input.clear();
        String novoNome = "ItemEditado_" + System.currentTimeMillis();
        input.sendKeys(novoNome);

        driver.findElement(By.tagName("button")).click();

        wait.until(ExpectedConditions.urlContains("index.html"));

        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//*[contains(text(), '" + novoNome + "')]")
        ));
    }

    @Test
    @Order(4)
    void testVisualizarItem() {

        driver.get("http://localhost:7000/index.html");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

        WebElement verBotao = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.xpath("//a[contains(text(), 'Ver')]"))
        );

        verBotao.click();

        wait.until(ExpectedConditions.urlContains("view.html"));

        WebElement nomeSpan = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.id("nome"))
        );

        Assertions.assertFalse(nomeSpan.getText().isEmpty());
    }

    @Test
    @Order(5)
    void testExcluirItem() {

        driver.get("http://localhost:7000/index.html");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

        WebElement linha = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("table tbody tr"))
        );

        String textoLinha = linha.getText();

        WebElement botaoExcluir = linha.findElement(By.xpath(".//button[contains(., 'Excluir')]"));

        botaoExcluir.click();

        wait.until(ExpectedConditions.stalenessOf(linha));

        boolean linhaAindaExiste = !driver.findElements(
                By.xpath("//table/tbody/tr[normalize-space(.)='" + textoLinha + "']")
        ).isEmpty();

        Assertions.assertFalse(linhaAindaExiste, "A linha deveria ter sido removida: " + textoLinha);
    }

}
