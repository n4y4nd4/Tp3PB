# Sistema de Gerenciamento de Produtos

Sistema web para cadastro e gerenciamento de produtos, desenvolvido com Java, Javalin e Thymeleaf.

## Requisitos

- Java 21 ou superior
- Maven 3.6 ou superior
- Chrome para execução dos testes Selenium

## Como Executar

1. Compilar e rodar testes:
```bash
mvn clean verify
```

2. Executar apenas a aplicação:
```bash
mvn compile exec:java -Dexec.mainClass="com.example.App"
```

3. Acessar no navegador:
```
http://localhost:7000
```

## Testes Automatizados

O projeto inclui testes unitários e de integração que cobrem:

- Testes unitários do GerenciadorDeProdutos
- Testes de interface web com Selenium
- Testes de robustez (falhas de sistema, timeouts)
- Fuzz testing para entradas maliciosas

Para executar apenas os testes:
```bash
mvn test
```

### Relatório de Cobertura

O relatório de cobertura é gerado automaticamente pelo JaCoCo durante a fase de teste e pode ser encontrado em:
```
target/site/jacoco/index.html
```

## Funcionalidades

- Listagem de produtos
- Cadastro de novo produto
- Edição de produto existente
- Remoção de produto
- Tratamento robusto de erros
- Interface responsiva

## Estrutura do Projeto

```
src/
  main/
    java/com/example/
      App.java                    # Inicialização do servidor
      GerenciadorDeProdutos.java # Lógica de negócio
      Produto.java               # Modelo de dados
      controller/
        ProdutoController.java   # Controlador web
    resources/
      templates/                 # Templates Thymeleaf
      public/                    # Recursos estáticos
  test/
    java/com/example/
      GerenciadorDeProdutosTest.java  # Testes unitários
      selenium/                        # Testes de interface
```

## Características de Robustez

- Tratamento de falhas de rede (simuladas)
- Validação de entradas
- Timeouts configuráveis
- Feedback claro de erros
- Testes de carga com strings longas
- Retry em operações instáveis