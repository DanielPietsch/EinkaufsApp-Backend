package Webtech.EinkaufsApp;

import jakarta.validation.constraints.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    @Autowired
    private ProductService service;

    // Ein Barcode hat 8 bis 14 Ziffern. Alles andere beantwortet Spring mit 400,
    // ohne Open Food Facts zu fragen.
    @GetMapping("/products/{barcode}")
    public Product getProduct(@PathVariable @Pattern(regexp = "\\d{8,14}") String barcode) {
        logger.info("GET /products/{}", barcode);
        return service.find(barcode);
    }
}
