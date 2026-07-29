package my.example.demo.nplusone.repo;

import my.example.demo.nplusone.entity.Author;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    @Query("select a from Author a")
    List<Author> findAllPlain();

    @Query("select distinct a from Author a join fetch a.books")
    List<Author> findAllWithBooks();

    // scenario 10 in-memory pagination + join fetch. HHH90003004 in Hibernate logs
    @Query("select distinct a from Author a join fetch a.books")
    List<Author> findPageWithBooksJoinFetch(Pageable pageable);
}
