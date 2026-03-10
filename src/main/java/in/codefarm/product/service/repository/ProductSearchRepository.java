package in.codefarm.product.service.repository;

import in.codefarm.product.service.entity.ProductDocument;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductSearchRepository
        extends ElasticsearchRepository<ProductDocument, Long> {

    @Query("""
    {
      "multi_match": {
        "query": "?0",
        "fields": ["title", "description"]
      }
    }
    """)
    List<ProductDocument> search(String keyword);
}
