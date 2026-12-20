package org.example;

import io.javalin.config.JavalinConfig;

public class JavalinConfigurator {
    public static void configureJavalin(JavalinConfig config) {
        ServerController controller = new ServerController();
        config.staticFiles.enableWebjars();
        config.routes.get("/", ctx -> ctx.redirect("/todos"));
        config.routes.get("/todos", controller::showApp);
        config.routes.post("/todos/new", controller::addToDo);
        config.routes.post("/todos/{id}/delete", controller::deleteToDo);
        config.routes.post("/todos/{id}/update-status", controller::toggleStatus);
        config.routes.post("/todos/clearCompletedToDos", controller::clearCompletedToDos);
        config.routes.post("/todos/setFilter/{filter}", controller::setFilter);
        config.routes.get("/todos/{id}/edit", controller::showEditForm);
        config.routes.get("/todos/{id}", controller::showToDo);
        config.routes.post("/todos/{id}/edit", controller::updateTextOfTodo);
    }
}
