package com.example.ktra45pss13.service;

import com.example.ktra45pss13.entity.Book;
import com.example.ktra45pss13.exception.BookNotFoundException;
import com.example.ktra45pss13.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookService {

    private final BookRepository bookRepository;

    public List<Book> getAllBooks() {
        log.debug("Fetching all books");
        List<Book> books = bookRepository.findAll();
        log.info("Fetched {} books", books.size());
        return books;
    }

    public Book getBookById(Long id) {
        log.debug("Fetching book by id={}", id);
        return bookRepository.findById(id)
                .map(book -> {
                    log.info("Found book id={}", id);
                    return book;
                })
                .orElseThrow(() -> {
                    log.error("Book not found with id={}", id);
                    return new BookNotFoundException(id);
                });
    }

    public Book createBook(Book book) {
        log.debug("Creating book={}", book);
        validateBook(book);
        Book savedBook = bookRepository.save(book);
        log.info("Created book id={}", savedBook.getId());
        return savedBook;
    }

    public Book updateBook(Long id, Book book) {
        log.debug("Updating book id={} with payload={}", id, book);
        validateBook(book);
        Book existingBook = getBookById(id);
        existingBook.setTitle(book.getTitle());
        existingBook.setAuthor(book.getAuthor());
        existingBook.setCategory(book.getCategory());
        existingBook.setQuantity(book.getQuantity());
        Book updatedBook = bookRepository.save(existingBook);
        log.info("Updated book id={}", id);
        return updatedBook;
    }

    public Book patchBook(Long id, Map<String, Object> updates) {
        log.debug("Patching book id={} with updates={}", id, updates);
        Book existingBook = getBookById(id);

        if (updates.containsKey("title")) {
            existingBook.setTitle((String) updates.get("title"));
        }
        if (updates.containsKey("author")) {
            existingBook.setAuthor((String) updates.get("author"));
        }
        if (updates.containsKey("category")) {
            existingBook.setCategory((String) updates.get("category"));
        }
        if (updates.containsKey("quantity")) {
            existingBook.setQuantity(toInteger(updates.get("quantity")));
        }

        validateBook(existingBook);
        Book updatedBook = bookRepository.save(existingBook);
        log.info("Patched book id={}", id);
        return updatedBook;
    }

    public void deleteBook(Long id) {
        log.debug("Deleting book id={}", id);
        Book existingBook = getBookById(id);
        bookRepository.delete(existingBook);
        log.info("Deleted book id={}", id);
    }

    private void validateBook(Book book) {
        if (book == null) {
            log.error("Book payload is null");
            throw new IllegalArgumentException("Book payload is required");
        }
        if (isBlank(book.getTitle())) {
            log.error("Book title is blank");
            throw new IllegalArgumentException("Book title is required");
        }
        if (isBlank(book.getAuthor())) {
            log.error("Book author is blank");
            throw new IllegalArgumentException("Book author is required");
        }
        if (isBlank(book.getCategory())) {
            log.error("Book category is blank");
            throw new IllegalArgumentException("Book category is required");
        }
        if (book.getQuantity() == null || book.getQuantity() < 0) {
            log.error("Book quantity is invalid: {}", book.getQuantity());
            throw new IllegalArgumentException("Book quantity must be greater than or equal to 0");
        }
    }

    private Integer toInteger(Object value) {
        if (value instanceof Integer integerValue) {
            return integerValue;
        }
        if (value instanceof Number numberValue) {
            return numberValue.intValue();
        }
        if (value instanceof String stringValue) {
            return Integer.parseInt(stringValue);
        }
        throw new IllegalArgumentException("Book quantity must be a number");
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
