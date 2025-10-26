package com.example;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class GerenciadorDeProdutos {

    private static boolean simularFalha = false; 

    private static final GerenciadorDeProdutos INSTANCE = new GerenciadorDeProdutos();

    private final List<Produto> produtos;
    private int proximoId;

    public GerenciadorDeProdutos() {
        this.produtos = new ArrayList<>();
        this.proximoId = 1;
    }

  
    public static GerenciadorDeProdutos getInstance() {
        return INSTANCE;
    }

    public static void setSimularFalha(boolean estado) {
        simularFalha = estado;
    }

    private void checarFalha() throws IOException {
        if (simularFalha) {
            throw new IOException("Simulação de Falha de Rede/Sistema Ativa."); 
        }
    }
    
    public void resetar() {
        this.produtos.clear();
        this.proximoId = 1;
    }

    public Produto adicionar(String nome, BigDecimal preco) {
        try {
            checarFalha();
        } catch (IOException e) {
            throw new RuntimeException("Falha no sistema durante a adição: " + e.getMessage());
        }
        
        Produto novoProduto = new Produto(proximoId++, nome, preco);
        produtos.add(novoProduto);
        return novoProduto;
    }

    public List<Produto> listarTodos() {
        if (simularFalha) {
            try {
                checarFalha();
            } catch (IOException e) {
                throw new RuntimeException("Falha no sistema durante a listagem: " + e.getMessage());
            }
        }
        return new ArrayList<>(produtos); 
    }

    public Produto buscarPorId(int id) {
        return produtos.stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public Produto atualizar(int id, String novoNome, BigDecimal novoPreco) {
        try {
            checarFalha();
        } catch (IOException e) {
            throw new RuntimeException("Falha no sistema durante a atualização: " + e.getMessage());
        }
        
        Produto produtoExistente = buscarPorId(id);
        if (produtoExistente == null) {
            throw new IllegalArgumentException("Erro: Produto com ID " + id + " não encontrado.");
        }

        remover(id);
        
        Produto produtoAtualizado = new Produto(id, novoNome, novoPreco);
        produtos.add(produtoAtualizado);
        
        return produtoAtualizado;
    }
    
    public boolean remover(int id) {
        try {
            checarFalha();
        } catch (IOException e) {
            throw new RuntimeException("Falha no sistema durante a remoção: " + e.getMessage());
        }

        Produto produtoParaRemover = buscarPorId(id);
        if (produtoParaRemover != null) {
            return produtos.remove(produtoParaRemover);
        }
        return false;
    }
}