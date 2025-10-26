package com.example.selenium;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait; 

public class ListaPage {
    private final WebDriver driver;
    private final String baseUrl = "/produtos";
    private final int serverPort;

    private final By btnNovoProduto = By.id("btn-novo-produto");
    private final By produtoRowSelector = By.xpath("//tr[contains(@id, 'produto-row-')]");
    
    public ListaPage(WebDriver driver, int serverPort) {
        this.driver = driver;
        this.serverPort = serverPort;
    }

    public void navegar() {
        String url = "http://localhost:" + serverPort + baseUrl;
        driver.get(url);
        
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            wait.until(d -> ((JavascriptExecutor) d).executeScript("return document.readyState").equals("complete"));
        } catch (Exception e) {
        }
        
        try {
            if (driver.findElement(By.id("erro-alerta")).isDisplayed()) {
                driver.findElement(By.linkText("Voltar para a Lista")).click();
            }
        } catch (Exception e) {
        }
        
        try {
            wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(By.id("tabela-produtos")),
                ExpectedConditions.presenceOfElementLocated(By.id("msg-vazio"))
            ));
        } catch (Exception ex) {
            try {
                String currentUrl = driver.getCurrentUrl();
                String page = driver.getPageSource();
                int max = Math.min(2000, page.length());
                System.out.println("[DEBUG] ListaPage.navegar() timed out waiting for tabela-produtos/msg-vazio");
                System.out.println("[DEBUG] currentUrl=" + currentUrl);
                System.out.println("[DEBUG] pageSource(truncated):\n" + page.substring(0, max));
            } catch (Exception ignore) {}
            throw ex; 
        }
        
        wait.until(ExpectedConditions.elementToBeClickable(btnNovoProduto));
    }

    public void clicarNovoProduto() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(btnNovoProduto)).click();
    }

    public int contarProdutosNaTabela() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        
        wait.until(ExpectedConditions.or(
            ExpectedConditions.presenceOfElementLocated(By.id("tabela-produtos")),
            ExpectedConditions.presenceOfElementLocated(By.id("msg-vazio"))
        ));
        
        try {
            if (driver.findElement(By.id("msg-vazio")).isDisplayed()) {
                return 0;
            }
        } catch (Exception e) {
        }
        
        if (!driver.findElements(produtoRowSelector).isEmpty()) {
            return driver.findElements(produtoRowSelector).size();
        }
        
        return 0;
    }

    public WebElement esperarLinhaDoProduto(int id) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        By locator = By.id("produto-row-" + id);
        By tableLocator = By.tagName("table");
        int maxAttempts = 3;
        
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                // First make sure we're on the right page
                if (!driver.getCurrentUrl().contains("/produtos")) {
                    navegar();
                }
                
                // Wait for table and ensure it's loaded
                wait.until(ExpectedConditions.presenceOfElementLocated(tableLocator));
                wait.until(ExpectedConditions.visibilityOfElementLocated(tableLocator));
                
                // Then wait for specific row
                WebElement row = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
                wait.until(ExpectedConditions.visibilityOf(row));
                
                // Additional check to ensure the row is interactive
                wait.until(ExpectedConditions.elementToBeClickable(row));
                
                return row;
            } catch (Exception e) {
                if (attempt == maxAttempts) {
                    throw new RuntimeException("Falha de Sincronização: Produto com id " + id + " não encontrado após " + maxAttempts + " tentativas.");
                }
                // If not found, refresh and try again
                driver.navigate().refresh();
                try { Thread.sleep(1000); } catch (InterruptedException ie) {}
            }
        }
        throw new RuntimeException("Falha de Sincronização: Produto com id " + id + " não encontrado após espera explícita.");
    }

    public void removerProduto(int id) {
        WebElement linha = esperarLinhaDoProduto(id);
        linha.findElement(By.className("btn-remover")).click();
        driver.switchTo().alert().accept();
    }

    public void clicarBotaoEditar(int id) {
        WebElement linha = esperarLinhaDoProduto(id);
        linha.findElement(By.className("btn-editar")).click();
    }

    public String getNomeDoProdutoNaLinha(int id) {
        WebElement linha = esperarLinhaDoProduto(id);
        return linha.findElement(By.className("produto-nome")).getText();
    }

    public String getPrecoDoProdutoNaLinha(int id) {
        WebElement linha = esperarLinhaDoProduto(id);
        return linha.findElement(By.className("produto-preco")).getText();
    }
}