package org.example;

import io.javalin.http.Context;

public class ServerView {
    TemplateRenderer renderer = new TemplateRenderer();
    private void setContentTypeAndSend(Context ctx, String string) {
        ctx.contentType("application/vnd.hyperview+xml");
        ctx.result(string);
    }
    void showApp(Context ctx, UIState state) {
        boolean partial = !"GET".equalsIgnoreCase(ctx.method().name());
        String string = renderer.renderAppToString(state, partial);
        setContentTypeAndSend(ctx, string);
    }
    void showToDo(Context ctx, ToDo todo, Boolean editing) {
        setContentTypeAndSend(ctx, renderer.renderToDoToString(todo, editing));
    }
}
