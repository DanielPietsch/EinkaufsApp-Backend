package Webtech.EinkaufsApp;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ItemController {

  private static final Logger logger = LoggerFactory.getLogger(ItemController.class);

  @Autowired
  private ItemService service;

  @GetMapping("/items")
  public List<Item> getItems() {
    logger.info("GET /items");
    return service.getAll();
  }

  // @Valid prüft die Regeln aus Item.java. Bei einem Verstoß antwortet Spring mit 400.
  @PostMapping("/items")
  public ResponseEntity<Item> createItem(@Valid @RequestBody Item item) {
    Item saved = service.save(item);
    logger.info("POST /items: '{}' mit id {} gespeichert", saved.getName(), saved.getId());
    return ResponseEntity.status(HttpStatus.CREATED).body(saved);
  }
}