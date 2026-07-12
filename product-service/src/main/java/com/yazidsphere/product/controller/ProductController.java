package com.yazidsphere.product.controller;
import com.yazidsphere.product.entity.Product;import com.yazidsphere.product.repository.ProductRepository;import java.math.BigDecimal;import java.util.*;import org.springframework.data.domain.*;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/products") public class ProductController{private final ProductRepository repo;public ProductController(ProductRepository r){repo=r;}
 @GetMapping public Page<ProductView> all(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return repo.findAll(PageRequest.of(page,size,Sort.by("name"))).map(ProductView::from);}
 @GetMapping("/{id}") public ProductView one(@PathVariable UUID id){return ProductView.from(repo.findById(id).orElseThrow());}
 @PostMapping public ResponseEntity<ProductView> create(@RequestBody CreateProduct x){var p=repo.save(new Product(UUID.randomUUID(),x.sku,x.slug,x.name,x.description,x.category,x.price,x.imageUrl));return ResponseEntity.status(201).body(ProductView.from(p));}
 public record CreateProduct(String sku,String slug,String name,String description,String category,BigDecimal price,String imageUrl){} public record ProductView(UUID id,String sku,String slug,String name,String description,String category,BigDecimal price,String currency,String imageUrl,boolean active){static ProductView from(Product p){return new ProductView(p.id,p.sku,p.slug,p.name,p.description,p.category,p.price,p.currency,p.imageUrl,p.active);}}
}
