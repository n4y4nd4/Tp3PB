package com.example;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GerenciadorDeProdutosTest {

    private GerenciadorDeProdutos gerenciador;
    
    @BeforeEach
    void setUp() {
        gerenciador = new GerenciadorDeProdutos(); 
        GerenciadorDeProdutos.setSimularFalha(false); 
    }

    @Test
    void testAdicionarProduto() {
        int tamanhoInicial = gerenciador.listarTodos().size(); 
        
        gerenciador.adicionar("Mousepad", new BigDecimal("50.00"));
        
        assertEquals(tamanhoInicial + 1, gerenciador.listarTodos().size(), 
                     "O produto deve ter sido adicionado e o tamanho da lista deve ser 1.");
    }
    
    @Test
    void testAdicionarProdutoComValoresInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> 
            gerenciador.adicionar("", new BigDecimal("10.00")),
            "Deve lançar exceção para nome vazio."
        );
        
        assertThrows(IllegalArgumentException.class, () -> 
            gerenciador.adicionar("Cabo USB", new BigDecimal("-1.00")),
            "Deve lançar exceção para preço negativo."
        );
        
        assertThrows(IllegalArgumentException.class, () -> 
            gerenciador.adicionar("Cabo USB", new BigDecimal("0.00")),
            "Deve lançar exceção para preço zero."
        );
    }
    
    @Test
    void testFalhaDeSistemaSimulada() {
        GerenciadorDeProdutos.setSimularFalha(true); 

        RuntimeException addException = assertThrows(RuntimeException.class, () -> 
            gerenciador.adicionar("HD Externo", new BigDecimal("300.00")),
            "Adicionar deve lançar RuntimeException quando a falha está ativa."
        );
        assertTrue(addException.getMessage().contains("Falha no sistema durante a adição"), 
                   "A mensagem de erro deve indicar falha de sistema.");
        
        GerenciadorDeProdutos.setSimularFalha(false); 
        gerenciador.adicionar("Produto Normal", new BigDecimal("10.00")); 
        GerenciadorDeProdutos.setSimularFalha(true); 
        
        RuntimeException removeException = assertThrows(RuntimeException.class, () -> 
            gerenciador.remover(1), 
            "Remover deve lançar RuntimeException quando a falha está ativa."
        );
        assertTrue(removeException.getMessage().contains("Falha no sistema durante a remoção"),
                   "A mensagem de erro deve indicar falha de sistema.");

        RuntimeException listException = assertThrows(RuntimeException.class, () -> 
            gerenciador.listarTodos(),
            "Listar deve lançar RuntimeException quando a falha está ativa."
        );
        assertTrue(listException.getMessage().contains("Falha no sistema durante a listagem"),
                   "A mensagem de erro deve indicar falha de sistema.");

        GerenciadorDeProdutos.setSimularFalha(false); 
    }

    @Test
    void testBuscarProdutoInexistente() {
        assertNull(gerenciador.buscarPorId(999), "Buscar por ID inexistente deve retornar null.");
    }

    @Test
    void testAtualizarProdutoExistente() {
        gerenciador.adicionar("Fone de Ouvido", new BigDecimal("150.00")); 
        final int ID_DO_TESTE = 1;

        gerenciador.atualizar(ID_DO_TESTE, "Fone Atualizado", new BigDecimal("199.90"));
        Produto buscado = gerenciador.buscarPorId(ID_DO_TESTE);

        assertNotNull(buscado, "O produto atualizado deve ser encontrado.");
        assertEquals("Fone Atualizado", buscado.getNome(), "O nome deve ser atualizado.");
    }

    @Test
    void testAtualizarProdutoInexistente() {
        assertThrows(IllegalArgumentException.class, () -> 
            gerenciador.atualizar(999, "Inexistente", new BigDecimal("10.00")),
            "Atualizar produto inexistente deve lançar exceção."
        );
    }

    @Test
    void testRemoverProdutoExistente() {
        gerenciador.adicionar("Teclado", new BigDecimal("300.00")); 
        final int ID_DO_TESTE = 1;

        assertTrue(gerenciador.remover(ID_DO_TESTE), "Remover produto existente deve retornar true.");
        assertNull(gerenciador.buscarPorId(ID_DO_TESTE), "O produto não deve mais ser encontrado após a remoção.");
    }

    @Test
    void testRemoverProdutoInexistente() {
        assertFalse(gerenciador.remover(999), "Remover produto inexistente deve retornar false.");
    }
    
    @Test
    void testIntegridadeDaLista() {
        gerenciador.adicionar("Monitor", new BigDecimal("1200.00")); 
        final int ID_DO_TESTE = 1;

        List<Produto> listaExterna = gerenciador.listarTodos();
        listaExterna.removeIf(p -> p.getId() == ID_DO_TESTE);

        assertEquals(1, gerenciador.listarTodos().size(), 
                     "A lista interna do Gerenciador não deve ser alterada (o produto deve permanecer).");
    }
}