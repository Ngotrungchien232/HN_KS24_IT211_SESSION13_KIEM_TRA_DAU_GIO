package ra.demo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ra.demo.exception.BookNotFound;
import ra.demo.model.entity.Book;
import ra.demo.repository.BookResporitory;
import ra.demo.service.impl.BookServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    BookResporitory bookResporitory;

    @InjectMocks
    BookServiceImpl bookService;

    @Test
    void getAllBooks_returnList() {
        Book b1 = Book.builder().id(1L).title("Sach 1").author("Tac gia 1").category("CNTT").quantity(5).build();
        Book b2 = Book.builder().id(2L).title("Sach 2").author("Tac gia 2").category("Toan").quantity(3).build();
        when(bookResporitory.findAll()).thenReturn(List.of(b1, b2));

        List<Book> result = bookService.getBooks();

        assertEquals(2, result.size());
    }

    @Test
    void getBookById_found() {
        Book book = Book.builder().id(1L).title("Sach 1").author("Tac gia 1").category("CNTT").quantity(5).build();
        when(bookResporitory.findById(1L)).thenReturn(Optional.of(book));

        Book result = bookService.getBookById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Sach 1", result.getTitle());
    }

    @Test
    void getBookById_notFound() {
        when(bookResporitory.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BookNotFound.class, () -> bookService.getBookById(99L));
    }
}
