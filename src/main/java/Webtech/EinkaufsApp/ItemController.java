package Webtech.EinkaufsApp;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
public class ItemController {
    private static final Logger logger =
            LoggerFactory.getLogger(ItemController.class);
    @Autowired
    private ItemService service;

    // Principal ist das angemeldete Konto, getName() der Name aus dem Token
    @GetMapping("/items")
    public List<Item> getItems(Principal principal) {
        logger.info("GET /items");
        return service.getAll(principal.getName());
    }

    // @Valid prüft die Regeln aus Item.java. Bei einem Verstoß antwortet Spring mit 400.
    @PostMapping("/items")
    public ResponseEntity<Item> createItem(@Valid @RequestBody Item item, Principal principal) {
        Item saved = service.save(item, principal.getName());
        logger.info("POST /items: '{}' mit id {} gespeichert", saved.getName(),
                saved.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // PUT ersetzt das ganze Item (Abhaken und später Bearbeiten). Unbekannte id: 404 aus dem Service.
    @PutMapping("/items/{id}")
    public ResponseEntity<Item> updateItem(@PathVariable Long id, @Valid
    @RequestBody Item item, Principal principal) {
        Item updated = service.update(id, item, principal.getName());
        logger.info("PUT /items/{}: '{}' aktualisiert", id, updated.getName());
        return ResponseEntity.ok(updated);
    }

    // 204 No Content: erfolgreich gelöscht, die Antwort hat keinen Inhalt
    @DeleteMapping("/items/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id, Principal principal) {
        service.delete(id, principal.getName());
        logger.info("DELETE /items/{}: gelöscht", id);
        return ResponseEntity.noContent().build();
    }
}
