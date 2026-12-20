package org.example;

import io.javalin.config.JavalinConfig;

public class JavalinConfigurator {
    public static void configureJavalin(JavalinConfig config) {
        ServerController controller = new ServerController();
        config.staticFiles.enableWebjars();
        // TODO Aufgabe 6.3: Weiterleitung von "/" auf "/todos"
        config.routes.get("/todos", controller::showApp);
        config.routes.post("/todos/new", controller::addToDo);
        config.routes.post("/todos/{id}/delete", controller::deleteToDo);
        config.routes.post("/todos/{id}/update-status", controller::toggleStatus);
        config.routes.post("/todos/clearCompletedToDos", controller::clearCompletedToDos);
        config.routes.post("/todos/setFilter/{filter}", controller::setFilter);
        config.routes.get("/todos/{id}/edit", controller::showEditForm);
        // TODO Aufgabe 6.2: Route für GET /todos/{id}
        config.routes.post("/todos/{id}/edit", controller::updateTextOfTodo);
    }
}
