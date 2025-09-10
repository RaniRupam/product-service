package service.products.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import service.products.Model.Product;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product,Long> {

    Optional<Product> findByProductCode(String productCode);
    List<Product> findByCategory(String category);
    List<Product> findByAvailable(Boolean available);
    boolean existsByProductCode(String productCode);
}
