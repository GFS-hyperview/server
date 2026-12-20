package org.example;

import io.javalin.http.Context;

public class ServerView {
    // TODO Aufgabe 2.1: Konstanten HTML, HXML und HXML_FRAGMENT
    TemplateRenderer renderer = new TemplateRenderer();

    // TODO Aufgabe 2.2 bis 2.5: Methode responseType

    private void setContentTypeAndSend(Context ctx, String string) {
        ctx.contentType("text/html");
        ctx.result(string);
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
