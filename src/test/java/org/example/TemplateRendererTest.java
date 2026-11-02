package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TemplateRendererTest {
    @TempDir
    Path workingDirectory;

    private final UIState state = new UIState("All",
            List.of(new ToDo(1, "Classpath task")), "1 item left");

    @Test
    void fallsBackToBundledTemplatesWhenStartedOutsideTheSourceDirectory() {
        var renderer = new TemplateRenderer(workingDirectory.resolve("src/main/jte"), false);

        String document = renderer.renderAppToString(state, false, ClientRepresentation.HYPERVIEW);
        assertTrue(document.contains("<doc xmlns=\"https://hyperview.org/hyperview\">"));
        assertTrue(document.contains("Classpath task"));
        assertTrue(renderer.renderAppToString(state, false).contains("<!DOCTYPE html>"));
        assertTrue(renderer.renderAppToString(state, true, ClientRepresentation.HYPERVIEW_FRAGMENT)
                .contains("id=\"todoapp\""));
        assertTrue(renderer.renderToDoToString(state.selectedToDos().getFirst(), true,
                ClientRepresentation.HYPERVIEW_FRAGMENT).contains("value=\"Classpath task\""));
    }

    @Test
    void keepsLocalTemplatesEditableWhenTheSourceDirectoryExists() throws IOException {
        Path sourceDirectory = createLocalTemplate();
        var renderer = new TemplateRenderer(sourceDirectory, false);

        assertTrue(renderer.renderAppToString(state, false, ClientRepresentation.HYPERVIEW)
                .contains("local-template"));
    }

    @Test
    void productionAlwaysUsesBundledTemplatesEvenIfLocalSourcesExist() throws IOException {
        Path sourceDirectory = createLocalTemplate();
        var renderer = new TemplateRenderer(sourceDirectory, true);

        String document = renderer.renderAppToString(state, false, ClientRepresentation.HYPERVIEW);
        assertTrue(document.contains("Classpath task"));
        assertFalse(document.contains("local-template"));
    }

    private Path createLocalTemplate() throws IOException {
        Path sourceDirectory = workingDirectory.resolve("src/main/jte");
        Files.createDirectories(sourceDirectory.resolve("app"));
        Files.writeString(sourceDirectory.resolve("app/mainPage.jte"), """
                @param org.example.UIState state
                <doc xmlns="https://hyperview.org/hyperview">
                    <screen><body><text>local-template</text></body></screen>
                </doc>
                """);
        return sourceDirectory;
    }
}
