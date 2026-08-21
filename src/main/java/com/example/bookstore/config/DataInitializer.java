package com.example.bookstore.config;

import com.example.bookstore.entity.*;
import com.example.bookstore.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;

@Configuration
public class DataInitializer {
	@Bean
	CommandLineRunner seed(CategoryRepository c, BookRepository b, UserRepository u, PasswordEncoder e) {
		return args -> {
			if (u.count() == 0) {
				User x = new User();
				x.setName("John Doe");
				x.setEmail("john@example.com");
				x.setPassword(e.encode("john123"));
				u.save(x);
			}
			if (c.count() == 0) {
				Category fiction = c.save(new Category("Fiction", "Stories and novels"));
				Category self = c.save(new Category("Self Help", "Personal growth"));
				Category business = c.save(new Category("Business", "Business and leadership"));
				b.save(new Book("The Alchemist", "Paulo Coelho", new BigDecimal("299"), 20, "/images/alchemist.svg",
						fiction, "A classic story about following your dreams."));
				b.save(new Book("Atomic Habits", "James Clear", new BigDecimal("450"), 15, "/images/atomic.svg", self,
						"Practical strategies for building good habits."));
				b.save(new Book("The 5 AM Club", "Robin Sharma", new BigDecimal("350"), 12, "/images/5am.svg", self,
						"Own your morning and elevate your life."));
				b.save(new Book("Rich Dad Poor Dad", "Robert Kiyosaki", new BigDecimal("399"), 10,
						"/images/richdad.svg", business, "A personal finance classic."));
			}
		};
	}
}
