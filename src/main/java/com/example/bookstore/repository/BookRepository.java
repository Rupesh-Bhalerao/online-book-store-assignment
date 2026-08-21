package com.example.bookstore.repository;

import com.example.bookstore.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface BookRepository extends JpaRepository<Book, Long> {
	List<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(String t, String a);

	List<Book> findByCategoryId(Long id);
}
