import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class HyperviewServerTest {
    private static final String HXML = "application/vnd.hyperview+xml";
    private static final String FRAGMENT = "application/vnd.hyperview_fragment+xml";
    private static final String NAMESPACE = "https://hyperview.org/hyperview";
    private final HttpClient client = HttpClient.newHttpClient();
    private Javalin server;

    @BeforeEach
    void startServer() {
        server = Main.createServer().start(0);
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    @Test
    void servesHtmlByDefaultAndKeepsHtmxFragments() throws Exception {
        var browser = get("/todos", "text/html,application/xml;q=0.9,*/*;q=0.8");
        assertEquals(200, browser.statusCode());
        assertTrue(browser.headers().firstValue("Content-Type").orElseThrow().startsWith("text/html"));
        assertTrue(browser.body().contains("<!DOCTYPE html>"));
        assertTrue(get("/todos", null).body().contains("<!DOCTYPE html>"));
        assertTrue(get("/todos", HXML + ";q=0").body().contains("<!DOCTYPE html>"));

        var htmx = send(HttpRequest.newBuilder(uri("/todos"))
                .header("Accept", "*/*").header("HX-Request", "true").GET().build());
        assertFalse(htmx.body().contains("<!DOCTYPE html>"));
        assertTrue(htmx.body().contains("class=\"header\""));
        assertEquals("Accept, HX-Request", htmx.headers().firstValue("Vary").orElseThrow());
    }

    @Test
    void servesHyperviewDocumentAndAllTodoActionsAsXmlFragments() throws Exception {
        var initial = get("/todos", "application/xml, " + HXML);
        assertEquals("doc", xml(initial, "doc").getDocumentElement().getLocalName());
        assertTrue(initial.body().contains("id=\"todoapp\""));
        assertTrue(initial.body().contains("<styles>"));
        assertFalse(initial.body().contains("htmx"));

        String text = "Milk <bread> & \"coffee\" 'tea'\u00a0café 🦥";
        var added = post("/todos/new", "text_of_new_todo", text);
        assertTrue(xml(added, "view").getDocumentElement().getTextContent().contains(text));
        assertTrue(added.body().contains("1 item left"));
        assertEquals("todoapp", xml(added, "view").getDocumentElement().getAttribute("id"));

        var editing = xml(get("/todos/1/edit", "application/xml, " + FRAGMENT), "form");
        assertEquals(text, editing.getElementsByTagNameNS(NAMESPACE, "text-field")
                .item(0).getAttributes().getNamedItem("value").getNodeValue());
        assertEquals("todo1", xml(get("/todos/1", "application/xml, " + FRAGMENT), "view")
                .getDocumentElement().getAttribute("id"));

        String updated = "Updated <todo> & café";
        assertTrue(xml(post("/todos/1/edit", "updated_text_of_new_todo", updated), "view")
                .getDocumentElement().getTextContent().contains(updated));
        assertTrue(post("/todos/1/update-status", null, null).body().contains("TodoText Completed"));

        var active = xml(post("/todos/setFilter/Active", null, null), "view");
        assertFalse(active.getDocumentElement().getTextContent().contains(updated));
        assertTrue(active.getDocumentElement().getTextContent().contains("0 items left"));
        assertTrue(xml(post("/todos/setFilter/Completed", null, null), "view")
                .getDocumentElement().getTextContent().contains(updated));

        var cleared = xml(post("/todos/clearCompletedToDos", null, null), "view");
        assertFalse(cleared.getDocumentElement().getTextContent().contains(updated));
        post("/todos/setFilter/All", null, null);
        post("/todos/new", "text_of_new_todo", "Delete this task");
        assertFalse(xml(post("/todos/1/delete", null, null), "view")
                .getDocumentElement().getTextContent().contains("Delete this task"));
    }

    @Test
    void acceptsMultipartFormSubmissionsFromHyperview() throws Exception {
        String body = "--hyperview-test\r\n"
                + "Content-Disposition: form-data; name=\"text_of_new_todo\"\r\n\r\n"
                + "Multipart task\r\n--hyperview-test--\r\n";
        var response = send(HttpRequest.newBuilder(uri("/todos/new"))
                .header("Accept", "application/xml, " + FRAGMENT)
                .header("Content-Type", "multipart/form-data; boundary=hyperview-test")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build());
        assertTrue(xml(response, "view").getDocumentElement().getTextContent().contains("Multipart task"));
    }

    @Test
    void distinguishesDocumentsAndFragmentsByAcceptRatherThanHttpMethod() throws Exception {
        xml(get("/todos", "application/xml, " + FRAGMENT), "view");
        var navigationPost = send(HttpRequest.newBuilder(uri("/todos/new"))
                .header("Accept", "application/xml, " + HXML)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("text_of_new_todo=Task")).build());
        xml(navigationPost, "doc");
        xml(get("/todos/1/edit", "application/xml, " + HXML), "doc");
        xml(get("/todos/1", "application/xml, " + HXML), "doc");
    }

    @Test
    void redirectsTheServerRootToTheAppEntryPoint() throws Exception {
        var response = get("/", "application/xml, " + HXML);
        assertEquals(302, response.statusCode());
        assertEquals("/todos", response.headers().firstValue("Location").orElseThrow());
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + server.port() + path);
    }

    private HttpResponse<String> get(String path, String accept) throws Exception {
        var request = HttpRequest.newBuilder(uri(path)).GET();
        if (accept != null) {
            request.header("Accept", accept);
        }
        return send(request.build());
    }

    private HttpResponse<String> post(String path, String name, String value) throws Exception {
        String body = name == null ? "" : name + "=" + URLEncoder.encode(value, StandardCharsets.UTF_8);
        return send(HttpRequest.newBuilder(uri(path)).header("Accept", "application/xml, " + FRAGMENT)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build());
    }

    private HttpResponse<String> send(HttpRequest request) throws Exception {
        return client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private Document xml(HttpResponse<String> response, String root) throws Exception {
        assertEquals(200, response.statusCode(), response.body());
        assertTrue(response.headers().firstValue("Content-Type").orElseThrow()
                .startsWith(root.equals("doc") ? HXML : FRAGMENT));
        assertEquals("Accept, HX-Request", response.headers().firstValue("Vary").orElseThrow());
        var factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        var document = factory.newDocumentBuilder().parse(new InputSource(new StringReader(response.body())));
        assertEquals(root, document.getDocumentElement().getLocalName());
        assertEquals(NAMESPACE, document.getDocumentElement().getNamespaceURI());
        return document;
    }
}
