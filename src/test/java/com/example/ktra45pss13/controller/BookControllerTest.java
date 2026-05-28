package com.example.ktra45pss13.controller;

import com.example.ktra45pss13.entity.Book;
import com.example.ktra45pss13.exception.BookNotFoundException;
import com.example.ktra45pss13.exception.GlobalExceptionHandler;
import com.example.ktra45pss13.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
@Import(GlobalExceptionHandler.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @Test
    void getAllBooks_returnOkAndJsonList() throws Exception {
        when(bookService.getAllBooks()).thenReturn(List.of(
                new Book(1L, "Clean Code", "Robert C. Martin", "Programming", 5),
                new Book(2L, "Effective Java", "Joshua Bloch", "Programming", 3)
        ));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").value("Clean Code"));
    }

    @Test
    void getBookById_found_returnOkAndJsonObject() throws Exception {
        when(bookService.getBookById(1L))
                .thenReturn(new Book(1L, "Clean Code", "Robert C. Martin", "Programming", 5));

        mockMvc.perform(get("/api/books/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Clean Code"));
    }

    @Test
    void getBookById_notFound_returnNotFound() throws Exception {
        when(bookService.getBookById(1L)).thenThrow(new BookNotFoundException(1L));

        mockMvc.perform(get("/api/books/{id}", 1L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Book not found with id: 1"));
    }

    @Test
    void createBook_returnCreatedAndJsonObject() throws Exception {
        Book request = new Book(null, "Clean Code", "Robert C. Martin", "Programming", 5);
        Book response = new Book(1L, "Clean Code", "Robert C. Martin", "Programming", 5);
        when(bookService.createBook(request)).thenReturn(response);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Clean Code",
                                  "author": "Robert C. Martin",
                                  "category": "Programming",
                                  "quantity": 5
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Clean Code"));
    }
}
