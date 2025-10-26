package com.example.selenium;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CadastroPage {
    private final WebDriver driver;

    private final By inputNome = By.id("nome");
    private final By inputPreco = By.id("preco");
    private final By btnSalvar = By.id("btn-salvar");

    public CadastroPage(WebDriver driver) {
        this.driver = driver;
    }
    
    public void cadastrarProduto(String nome, String preco) {
        driver.findElement(inputNome).clear(); 
        driver.findElement(inputPreco).clear();
        
        driver.findElement(inputNome).sendKeys(nome);
        driver.findElement(inputPreco).sendKeys(preco);
        
        driver.findElement(btnSalvar).click();
    }
    
    public String getMensagemDeErro() {
        return driver.findElement(By.tagName("body")).getText();
    }
}