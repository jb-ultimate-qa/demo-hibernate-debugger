package my.example.demo.nplusone.repo;

import my.example.demo.nplusone.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("select p from Product p")
    List<Product> findAllPlain();

    @Query("select distinct p from Product p join fetch p.tags")
    List<Product> findAllWithTags();
}
