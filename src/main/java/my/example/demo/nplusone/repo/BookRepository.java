package my.example.demo.nplusone.repo;

import my.example.demo.nplusone.entity.BookDto;
import my.example.demo.nplusone.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    @Query("select b from Book b")
    List<Book> findAllPlain();

    @Query("select b from Book b join fetch b.author join fetch b.publisher")
    List<Book> findAllWithAuthorAndPublisher();

    // scenario 9: DTO
    @Query("select new my.example.demo.nplusone.entity.BookDto(b.id, b.title) from Book b")
    List<BookDto> findAllAsDto();
}
