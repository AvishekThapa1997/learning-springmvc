package com.learning.model;

import java.util.List;

public record Book(int id, String name) {
	static public List<Book> dummyBooks() {
		return List.of(new Book(1, "Book-1"), new Book(2, "Book-2"));
	}
}
