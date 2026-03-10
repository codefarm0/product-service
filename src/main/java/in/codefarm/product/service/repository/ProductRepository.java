package in.codefarm.product.service.repository;

import in.codefarm.product.service.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    @Query(
            value = """
        SELECT *
        FROM products
        WHERE MATCH(title, description) AGAINST (:keyword IN NATURAL LANGUAGE MODE)
        """,
            nativeQuery = true
    )
    List<Product> fullTextSearch(@Param("keyword") String keyword);

    @Query("""
        SELECT p FROM Product p
        WHERE lower(p.title) LIKE lower(concat('%', :keyword, '%'))
           OR lower(p.description) LIKE lower(concat('%', :keyword, '%'))
    """)
    List<Product> likeSearch(@Param("keyword") String keyword);
}
