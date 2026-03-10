package in.codefarm.product.service.controller;

import in.codefarm.product.service.dto.ProductRequest;
import in.codefarm.product.service.dto.ProductResponse;
import in.codefarm.product.service.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/product")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> addProduct(@Valid @RequestBody ProductRequest productRequest) {
        return ResponseEntity.ok(productService.addProduct(productRequest));
    }

    @GetMapping("/search/keyword")
    public List<ProductResponse> searchByKeyword(@RequestParam("q") String keyword) {
        return productService.searchByKeyword(keyword);
    }

    @GetMapping("/search/es")
    public List<ProductResponse> searchElastic(@RequestParam("q") String keyword) {
        return productService.searchFromElastic(keyword);
    }

    @GetMapping("/search/semantic")
    public List<ProductResponse> semantic(
            @RequestParam("q") String q) {
        return productService.semanticSearch(q);
    }
}
