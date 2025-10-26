package com.example.selenium;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class EdicaoPage {
    private final WebDriver driver;
    
    private final By inputNome = By.id("nome");
    private final By inputPreco = By.id("preco");
    private final By btnAtualizar = By.id("btn-atualizar"); 

    public EdicaoPage(WebDriver driver) {
        this.driver = driver;
    }
    
    public void atualizarProduto(String nome, String preco) {
        driver.findElement(inputNome).clear(); 
        driver.findElement(inputPreco).clear(); 
        
        driver.findElement(inputNome).sendKeys(nome);
        driver.findElement(inputPreco).sendKeys(preco);
        
        driver.findElement(btnAtualizar).click();
    }
    
    public String getMensagemDeErro() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        
        try {
            wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(By.id("erro-alerta")),
                ExpectedConditions.presenceOfElementLocated(By.id("mensagemErro"))
            ));
            
            if (driver.findElements(By.id("mensagemErro")).size() > 0) {
                return driver.findElement(By.id("mensagemErro")).getText();
            }
            return driver.findElement(By.id("erro-alerta")).getText();
        } catch (Exception e) {
            return "";
        }
    }
}