package org.example;

import java.nio.file.Path;
import java.util.Map;

import gg.jte.ContentType;
import gg.jte.TemplateEngine;
import gg.jte.output.StringOutput;
import gg.jte.resolve.DirectoryCodeResolver;
import gg.jte.resolve.ResourceCodeResolver;

public class TemplateRenderer {
    private static final String HTML = "text/html";
    private static final String HXML = "application/vnd.hyperview+xml";
    private final TemplateEngine templateEngine;

    public TemplateRenderer() {
        boolean isProduction = "production".equalsIgnoreCase(System.getenv("APP_ENV"));

        if (isProduction) {
            this.templateEngine = TemplateEngine.create(
                new ResourceCodeResolver("jte"),
                ContentType.Html
            );
            System.out.println("[INFO] JTE: Nutze ResourceCodeResolver (Production)");
        } else {
            this.templateEngine = TemplateEngine.create(
                new DirectoryCodeResolver(Path.of("src/main/jte")),
                ContentType.Html
            );
            System.out.println("[INFO] JTE: Nutze DirectoryCodeResolver (Development)");
        }
    }
    private <T>  String renderToString(T content, String template) {
        StringOutput res = new StringOutput();
        templateEngine.render(template, content, res);
        return res.toString();
    }
    public String renderAppToString(UIState state, Boolean partial) {
        return renderAppToString(state, partial, HTML);
    }
    public String renderToDoToString(ToDo todo, Boolean editing) {
        return renderToDoToString(todo, editing, HTML);
    }
    private String renderDetailPageToString(ToDo todo, boolean editing) {
        StringOutput result = new StringOutput();
        templateEngine.render("app/detailPage.jte", Map.of("todo", todo, "editing", editing), result);
        return result.toString();
    }
    public String renderAppToString(UIState state, boolean partial, String responseType) {
        // TODO Aufgabe 4.1: Ordner ("web/" oder "app/") anhand von responseType wählen
        String template = "web/mainPage.jte";
        if (partial) { template = "web/app.jte"; }
        return renderToString(state, template);
    }
    public String renderToDoToString(ToDo todo, boolean editing, String responseType) {
        // TODO Aufgabe 4.2: Ordner anhand von responseType wählen, Detailseite für Hyperview-Dokumente
        String template = "web/toDo.jte";
        if (editing) { template = "web/editingForm.jte"; }
        return renderToString(todo, template);
    }
}
