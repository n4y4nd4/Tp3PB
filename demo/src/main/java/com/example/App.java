package com.example;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import com.example.controller.ProdutoController;
import com.example.GerenciadorDeProdutos;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import io.javalin.rendering.template.JavalinThymeleaf;

public class App {
    private static Javalin server;

    public static int startServer(int port) {
        if (server != null) {
            stopServer();
        }

        JavalinThymeleaf.init(getTemplateEngine());
        
        GerenciadorDeProdutos service = GerenciadorDeProdutos.getInstance();
        ProdutoController controller = new ProdutoController(service);

        for (int currentPort = port; currentPort < port + 10; currentPort++) {
            try {
                Javalin newServer = Javalin.create(config -> {
                    config.staticFiles.add("/public", Location.CLASSPATH);
                    config.showJavalinBanner = false;
                });

                configureRoutes(newServer, controller);

                newServer.start(currentPort);
                
                server = newServer;
                System.out.println("Servidor iniciado com sucesso na porta " + currentPort);
                return currentPort;
            } catch (Exception e) {
                System.out.println("Não foi possível iniciar na porta " + currentPort + ", tentando próxima...");
                if (currentPort == port + 9) {
                    throw new RuntimeException("Não foi possível iniciar o servidor em nenhuma porta", e);
                }
            }
        }

        throw new RuntimeException("Não foi possível iniciar o servidor em nenhuma porta");
    }

    private static void configureRoutes(Javalin app, ProdutoController controller) {
        app.get("/", ctx -> ctx.redirect("/produtos"));
        app.get("/produtos", controller::listar);
        app.get("/produtos/novo", controller::exibirFormularioCadastro);
        app.get("/produtos/editar/{id}", controller::exibirFormularioEdicao);
        app.post("/produtos", controller::cadastrar);
        app.post("/produtos/atualizar", controller::atualizar);
        app.post("/produtos/deletar", controller::deletar);
    }

    public static void stopServer() {
        if (server != null) {
            server.stop();
            server = null;
        }
    }

    public static void main(String[] args) {
        startServer(7000);
    }

    private static TemplateEngine getTemplateEngine() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("/templates/"); 
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCharacterEncoding("UTF-8");

        TemplateEngine templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(resolver);

        return templateEngine;
    }
}
