package org.example;

import io.javalin.http.Context;

import java.nio.charset.StandardCharsets;

public class ServerView {
    TemplateRenderer renderer = new TemplateRenderer();
    private void setContentTypeAndSend(Context ctx, String string) {
        ctx.contentType("text/html");
        ctx.result(string.getBytes(StandardCharsets.UTF_8));
    }
    void showApp(Context ctx, UIState state) {
        boolean partial = ctx.header("HX-Request") != null;
        String string = renderer.renderAppToString(state, partial);
        setContentTypeAndSend(ctx, string);
    }
    void showToDo(Context ctx, ToDo todo, Boolean editing) {
        setContentTypeAndSend(ctx, renderer.renderToDoToString(todo, editing));
    }
}
