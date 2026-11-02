package org.example;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import gg.jte.ContentType;
import gg.jte.TemplateEngine;
import gg.jte.output.StringOutput;
import gg.jte.resolve.DirectoryCodeResolver;
import gg.jte.resolve.ResourceCodeResolver;

public class TemplateRenderer {
    private final TemplateEngine templateEngine;

    public TemplateRenderer() {
        this(Path.of("src", "main", "jte"),
                "production".equalsIgnoreCase(System.getenv("APP_ENV")));
    }

    TemplateRenderer(Path sourceDirectory, boolean isProduction) {
        // A packaged JAR can start from target/ or any directory without APP_ENV.
        boolean useSourceTemplates = !isProduction && Files.isDirectory(sourceDirectory);

        if (!useSourceTemplates) {
            this.templateEngine = TemplateEngine.create(
                new ResourceCodeResolver("jte"),
                ContentType.Html
            );
            System.out.println("[INFO] JTE: Nutze ResourceCodeResolver (Classpath)");
        } else {
            this.templateEngine = TemplateEngine.create(
                new DirectoryCodeResolver(sourceDirectory),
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
        return renderAppToString(state, partial, ClientRepresentation.WEB);
    }
    public String renderToDoToString(ToDo todo, Boolean editing) {
        return renderToDoToString(todo, editing, ClientRepresentation.WEB);
    }
    public String renderAppToString(UIState state, boolean partial, ClientRepresentation representation) {
        String folder = representation.isHyperview() ? "app/" : "web/";
        return renderToString(state, folder + (partial ? "app.jte" : "mainPage.jte"));
    }
    public String renderToDoToString(ToDo todo, boolean editing, ClientRepresentation representation) {
        if (representation == ClientRepresentation.HYPERVIEW) {
            StringOutput result = new StringOutput();
            templateEngine.render("app/detailPage.jte", Map.of("todo", todo, "editing", editing), result);
            return result.toString();
        }
        String folder = representation.isHyperview() ? "app/" : "web/";
        return renderToString(todo, folder + (editing ? "editingForm.jte" : "toDo.jte"));
    }
}
