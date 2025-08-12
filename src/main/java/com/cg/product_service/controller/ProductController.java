package com.cg.product_service.controller;



import com.cg.product_service.model.Product;
import com.cg.product_service.repository.ProductRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductRepository repository;

    public ProductController(ProductRepository repository) {
        this.repository = repository;
    }

    @GetMapping(value = "/all")
    @CircuitBreaker(name = "productService", fallbackMethod = "fallbackGetAll")
    public List<Product> getAll() {
        return repository.findAll();
    }

    public List<Product> fallbackGetAll(Throwable t) {
        return List.of(new Product(null, "Fallback Product",0.0, 0,null));
    }
    @GetMapping(value = "/{id}")
    public ResponseEntity<Product> getTutorialById(@PathVariable("id") long id) {
        Optional<Product> productData = repository.findById(id);

        if (productData.isPresent()) {
            return new ResponseEntity<>(productData.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
//    @GetMapping("{id}")
//    public ResponseEntity<Product> getById(@PathVariable Long id) {
//        return repository.findById(id)
//                .map(ResponseEntity::ok)
//                .orElse(ResponseEntity.notFound().build());
//    }
//

    @PostMapping
    public Product create(@RequestBody Product product) {
        return repository.save(product);
    }
}
