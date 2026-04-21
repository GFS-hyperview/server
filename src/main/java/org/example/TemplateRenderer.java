package org.example;

import gg.jte.ContentType;
import gg.jte.TemplateEngine;
import gg.jte.output.StringOutput;
import gg.jte.resolve.DirectoryCodeResolver;

import java.nio.file.Path;

public class TemplateRenderer {
    private TemplateEngine htmlTemplateEngine;

    public TemplateRenderer() { this.htmlTemplateEngine = TemplateEngine.create(new DirectoryCodeResolver(Path.of("src/main/jte/web")), ContentType.Html); }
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
