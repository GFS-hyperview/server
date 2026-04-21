package org.example;

import io.javalin.http.Context;

public class ServerView {
    TemplateRenderer renderer = new TemplateRenderer();
    private void setContentTypeAndSend(Context ctx, String string) {
        ctx.contentType("text/html");
        ctx.result(string);
    }
    void showApp(Context ctx, UIState state) {
        String string = renderer.renderAppToString(state, false);
        setContentTypeAndSend(ctx, string);
    }
}
