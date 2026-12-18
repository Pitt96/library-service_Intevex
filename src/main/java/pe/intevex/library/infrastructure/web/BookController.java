package pe.intevex.library.infrastructure.web;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.intevex.library.application.BookService;
import pe.intevex.library.domain.Book;
import pe.intevex.library.infrastructure.web.dto.BookResponse;
import pe.intevex.library.infrastructure.web.dto.CreateBookRequest;
import pe.intevex.library.infrastructure.web.dto.UpdateBookRequest;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<BookResponse> findAll() {
        return bookService.findAll().stream().map(BookResponse::from).toList();
    }

    @GetMapping("/{isbn}")
    public BookResponse findByIsbn(@PathVariable String isbn) {
        return BookResponse.from(bookService.getByIsbn(isbn));
    }

    @PostMapping
    public ResponseEntity<BookResponse> create(@Valid @RequestBody CreateBookRequest request)
    {
        Book book = bookService.create(request.isbn(), request.title(), request.author(),
                request.copies());
        return ResponseEntity
                .created(URI.create("/books/" + book.getIsbn()))
                .body(BookResponse.from(book));

    }

    @PutMapping("/{isbn}")
    public BookResponse update(@PathVariable String isbn, @Valid @RequestBody
    UpdateBookRequest request) {
        return BookResponse.from(bookService.update(isbn, request.title(), request.author(),
                request.copies()));
    }

    @DeleteMapping("/{isbn}")
    public ResponseEntity<Void> delete(@PathVariable String isbn) {
        bookService.delete(isbn);
        return ResponseEntity.noContent().build();
    }
}
