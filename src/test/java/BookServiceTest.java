import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.example.libraryManagementSystem.Service.BookService;
import com.example.libraryManagementSystem.Repository.BookRepository;
import com.example.libraryManagementSystem.Model.Book;
import com.example.libraryManagementSystem.ExceptionHandling.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException; // for unique/not-null simulation
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.example.libraryManagementSystem.Model.Book;

public class BookServiceTest {

    private BookRepository mockBookRepository;   // manual mock 
    private BookService bookService;             // class under test

    @BeforeEach
    void setUp() {
        
        mockBookRepository = mock(BookRepository.class);
        bookService = new BookService(mockBookRepository);
    }

//------------------------ADD BOOK-------------------------------


@Test
void testAddBook_happyPath() {
    Book book = new Book();
    book.setId(1);
    book.setTitle("Clean Code");
    book.setAuthor("Robert C. Martin");
    book.setPublicationYear(2008);
    book.setIsbn("9780132350884");

    when(mockBookRepository.save(any(Book.class))).thenReturn(book);

    Book result = bookService.addBook(book);

    assertNotNull(result);
    assertEquals("Clean Code", result.getTitle());
    assertEquals("Robert C. Martin", result.getAuthor());
    assertEquals(2008, result.getPublicationYear());
    assertEquals("9780132350884", result.getIsbn());
}

@Test
void testAddBook_generatedIdReturned() {
    Book toSave = new Book();
    toSave.setTitle("DDD");
    toSave.setAuthor("Eric Evans");
    toSave.setPublicationYear(2003);
    toSave.setIsbn("9780321125217");

    Book saved = new Book();
    saved.setId(42); 
    saved.setTitle(toSave.getTitle());
    saved.setAuthor(toSave.getAuthor());
    saved.setPublicationYear(toSave.getPublicationYear());
    saved.setIsbn(toSave.getIsbn());

    when(mockBookRepository.save(any(Book.class))).thenReturn(saved);

    Book result = bookService.addBook(toSave);

    assertNotNull(result.getId());
    assertEquals(42, result.getId());
}

@Test
void testAddBook_nullBook_throws() {
    when(mockBookRepository.save(null)).thenThrow(new NullPointerException("book is null"));

    assertThrows(NullPointerException.class, () -> bookService.addBook(null));
}

//hello
@Test
void testAddBook_missingTitle_throwsDataIntegrity() {
    Book bad = new Book();
    bad.setAuthor("Someone");
    bad.setPublicationYear(2024);
    bad.setIsbn("1111111111111");
    
    when(mockBookRepository.save(bad))
        .thenThrow(new DataIntegrityViolationException("title cannot be null"));

    assertThrows(DataIntegrityViolationException.class, () -> bookService.addBook(bad));
}

@Test
void testAddBook_repositoryFailure_bubblesUp() {
    Book book = new Book();
    book.setTitle("Any");
    book.setAuthor("Any");
    book.setPublicationYear(2020);
    book.setIsbn("0000000000000");

    when(mockBookRepository.save(any(Book.class)))
        .thenThrow(new RuntimeException("DB down"));

    RuntimeException ex = assertThrows(RuntimeException.class, () -> bookService.addBook(book));
    assertTrue(ex.getMessage().contains("DB down"));
}


//------------------------DELETE BOOK-------------------------------


@Test
void deleteBookById_existing_doesNotThrow() {
    when(mockBookRepository.findById(7)).thenReturn(Optional.of(new Book()));
    assertDoesNotThrow(() -> bookService.deleteBookById(7));
}

@Test
void deleteBookById_missing_throwsNotFound() {
    when(mockBookRepository.findById(77)).thenReturn(Optional.empty());
    assertThrows(NotFoundException.class, () -> bookService.deleteBookById(77));
}

@Test
void deleteBookById_nullId_throwsNPE() {
    when(mockBookRepository.findById(null)).thenThrow(new NullPointerException("id is null"));
    assertThrows(NullPointerException.class, () -> bookService.deleteBookById(null));
}

@Test
void deleteBookById_repoFindFails_throwsRuntime() {
    when(mockBookRepository.findById(10)).thenThrow(new RuntimeException("DB offline"));
    RuntimeException ex = assertThrows(RuntimeException.class, () -> bookService.deleteBookById(10));
    assertTrue(ex.getMessage().contains("DB offline"));
}

@Test
void deleteBookById_deleteFails_throwsRuntime() {
    when(mockBookRepository.findById(5)).thenReturn(Optional.of(new Book()));
    doThrow(new RuntimeException("delete failed")).when(mockBookRepository).deleteById(5);
    RuntimeException ex = assertThrows(RuntimeException.class, () -> bookService.deleteBookById(5));
    assertTrue(ex.getMessage().contains("delete failed"));
}

//------------------------ GET BOOK BY  ID-------------------------------

@Test
void getById_found_returnsOptionalWithBook() {
    Book book = new Book();
    book.setId(10);
    book.setTitle("The Hobbit");
    book.setAuthor("J.R.R. Tolkien");
    book.setPublicationYear(1937);
    book.setIsbn("9780547928227");

    when(mockBookRepository.findById(10)).thenReturn(Optional.of(book));

    Optional<Book> result = bookService.getById(10);

    assertTrue(result.isPresent());
    assertEquals("The Hobbit", result.get().getTitle());
    assertEquals("J.R.R. Tolkien", result.get().getAuthor());
    assertEquals(1937, result.get().getPublicationYear());
    assertEquals("9780547928227", result.get().getIsbn());
}

@Test
void getById_missing_throwsNotFound() {
    when(mockBookRepository.findById(99)).thenReturn(Optional.empty());

    assertThrows(NotFoundException.class, () -> bookService.getById(99));
}

@Test
void getById_nullId_throwsNPE() {
    when(mockBookRepository.findById(null))
            .thenThrow(new NullPointerException("id is null"));

    assertThrows(NullPointerException.class, () -> bookService.getById(null));
}

@Test
void getById_negativeId_treatedAsNotFound() {
    when(mockBookRepository.findById(-5)).thenReturn(Optional.empty());

    assertThrows(NotFoundException.class, () -> bookService.getById(-5));
}

@Test
void getById_repoThrows_bubblesUp() {
    when(mockBookRepository.findById(7))
            .thenThrow(new RuntimeException("DB offline"));

    RuntimeException ex = assertThrows(RuntimeException.class, () -> bookService.getById(7));
    assertTrue(ex.getMessage().contains("DB offline"));
}
}