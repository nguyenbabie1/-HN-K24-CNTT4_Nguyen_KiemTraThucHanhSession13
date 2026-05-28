package com.example.ktra45pss13.service;

import com.example.ktra45pss13.entity.Book;
import com.example.ktra45pss13.exception.BookNotFoundException;
import com.example.ktra45pss13.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void getAllBooks_returnList() {
        when(bookRepository.findAll()).thenReturn(List.of(
                new Book(1L, "Clean Code", "Robert C. Martin", "Programming", 5),
                new Book(2L, "Effective Java", "Joshua Bloch", "Programming", 3)
        ));

        List<Book> books = bookService.getAllBooks();

        assertEquals(2, books.size());
    }

    @Test
    void getBookById_found() {
        Book book = new Book(1L, "Clean Code", "Robert C. Martin", "Programming", 5);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        Book result = bookService.getBookById(1L);

        assertEquals(book, result);
    }

    @Test
    void getBookById_notFound() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(BookNotFoundException.class, () -> bookService.getBookById(1L));
    }

    @Test
    void createBook_success() {
        Book book = new Book(null, "Clean Code", "Robert C. Martin", "Programming", 5);
        Book savedBook = new Book(1L, "Clean Code", "Robert C. Martin", "Programming", 5);
        when(bookRepository.save(book)).thenReturn(savedBook);

        Book result = bookService.createBook(book);

        assertEquals(savedBook, result);
        verify(bookRepository, times(1)).save(book);
    }

    @Test
    void deleteBook_notFound() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(BookNotFoundException.class, () -> bookService.deleteBook(1L));
        verify(bookRepository, never()).delete(org.mockito.ArgumentMatchers.any(Book.class));
    }
}
