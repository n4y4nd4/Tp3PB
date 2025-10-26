package com.example.selenium;

import java.time.Duration;
import java.util.stream.Stream;

import org.apache.commons.lang3.RandomStringUtils;
import org.junit.jupiter.api.AfterAll;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.example.GerenciadorDeProdutos;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.example.GerenciadorDeProdutos; 

import io.github.bonigarcia.wdm.WebDriverManager; 


public class ProdutoWebTest {

    private static WebDriver driver;
    private GerenciadorDeProdutos service;
    private ListaPage listaPage;
    private CadastroPage cadastroPage;
    private EdicaoPage edicaoPage;

    private static final int PRODUTO_TESTE_ID = 1; 

  private static int serverPort;

  @BeforeAll
    static void setUpAll() {
        try {
            serverPort = com.example.App.startServer(7000);
            System.out.println("Servidor iniciado na porta " + serverPort);
        } catch (Exception e) {
            throw new RuntimeException("Não foi possível iniciar o servidor: " + e.getMessage());
        }
        WebDriverManager.chromedriver().setup(); 
        
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--remote-allow-origins=*");
        
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(10));
        driver.manage().window().maximize();
    }

    @BeforeEach
    void setUp() {
        service = GerenciadorDeProdutos.getInstance();
        GerenciadorDeProdutos.setSimularFalha(false);
        service.resetar();

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(5));
        
        listaPage = new ListaPage(driver, serverPort);
        cadastroPage = new CadastroPage(driver);
        edicaoPage = new EdicaoPage(driver);
        
        driver.get("http://localhost:" + serverPort);
    }
    
    @Test
    void testA_SimulacaoFalhaDeSistema() { 
        GerenciadorDeProdutos.setSimularFalha(true); 
        try {
            listaPage.navegar();
            fail("Deveria ter falhado ao listar produtos com simulação de falha ativa");
        } catch (Exception e) {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(By.id("erro-alerta")),
                ExpectedConditions.presenceOfElementLocated(By.id("mensagemErro"))
            ));
            
            assertTrue(driver.findElement(By.id("erro-alerta")).isDisplayed() || 
                    driver.findElement(By.id("mensagemErro")).isDisplayed(),
                    "A página de erro deveria estar visível");
                    
            GerenciadorDeProdutos.setSimularFalha(false);
        }
    }

    @Test
    void testB_FuzzTestingInputLonga() {
        String stringMaliciosa = RandomStringUtils.random(5000, true, true);
        
        try {
            listaPage.navegar();
            listaPage.clicarNovoProduto();
            cadastroPage.cadastrarProduto(stringMaliciosa, "10.00");
            
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(By.id("erro-alerta")),
                ExpectedConditions.presenceOfElementLocated(By.id("mensagemErro"))
            ));
            
            String mensagemErro = driver.findElement(By.id("mensagemErro")).getText();
            assertTrue(mensagemErro.contains("Erro de Validação") || 
                      mensagemErro.contains("inválido"),
                      "Deveria mostrar erro de validação para entrada muito longa");
        } catch (Exception e) {
            System.out.println("Teste de fuzz capturou exceção: " + e.getMessage());
            throw e;
        }
        
        String mensagem = edicaoPage.getMensagemDeErro();
        assertTrue(mensagem.toLowerCase().contains("falha") && mensagem.toLowerCase().contains("sistema"), 
           "A interface falhou em mostrar a mensagem de erro de sistema esperada. Mensagem atual: " + mensagem);

        GerenciadorDeProdutos.setSimularFalha(false);
    }

    @ParameterizedTest
    @MethodSource("stringLongaMaliciosa") 
    void testB_FuzzTestingInputLonga(String stringMaliciosa) {
        
        listaPage.navegar();
        listaPage.clicarNovoProduto();
        
        cadastroPage.cadastrarProduto(stringMaliciosa, "10.00"); 
        
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(driver -> {
            String url = driver.getCurrentUrl();
            return url.contains("produtos") || edicaoPage.getMensagemDeErro().contains("Erro");
        });
        
        String mensagem = edicaoPage.getMensagemDeErro();
        assertTrue(mensagem.contains("Erro") || driver.getCurrentUrl().contains("produtos"), 
                   "O sistema deve lidar com string longa sem crashar.");
    }
    
    private static Stream<String> stringLongaMaliciosa() {
        return Stream.of(RandomStringUtils.randomAlphanumeric(10000));
    }


    @Test
    void testFluxoCompletoDeCadastro() { 
        listaPage.navegar();
        int produtosIniciais = listaPage.contarProdutosNaTabela();
        
        listaPage.clicarNovoProduto();
        cadastroPage.cadastrarProduto("Teclado Sem Fio (Novo)", "850.50");
        
        try { Thread.sleep(500); } catch (InterruptedException e) {} 
        
        assertEquals(produtosIniciais + 1, listaPage.contarProdutosNaTabela(), "O produto deve ter sido adicionado.");
    }
    
    @ParameterizedTest
    @ValueSource(strings = {"-10.00", "0.00", "-0.01"}) 
    void testC_CadastroComPrecosInvalidosParametrizado(String precoInvalido) { 
        listaPage.navegar();
        listaPage.clicarNovoProduto();
        
        cadastroPage.cadastrarProduto("Produto Param", precoInvalido); 
        
        try { Thread.sleep(500); } catch (InterruptedException e) {} 
        
        String mensagem = edicaoPage.getMensagemDeErro();
        assertTrue(mensagem.contains("Preço não pode ser nulo, negativo ou zero."), 
                   "Falha ao validar preço '" + precoInvalido + "': Não exibiu a mensagem de erro esperada.");
    }
    

    @Test
    void testFluxoCompletoDeEdicao() { 
        service.adicionar("Produto Temp Editavel", new java.math.BigDecimal("100.00")); 
        
        listaPage.navegar(); 
        
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(d -> listaPage.esperarLinhaDoProduto(PRODUTO_TESTE_ID));

        listaPage.clicarBotaoEditar(PRODUTO_TESTE_ID); 
        
        edicaoPage.atualizarProduto("Mouse Sem Fio 2.0 (Editado)", "99.99"); 
        
        wait.until(d -> driver.getCurrentUrl().contains("produtos"));
        
        listaPage.navegar(); 
        String nomeAtualizado = listaPage.getNomeDoProdutoNaLinha(PRODUTO_TESTE_ID);
        String precoAtualizado = listaPage.getPrecoDoProdutoNaLinha(PRODUTO_TESTE_ID);
    
        assertEquals("Mouse Sem Fio 2.0 (Editado)", nomeAtualizado, "O nome deve ser atualizado.");
        assertEquals("99,99", precoAtualizado, "O preço deve ser atualizado e formatado.");
    }
    
    @Test
    void testEdicaoComPrecoInvalido() { 
        
        service.adicionar("Produto Base para Erro", new java.math.BigDecimal("10.00"));
        listaPage.navegar(); 
        
        try { Thread.sleep(2000); } catch (InterruptedException e) {} 
        
        listaPage.clicarBotaoEditar(PRODUTO_TESTE_ID);
        
        edicaoPage.atualizarProduto("Produto Negativo", "-50.00"); 
        
        try { Thread.sleep(500); } catch (InterruptedException e) {}
        
        String mensagem = edicaoPage.getMensagemDeErro();
        assertTrue(mensagem.contains("Preço não pode ser nulo, negativo ou zero."), 
                   "Deve exibir a mensagem de erro de validação.");
    }

    @Test
    void testZ_RemocaoDeProduto() { 
        
        service.adicionar("Produto a Remover", new java.math.BigDecimal("1.00"));
        listaPage.navegar(); 
        
        try { Thread.sleep(2000); } catch (InterruptedException e) {} 
        
        int produtosIniciais = listaPage.contarProdutosNaTabela();
        
        listaPage.removerProduto(PRODUTO_TESTE_ID); 
        
        try { Thread.sleep(500); } catch (InterruptedException e) {}
        
        assertEquals(produtosIniciais - 1, listaPage.contarProdutosNaTabela(), "O produto deve ter sido removido.");
    }
    @AfterAll
    static void tearDownAll() {
        // stop server and quit driver
        try {
            com.example.App.stopServer();
        } catch (Exception e) {}
        if (driver != null) {
            driver.quit(); 
        }
    }
}