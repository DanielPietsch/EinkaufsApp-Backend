package Webtech.EinkaufsApp;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// Sucht Produkte in Open Food Facts, einer freien Datenbank für Lebensmittel
@Service
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    private static final String SEARCH_PATH = "/api/v3/product/{barcode}?fields=product_name,product_name_de,categories_tags";

    private final RestClient client;

    // Den Builder liefert Spring Boot. Im User-Agent stellt sich die App vor,
    // das verlangt Open Food Facts.
    public ProductService(RestClient.Builder builder) {
        client = builder
                .baseUrl("https://world.openfoodfacts.org")
                .defaultHeader(HttpHeaders.USER_AGENT,
                        "EinkaufsApp/1.0 (https://einkaufsapp-frontend.onrender.com)")
                .build();
    }

    // 404, wenn es zum Barcode kein Produkt mit Namen gibt
    public Product find(String barcode) {
        FoundProduct found = load(barcode);
        // Der deutsche Name fehlt manchmal, dann den allgemeinen nehmen
        String name = StringUtils.hasText(found.germanName()) ? found.germanName() : found.name();
        if (!StringUtils.hasText(name)) {
            throw notFound(barcode);
        }
        return new Product(name.trim(), toCategory(found.tags()));
    }

    private FoundProduct load(String barcode) {
        try {
            return client.get()
                    .uri(SEARCH_PATH, barcode)
                    .retrieve()
                    .body(SearchResult.class)
                    .product();
        } catch (HttpClientErrorException.NotFound e) {
            throw notFound(barcode);
        } catch (RestClientException e) {
            // Open Food Facts ist überlastet, zu langsam oder nicht erreichbar
            logger.warn("Keine brauchbare Antwort von Open Food Facts: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Keine brauchbare Antwort von Open Food Facts", e);
        }
    }

    private ResponseStatusException notFound(String barcode) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Kein Produkt zum Barcode " + barcode);
    }

    // Übersetzt die Tags in unsere Kategorien aus types.ts im Frontend.
    // Die Reihenfolge zählt: Kefir ist auch ein Getränk, gehört aber zu den Milchprodukten.
    private String toCategory(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return "Sonstiges";
        }
        if (tags.contains("en:dairies") || tags.contains("en:dairy-substitutes")) {
            return "Milchprodukte";
        }
        if (tags.contains("en:beverages")) {
            return "Getränke";
        }
        if (tags.contains("en:meats-and-their-products") || tags.contains("en:seafood")) {
            return "Fleisch & Fisch";
        }
        if (tags.contains("en:breads")) {
            return "Backwaren";
        }
        if (tags.contains("en:fresh-fruits") || tags.contains("en:fresh-vegetables")) {
            return "Obst & Gemüse";
        }
        // Alles andere sind verpackte Lebensmittel wie Nudeln, Konserven oder Schokolade
        return "Vorrat";
    }

    // Die Antwort von Open Food Facts, nur mit den Feldern, die wir brauchen
    record SearchResult(FoundProduct product) {
    }

    record FoundProduct(
            @JsonProperty("product_name") String name,
            @JsonProperty("product_name_de") String germanName,
            @JsonProperty("categories_tags") List<String> tags) {
    }
}
