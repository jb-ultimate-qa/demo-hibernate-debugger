package my.example.demo.nplusone.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import my.example.demo.nplusone.entity.*;
import my.example.demo.nplusone.repo.AuthorRepository;
import my.example.demo.nplusone.repo.BookRepository;
import my.example.demo.nplusone.repo.LegacyRecordRepository;
import my.example.demo.nplusone.repo.ProductRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * N+1 testing
 */
@Service
@RequiredArgsConstructor
public class NPlusOneScenarios {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;
    private final ProductRepository productRepository;
    private final LegacyRecordRepository legacyRecordRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @SneakyThrows
    @Transactional
    public Long seedData() {
        authorRepository.deleteAll();
        bookRepository.deleteAll();
        productRepository.deleteAll();

        // 5 authors with 3 books
        List<Publisher> publishers = new ArrayList<>();
        for (int p = 1; p <= 3; p++) {
            publishers.add(new Publisher("Publisher #" + p));
        }
        publishers.forEach(this::bookPublisherHelperSave);

        Long lastSeededAuthorId = 0L;
        for (int a = 1; a <= 5; a++) {
            Author author = authorRepository.save(new Author("Author #" + a));
            for (int b = 1; b <= 3; b++) {
                Book book = new Book(
                        "Book " + a + "." + b,
                        author,
                        publishers.get(b % publishers.size()));
                bookRepository.save(book);
                for (int r = 1; r <= 2; r++) {
                    entityManager.persist(
                            new Review("Review " + r + " for " + book.getTitle(), book));
                }
            }
            lastSeededAuthorId = author.getId();
        }

        for (int i = 1; i <= 5; i++) {
            Product product = new Product("Product #" + i);
            product.getTags().add("tag-a");
            product.getTags().add("tag-b");
            productRepository.save(product);
        }
        return lastSeededAuthorId;
    }

    private void bookPublisherHelperSave(Publisher publisher) {
        entityManager.persist(publisher);
    }

    @Transactional
    public void scenario1_LazyManyToOne() {
        System.out.println("\n\n===== Scenario 1: LAZY @ManyToOne w/o JOIN: select books + select N authors =====");
        List<Book> books = bookRepository.findAllPlain();
        for (Book book : books) {
            String authorName = book.getAuthor().getName(); // trigger
            System.out.println(book.getTitle() + " — " + authorName);
        }
    }

    @Transactional
    public void scenario1_LazyManyToOne_Fixed() {
        System.out.println("\n===== Scenario 1 (Fixed): with JOIN FETCH: select books join authors =====");
        List<Book> books = bookRepository.findAllWithAuthorAndPublisher();
        for (Book book : books) {
            System.out.println(book.getTitle() + " — " + book.getAuthor().getName());
        }
    }

    @Transactional
    public void scenario2_EagerWithoutJoin() {
        System.out.println("\n===== Scenario 2: FetchType.EAGER w/o Join: select books + select N publishers =====");
        List<?> results = entityManager
                .createQuery("select b from Book b")
                .getResultList();
        System.out.println("Amount of books: " + results.size());
    }

    @Transactional
    public void scenario3_LazyOneToManyCollection() {
        System.out.println("\n===== Scenario 3: LAZY @OneToMany: select authors + select N books =====");
        List<Author> authors = authorRepository.findAllPlain();
        for (Author author : authors) {
            int bookCount = author.getBooks().size();
            System.out.println(author.getName() + ": " + bookCount + " books");
        }
    }

    @Transactional
    public void scenario3_LazyOneToManyCollection_Fixed() {
        System.out.println("\n===== Scenario 3 (Fixed): LAZY @OneToMany: select authors join books (but anyway N publishers) =====");
        List<Author> authors = authorRepository.findAllWithBooks();
        for (Author author : authors) {
            System.out.println(author.getName() + ": " + author.getBooks().size());
        }
    }

    @Transactional
    public void scenario4_ElementCollection() {
        System.out.println("\n===== Scenario 4: ElementCollection: select products + select N tags =====");
        List<Product> products = productRepository.findAllPlain();
        for (Product product : products) {
            long tagCount = product.getTags().size();
            System.out.println(product.getName() + ": " + tagCount + " tags");
        }
    }

    @Transactional
    public void scenario4_ElementCollection_Fixed() {
        System.out.println("\n===== Scenario 4 (Fixed): ElementCollection: select products join tags =====");
        List<Product> products = productRepository.findAllWithTags();
        for (Product product : products) {
            System.out.println(product.getName() + ": " + product.getTags().size());
        }
    }

    @Transactional
    public void scenario5_NestedAssociationChain() {
        System.out.println("\n===== Scenario 5: Nested Association Chain NxM: authors -> N books x M reviews  =====");
        List<Author> authors = authorRepository.findAllPlain();
        for (Author author : authors) {
            for (Book book : author.getBooks()) {           // level 1
                int reviewCount = book.getReviews().size(); // level 2
                System.out.println(book.getTitle() + ": " + reviewCount + " reviews");
            }
        }
    }

    @Transactional
    public void scenario6_CascadeDeleteOrphanRemoval(Long authorId) {
        System.out.println("\n===== Scenario 6: Cascade Delete Orphan Removal: delete author -> delete books and reviews =====");
        Author author = authorRepository.findById(authorId).orElseThrow();
        author.getBooks().clear();
        entityManager.flush();
    }

    @Transactional
    public void scenario7_MergeWithoutBatching(List<LegacyRecord> records) {
        System.out.println("\n===== Scenario 7: select-before-update when merge() entity with manual id =====");
        for (LegacyRecord record : records) {
            entityManager.merge(record); // SELECT + INSERT/UPDATE for each
        }
    }

    @Transactional
    public void scenario7_MergeWithoutBatching_Fixed(List<LegacyRecord> records) {
        System.out.println("\n===== Scenario 7 (Fixed): saveAll() =====");
        legacyRecordRepository.saveAll(records);
    }

    @Transactional
    public void scenario8_OptimisticLockUpdatesWithoutBatch() {
        System.out.println("\n===== Scenario 8 OptimisticLock Updates Without Batch: N identical UPDATE ... WHERE id=? AND version=? =====");
        List<Book> books = bookRepository.findAllPlain();
        for (Book book : books) {
            book.setTitle(book.getTitle() + " (edited)");
        }
        entityManager.flush();
    }

    @Transactional
    public void scenario9_DtoProjectionThenLazyFetch() {
        System.out.println("\n===== Scenario 9 DTO without association =====");
        List<BookDto> dtos = bookRepository.findAllAsDto();
        for (BookDto dto : dtos) {
            Book book = entityManager.find(Book.class, dto.getId()); // N+1 trigger
            System.out.println(dto.getTitle() + " — " + book.getAuthor().getName());
        }
    }

    @Transactional
    public void scenario10_PaginationWithJoinFetchCollection() {
        System.out.println("\n===== Scenario 10: in-memory pagination + join fetch. HHH000104 in Hibernate logs =====");
        List<Author> page = authorRepository.findPageWithBooksJoinFetch(
                PageRequest.of(0, 10));
        System.out.println("Authors per page: " + page.size());
    }
}
