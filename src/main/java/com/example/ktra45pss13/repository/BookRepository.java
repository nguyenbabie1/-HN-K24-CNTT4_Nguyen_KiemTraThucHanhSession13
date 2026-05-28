package com.example.ktra45pss13.repository;

import com.example.ktra45pss13.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {
}
