package in.codefarm.product.service.service;


import co.elastic.clients.elasticsearch._types.KnnSearch;
import in.codefarm.product.service.dto.ProductRequest;
import in.codefarm.product.service.dto.ProductResponse;
import in.codefarm.product.service.entity.Product;
import in.codefarm.product.service.entity.ProductDocument;
import in.codefarm.product.service.repository.ProductRepository;
import in.codefarm.product.service.repository.ProductSearchRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProductService {
    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final ProductSearchRepository productSearchRepository;
    private final EmbeddingService embeddingService;
    private final ElasticsearchOperations elasticsearchOperations;

    public ProductService(ProductRepository productRepository, ProductSearchRepository productSearchRepository, EmbeddingService embeddingService, ElasticsearchOperations elasticsearchOperations) {
        this.productRepository = productRepository;
        this.productSearchRepository = productSearchRepository;
        this.embeddingService = embeddingService;
        this.elasticsearchOperations = elasticsearchOperations;
    }

    @Transactional
    public ProductResponse addProduct(ProductRequest request) {
        logger.info("Adding product - {}", request);
        Product saved = saveToMySql(request);
        logger.info("Saved to mysql");

        saveToElasticSearch(saved);//latency
        logger.info("Saved to ES");

        return mapToResponse(saved);
    }

    public List<ProductResponse> searchByKeyword(String keyword) {
        logger.info("searchByKeyword - {} ", keyword);
        List<Product> results = productRepository.fullTextSearch(keyword);

        if (results.isEmpty()) {
            logger.info("doing the like search..");
            results = productRepository.likeSearch(keyword);
        }

        return results.stream()
                .map(p -> new ProductResponse(
                        p.getId(),
                        p.getTitle(),
                        p.getDescription(),
                        p.getCategory(),
                        p.getPrice()
                ))
                .toList();
    }

    public List<ProductResponse> searchFromElastic(String keyword) {
        logger.info("searchFromElastic - {} ", keyword);
        return productSearchRepository.search(keyword)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    public List<ProductResponse> semanticSearch(String keyword) {
        logger.info("semanticSearch - {} ", keyword);
        List<Float> queryVector =
                embeddingService.generateEmbedding(keyword);

        NativeQuery query = NativeQuery.builder()
                .withKnnSearches(knn -> knn
                        .field("embedding")
                        .queryVector(queryVector)
                        .k(10)
                        .numCandidates(100)
                        )
                .build();

        SearchHits<ProductDocument> hits =
                elasticsearchOperations.search(query, ProductDocument.class);

        return hits.stream()
                .map(hit -> mapToResponse(hit.getContent()))
                .toList();
    }


    private void saveToElasticSearch(Product saved) {
        String combinedText = saved.getTitle() + " " + saved.getDescription() + " " + saved.getPrice();
        List<Float> embedding = embeddingService.generateEmbedding(combinedText);
        logger.info("Generated embedding for product - {}",saved.getId());
        ProductDocument doc = mapToDocument(saved);
        doc.setEmbedding(embedding);
        productSearchRepository.save(doc);
    }

    private Product saveToMySql(ProductRequest request) {
        Product product = mapToEntity(request);
        return productRepository.save(product);
    }

    private ProductResponse mapToResponse(ProductDocument product) {
        return new ProductResponse(
                product.getId(),
                product.getTitle(),
                product.getDescription(),
                null,
                product.getPrice()
        );
    }

    private ProductResponse mapToResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getTitle(),
                product.getDescription(),
                product.getCategory(),
                product.getPrice()
        );
    }

    private ProductDocument mapToDocument(Product product) {
        ProductDocument productDocument = new ProductDocument();
        productDocument.setTitle(product.getTitle());
        productDocument.setDescription(product.getDescription());
        productDocument.setPrice(product.getPrice());
        productDocument.setId(product.getId());
       return productDocument;
    }

    private Product mapToEntity(ProductRequest request) {
        Product product = new Product();
        product.setTitle(request.title());
        product.setDescription(request.description());
        product.setCategory(request.category());
        product.setPrice(request.price());
        product.setCreatedDate(LocalDateTime.now());
        product.setUpdatedDate(LocalDateTime.now());
        return product;
    }

}
