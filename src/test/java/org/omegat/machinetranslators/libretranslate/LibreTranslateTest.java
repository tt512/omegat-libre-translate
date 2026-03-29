package org.omegat.machinetranslators.libretranslate;

import org.omegat.core.TestCore;
import org.omegat.util.Language;
import org.omegat.util.Preferences;

import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.junit.WireMockRule;
import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class LibreTranslateTest extends TestCore {

    @Rule
    public WireMockRule wireMockRule = new WireMockRule(
            WireMockConfiguration.wireMockConfig().dynamicPort().dynamicHttpsPort());

    @Test
    public void testGetJsonResults() throws Exception {
        Preferences.setPreference(LibreTranslate.ALLOW_LIBRE_TRANSLATE, true);
        LibreTranslate translator = new LibreTranslate("https://localhost/");
        String json = "{\n    \"translatedText\": \"¡Hola!\"\n}";
        String result = translator.getJsonResults(json);
        Assert.assertEquals("¡Hola!", result);
    }

    @Test
    public void testGetJsonResultsWithWrongJson() {
        Preferences.setPreference(LibreTranslate.ALLOW_LIBRE_TRANSLATE, true);
        LibreTranslate translator = new LibreTranslate("https://localhost/");
        String json = "{ \"response\": \"failed\" }";
        assertThrows(Exception.class, () -> translator.getJsonResults(json));
    }

    @Test
    public void testResponse() throws Exception {
        Preferences.setPreference(LibreTranslate.ALLOW_LIBRE_TRANSLATE, true);
        String request = "{\"source\":\"en\",\"target\":\"es\",\"q\":\"Hello, how are you today?\"}";
        String response = "{\"translatedText\":\"Hola, ¿cómo estás hoy?\"}";

        WireMock.stubFor(WireMock.post(WireMock.anyUrl())
                .withRequestBody(WireMock.equalToJson(request))
                .willReturn(WireMock.aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(response)));

        int port = wireMockRule.port();
        String url = String.format("http://localhost:%d/translate", port);
        LibreTranslate translator = new LibreTranslate(url);
        String result = translator.translate(new Language("en"), new Language("es"), "Hello, how are you today?");
        assertEquals("Hola, ¿cómo estás hoy?", result);
    }
}
