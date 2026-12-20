package org.example;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TemplateRendererTest {
    private final UIState state = new UIState("All",
            List.of(new ToDo(1, "Classpath task")), "1 item left");

    @Test
    void rendersHtmlAndHyperviewResponses() {
        var renderer = new TemplateRenderer();

        String document = renderer.renderAppToString(state, false, "application/vnd.hyperview+xml");
        assertTrue(document.contains("<doc xmlns=\"https://hyperview.org/hyperview\">"));
        assertTrue(document.contains("Classpath task"));
        assertTrue(renderer.renderAppToString(state, false).contains("<!DOCTYPE html>"));
        assertTrue(renderer.renderAppToString(state, true, "application/vnd.hyperview_fragment+xml")
                .contains("id=\"todoapp\""));
        assertTrue(renderer.renderToDoToString(state.selectedToDos().getFirst(), true,
                "application/vnd.hyperview_fragment+xml").contains("value=\"Classpath task\""));
        assertTrue(renderer.renderToDoToString(state.selectedToDos().getFirst(), false,
                "application/vnd.hyperview+xml").contains("<doc"));
    }
}
