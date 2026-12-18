package pe.intevex.library.application;

import org.springframework.stereotype.Service;
import pe.intevex.library.application.port.BookRepository;
import pe.intevex.library.domain.Book;
import pe.intevex.library.domain.exception.BookHasActiveLoansException;
import pe.intevex.library.domain.exception.BookNotFoundException;
import pe.intevex.library.domain.exception.DuplicateIsbnException;

import java.util.List;

@Service
public class BookService {
    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    public Book getByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException(isbn));

    }

    public Book create(String isbn, String title, String author, int copies) {
        if (bookRepository.existsByIsbn(isbn)) {
            throw new DuplicateIsbnException(isbn);
        }
        Book book = new Book(isbn, title, author, copies);
        bookRepository.save(book);
        return book;
    }

    public Book update(String isbn, String title, String author, int copies) {
        Book book = getByIsbn(isbn);
        book.changeDetails(title, author, copies);
        bookRepository.save(book);
        return book;
    }

    public void delete(String isbn) {
        Book book = getByIsbn(isbn);
        if (book.getBorrowedCopies() > 0) {
            throw new BookHasActiveLoansException(isbn,book.getBorrowedCopies());
        }

        bookRepository.deleteByIsbn(isbn);
    }

}
