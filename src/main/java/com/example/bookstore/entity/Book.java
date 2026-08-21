package com.example.bookstore.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name = "books")
public class Book {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@NotBlank
	private String title;
	@NotBlank
	private String author;
	@DecimalMin("0.0")
	private BigDecimal price;
	@Min(0)
	private int stock;
	private String imageUrl;
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "category_id")
	private Category category;
	@Column(length = 1000)
	private String description;

	public Book() {
	}

	public Book(String t, String a, BigDecimal p, int s, String img, Category c, String d) {
		title = t;
		author = a;
		price = p;
		stock = s;
		imageUrl = img;
		category = c;
		description = d;
	}

	public Long getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String v) {
		title = v;
	}

	public String getAuthor() {
		return author;
	}

	public void setAuthor(String v) {
		author = v;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal v) {
		price = v;
	}

	public int getStock() {
		return stock;
	}

	public void setStock(int v) {
		stock = v;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String v) {
		imageUrl = v;
	}

	public Category getCategory() {
		return category;
	}

	public void setCategory(Category v) {
		category = v;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String v) {
		description = v;
	}
}
