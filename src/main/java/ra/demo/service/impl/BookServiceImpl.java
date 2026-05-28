package ra.demo.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ra.demo.exception.BookNotFound;
import ra.demo.model.dto.request.BookDTO;
import ra.demo.model.entity.Book;
import ra.demo.repository.BookResporitory;
import ra.demo.service.BookService;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {
    private final BookResporitory bookResporitory;

    @Override
    public List<Book> getBooks() {
        log.debug("Nhan request lay danh sach sach");
        List<Book> books = bookResporitory.findAll();
        log.info("Lay danh sach sach thanh cong, so luong: {}", books.size());
        return books;
    }

    @Override
    public Book getBookById(Long id) {
        log.debug("Nhan request lay sach voi id: {}", id);
        try {
            Book book = bookResporitory.findById(id)
                    .orElseThrow(() -> new BookNotFound("Khong ton tai sach co ma " + id));
            log.info("Lay sach thanh cong, id: {}", id);
            return book;
        } catch (BookNotFound e) {
            log.error("Khong tim thay sach voi id: {}, loi: {}", id, e.getMessage());
            throw e;
        }
    }

    @Override
    public Book insertBook(BookDTO bookDTO) {
        log.debug("Nhan request them sach: title={}, author={}", bookDTO.getTitle(), bookDTO.getAuthor());
        Book book = Book.builder()
                .title(bookDTO.getTitle())
                .author(bookDTO.getAuthor())
                .category(bookDTO.getCategory())
                .quantity(bookDTO.getQuantity())
                .build();
        Book saved = bookResporitory.save(book);
        log.info("Them moi sach thanh cong, id: {}", saved.getId());
        return saved;
    }

    @Override
    public Book updateBook(Long id, BookDTO bookDTO) {
        bookResporitory.findById(id).orElseThrow(() -> new BookNotFound("Khong ton tai sach co ma " + id));
        Book book = Book.builder()
                .id(id)
                .title(bookDTO.getTitle())
                .author(bookDTO.getAuthor())
                .category(bookDTO.getCategory())
                .quantity(bookDTO.getQuantity())
                .build();
        return bookResporitory.save(book);
    }

    @Override
    public boolean deleteBook(Long id) {
        bookResporitory.findById(id).orElseThrow(() -> new BookNotFound("Khong ton tai sach co ma " + id));
        bookResporitory.deleteById(id);
        return true;
    }

    @Override
    public Book updatePartialBook(Long id, BookDTO bookDTO) {
        Book book = bookResporitory.findById(id).orElseThrow(() -> new BookNotFound("Khong ton tai sach co ma " + id));
        if (bookDTO.getTitle() != null && !bookDTO.getTitle().isBlank()) {
            book.setTitle(bookDTO.getTitle());
        }
        if (bookDTO.getAuthor() != null && !bookDTO.getAuthor().isBlank()) {
            book.setAuthor(bookDTO.getAuthor());
        }
        if (bookDTO.getCategory() != null && !bookDTO.getCategory().isBlank()) {
            book.setCategory(bookDTO.getCategory());
        }
        if (bookDTO.getQuantity() != null && bookDTO.getQuantity() >= 0) {
            book.setQuantity(bookDTO.getQuantity());
        }
        return bookResporitory.save(book);
    }
}
