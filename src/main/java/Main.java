import io.javalin.Javalin;
import org.example.JavalinConfigurator;
import org.example.TemplateRenderer;
import org.example.ToDo;
import org.example.UIState;

public void main() {
    Javalin server = Javalin.create(JavalinConfigurator::configureJavalin);
    server.start(5050);
}
