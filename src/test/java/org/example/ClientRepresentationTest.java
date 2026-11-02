package org.example;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientRepresentationTest {
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "*/*", "application/*", "text/html", "application/xml",
            "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8",
            "application/vnd.hyperview+xml;q=0, */*;q=1",
            "application/vnd.hyperview+xml;q=0.4,text/html;q=0.9",
            "application/vnd.hyperview+xml;q=0.4,text/*;q=0.9",
            "application/vnd.hyperview+xml;q=invalid",
            "application/vnd.hyperview+xml;q=NaN",
            "application/vnd.hyperview+xml;q=2",
            "application/vnd.hyperview+xml-extra"
    })
    void keepsWebAsDefault(String accept) {
        assertEquals(ClientRepresentation.WEB, ClientRepresentation.fromAccept(accept));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "application/vnd.hyperview+xml",
            "Application/Vnd.Hyperview+Xml; charset=utf-8",
            "application/vnd.hyperview+xml, */*;q=0.8",
            "text/html;q=0.5, application/vnd.hyperview+xml;q=0.9",
            "application/vnd.hyperview+xml;q=0.5, text/html;q=0, */*;q=1"
    })
    void selectsExplicitlyAcceptedHyperview(String accept) {
        assertEquals(ClientRepresentation.HYPERVIEW, ClientRepresentation.fromAccept(accept));
    }
}
