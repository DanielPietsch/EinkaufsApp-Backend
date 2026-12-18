package Webtech.EinkaufsApp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.server.ResponseStatusException;

import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServiceUnavailable;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

// Wie @WebMvcTest, nur für ausgehende Aufrufe
@RestClientTest(ProductService.class)
class ProductServiceTest {

    @Autowired
    private ProductService service;

    // Spielt Open Food Facts, es geht kein echter Aufruf ins Internet
    @Autowired
    private MockRestServiceServer server;

    // Legt fest, womit Open Food Facts auf den nächsten Aufruf antwortet
    private void respondWith(String product) {
        server.expect(requestTo(startsWith("https://world.openfoodfacts.org/api/v3/product/12345678?")))
                .andExpect(header("User-Agent", startsWith("EinkaufsApp/1.0")))
                .andRespond(withSuccess("{\"status\":\"success\",\"product\":" + product + "}",
                        MediaType.APPLICATION_JSON));
    }

    @Test
    void findShouldReturnGermanNameAndCategory() {
        respondWith("{\"product_name\":\"Milk\",\"product_name_de\":\"Milch\","
                + "\"categories_tags\":[\"en:dairies\",\"en:milks\"]}");
        assertEquals(new Product("Milch", "Milchprodukte"), service.find("12345678"));
    }

    @Test
    void findShouldUseGeneralNameWhenGermanNameIsMissing() {
        respondWith("{\"product_name\":\"Milk\",\"product_name_de\":\"\"}");
        assertEquals(new Product("Milk", "Sonstiges"), service.find("12345678"));
    }

    // Läuft einmal pro Zeile: links der Tag von Open Food Facts, rechts unsere Kategorie
    @ParameterizedTest
    @CsvSource({
            "en:dairies, Milchprodukte",
            "en:dairy-substitutes, Milchprodukte",
            "en:beverages, Getränke",
            "en:meats-and-their-products, Fleisch & Fisch",
            "en:seafood, Fleisch & Fisch",
            "en:breads, Backwaren",
            "en:fresh-fruits, Obst & Gemüse",
            "en:fresh-vegetables, Obst & Gemüse",
            "en:pastas, Vorrat"
    })
    void findShouldTranslateTagIntoCategory(String tag, String category) {
        respondWith("{\"product_name\":\"Test\",\"categories_tags\":[\"" + tag + "\"]}");
        assertEquals(category, service.find("12345678").category());
    }

    @Test
    void kefirShouldBeMilchprodukteAndNotGetraenke() {
        respondWith("{\"product_name\":\"Kefir\",\"categories_tags\":[\"en:beverages\",\"en:dairies\"]}");
        assertEquals("Milchprodukte", service.find("12345678").category());
    }

    @Test
    void unknownBarcodeShouldThrow404() {
        server.expect(requestTo(startsWith("https://"))).andRespond(withResourceNotFound());
        var exception = assertThrows(ResponseStatusException.class, () -> service.find("12345678"));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void productWithoutNameShouldThrow404() {
        respondWith("{\"categories_tags\":[\"en:dairies\"]}");
        var exception = assertThrows(ResponseStatusException.class, () -> service.find("12345678"));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void overloadedOpenFoodFactsShouldThrow502() {
        server.expect(requestTo(startsWith("https://"))).andRespond(withServiceUnavailable());
        var exception = assertThrows(ResponseStatusException.class, () -> service.find("12345678"));
        assertEquals(HttpStatus.BAD_GATEWAY, exception.getStatusCode());
    }
}
