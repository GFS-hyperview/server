package org.example;

import io.javalin.http.Context;

public class ServerView {
    TemplateRenderer renderer = new TemplateRenderer();
    private ClientRepresentation representation(Context ctx) {
        ClientRepresentation selected = ctx.attribute(ClientRepresentation.CONTEXT_KEY);
        return selected != null ? selected : ClientRepresentation.fromAccept(ctx.header("Accept"));
    }
    private void setContentTypeAndSend(Context ctx, String string) {
        ctx.contentType(representation(ctx).mediaType() + "; charset=utf-8");
        // Both negotiation and HTMX change the response at the same URL.
        ctx.header("Vary", "Accept, HX-Request");
        ctx.result(string);
    }
    void showApp(Context ctx, UIState state) {
        ClientRepresentation selected = representation(ctx);
        // Hyperview chooses documents versus fragments through Accept, even for GET/POST.
        boolean partial = selected.isHyperview()
                ? selected == ClientRepresentation.HYPERVIEW_FRAGMENT
                : ctx.header("HX-Request") != null;
        String string = renderer.renderAppToString(state, partial, selected);
        setContentTypeAndSend(ctx, string);
    }
    void showToDo(Context ctx, ToDo todo, Boolean editing) {
        setContentTypeAndSend(ctx, renderer.renderToDoToString(todo, editing, representation(ctx)));
    }
}
