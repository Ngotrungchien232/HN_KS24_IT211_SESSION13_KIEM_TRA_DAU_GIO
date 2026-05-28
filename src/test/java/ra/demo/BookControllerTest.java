package ra.demo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ra.demo.advice.BookControllerAdvice;
import ra.demo.controller.BookController;
import ra.demo.exception.BookNotFound;
import ra.demo.model.entity.Book;
import ra.demo.service.BookService;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class BookControllerTest {

    MockMvc mockMvc;

    @Mock
    BookService bookService;

    @InjectMocks
    BookController bookController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(bookController)
                .setControllerAdvice(new BookControllerAdvice())
                .build();
    }

    @Test
    void getBooks_returnOkAndList() throws Exception {
        Book b1 = Book.builder().id(1L).title("Sach 1").author("Tac gia 1").category("CNTT").quantity(5).build();
        Book b2 = Book.builder().id(2L).title("Sach 2").author("Tac gia 2").category("Toan").quantity(3).build();
        when(bookService.getBooks()).thenReturn(List.of(b1, b2));

        mockMvc.perform(get("/api/v1/books").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    @Test
    void getBookById_found_returnOk() throws Exception {
        Book book = Book.builder().id(1L).title("Sach 1").author("Tac gia 1").category("CNTT").quantity(5).build();
        when(bookService.getBookById(1L)).thenReturn(book);

        mockMvc.perform(get("/api/v1/books/1").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.title").value("Sach 1"));
    }

    @Test
    void getBookById_notFound_return404() throws Exception {
        when(bookService.getBookById(99L)).thenThrow(new BookNotFound("Khong tim thay sach id 99"));

        mockMvc.perform(get("/api/v1/books/99").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}
