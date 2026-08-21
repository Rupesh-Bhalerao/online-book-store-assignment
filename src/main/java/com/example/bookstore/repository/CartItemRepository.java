package com.example.bookstore.repository;

import com.example.bookstore.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
	List<CartItem> findByUserId(Long id);

	Optional<CartItem> findByUserIdAndBookId(Long u, Long b);

	void deleteByUserId(Long id);
}
