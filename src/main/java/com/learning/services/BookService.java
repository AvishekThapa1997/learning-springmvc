package com.learning.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.learning.model.Book;

@Service
public class BookService {

	public List<Book> getBooks() {
		return Book.dummyBooks();
	}

}
