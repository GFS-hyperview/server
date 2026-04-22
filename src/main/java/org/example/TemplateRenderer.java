package org.example;

import java.nio.file.Path;

import gg.jte.ContentType;
import gg.jte.TemplateEngine;
import gg.jte.output.StringOutput;
import gg.jte.resolve.DirectoryCodeResolver;
import gg.jte.resolve.ResourceCodeResolver;

public class TemplateRenderer {
    private TemplateEngine htmlTemplateEngine;

    public TemplateRenderer() {
        boolean isProduction = "production".equalsIgnoreCase(System.getenv("APP_ENV"));

        if (isProduction) {
            this.htmlTemplateEngine = TemplateEngine.create(
                new ResourceCodeResolver("jte/web"), 
                ContentType.Html
            );
            System.out.println("[INFO] JTE: Nutze ResourceCodeResolver (Production)");
        } else {
            this.htmlTemplateEngine = TemplateEngine.create(
                new DirectoryCodeResolver(Path.of("src/main/resources/jte/web")), 
                ContentType.Html
            );
            System.out.println("[INFO] JTE: Nutze DirectoryCodeResolver (Development)");
        }
    }
    private <T>  String renderToString(T content, String template) {
        StringOutput res = new StringOutput();
        htmlTemplateEngine.render(template, content, res);
        return res.toString();
    }
    public String renderAppToString(UIState state, Boolean partial) {
        if (partial) { return renderToString(state, "app.jte"); }
        return renderToString(state, "mainPage.jte");
    }
    public String renderToDoToString(ToDo todo, Boolean editing) {
        if (editing) { return renderToString(todo, "editingForm.jte"); }
        return renderToString(todo, "toDo.jte");
    }
}
