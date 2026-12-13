package br.dev.hygino.services;

import br.dev.hygino.dto.BookLoanReportDto;
import br.dev.hygino.dto.RequestLoanDto;
import br.dev.hygino.dto.ResponseBookLoanDto;
import br.dev.hygino.factories.BookFactory;
import br.dev.hygino.factories.BookLoanFactory;
import br.dev.hygino.factories.UserFactory;
import br.dev.hygino.models.Book;
import br.dev.hygino.models.BookLoan;
import br.dev.hygino.models.BookStatus;
import br.dev.hygino.models.User;
import br.dev.hygino.repositories.BookLoanRepository;
import br.dev.hygino.repositories.BookRepository;
import br.dev.hygino.repositories.UserRepository;
import br.dev.hygino.services.exceptions.BookAlreadyLoanedException;
import br.dev.hygino.services.exceptions.BookNotFoundException;
import br.dev.hygino.services.exceptions.UserAlreadyBorrowedBookException;
import br.dev.hygino.services.exceptions.UserNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookLoanServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BookLoanRepository bookLoanRepository;

    @InjectMocks
    private BookLoanService bookLoanService;

    private Book bookEntityAvailable, bookEntityInUse;
    private User userEntityWithoutBookLoan, userEntityWithBookLoan;
    private UUID bookInUseId, bookAvailableId, bookNotExistingId;
    private UUID userAsLoanId, userWithoutLoanId, userNotExistingId;

    @BeforeEach
    void setUp() {
        bookEntityAvailable = BookFactory.createBookEntityAvailable();
        bookEntityInUse = BookFactory.createBookEntityInUse();
        userEntityWithoutBookLoan = UserFactory.createUserEntityWithoutBookLoan();
        userEntityWithBookLoan = UserFactory.createUserEntityWithBookLoan();

        bookInUseId = BookFactory.activeLoanId;
        bookAvailableId = BookFactory.inactiveLoanId;
        bookNotExistingId = UUID.fromString("778b5175-20ee-4fe0-845c-dfc1a63fa53c");

        userAsLoanId = userEntityWithBookLoan.getId();
        userWithoutLoanId = userEntityWithoutBookLoan.getId();
        userNotExistingId = UUID.fromString("68daa45d-b025-484f-86a3-f45de0f73f82");
    }

    @Test
    @DisplayName("Deve retornar um empréstimo quando o usuário não tiver livros emprestados e o livro estiver disponível")
    void whenUserHasNoLoanAndTheBookIsAvailableReturnLoan() {
        when(userRepository.findById(userWithoutLoanId)).thenReturn(Optional.of(userEntityWithoutBookLoan));
        when(bookRepository.findById(bookAvailableId)).thenReturn(Optional.of(bookEntityAvailable));
        when(bookLoanRepository.save(any())).thenReturn(new BookLoan(userEntityWithBookLoan, bookEntityAvailable));

        final ResponseBookLoanDto res = bookLoanService.insertUsingIds(new RequestLoanDto(userWithoutLoanId, bookAvailableId));

        Assertions.assertNotNull(res);
        Assertions.assertEquals(BookFactory.activeLoanId, res.bookId());
        Assertions.assertEquals(UserFactory.userEntityWithoutLoanId, res.userId());
        Assertions.assertTrue(res.userHasLoan());
        Assertions.assertEquals(BookStatus.IN_USE, res.bookStatus());
    }

    @Test
    @DisplayName("Deve lançar UserNotFoundException quando o id do usuário não existir")
    void shouldThrowExceptionWhenInvalidUserId() {
        when(userRepository.findById(userNotExistingId)).thenReturn(Optional.empty());

        final UserNotFoundException res = Assertions.assertThrows(UserNotFoundException.class,
                () -> bookLoanService.insertUsingIds(new RequestLoanDto(userNotExistingId, bookAvailableId)));
        Assertions.assertEquals("Usuário não encontrado!", res.getMessage());
    }

    @Test
    @DisplayName("Deve lançar BookNotFoundException quando o id do livro não existir")
    void shouldThrowExceptionWhenInvalidBookId() {
        when(userRepository.findById(userWithoutLoanId)).thenReturn(Optional.of(userEntityWithoutBookLoan));
        when(bookRepository.findById(bookNotExistingId)).thenReturn(Optional.empty());

        final BookNotFoundException res = Assertions.assertThrows(BookNotFoundException.class,
                () -> bookLoanService.insertUsingIds(new RequestLoanDto(userWithoutLoanId, bookNotExistingId)));
        Assertions.assertEquals("Livro não encontrado!", res.getMessage());
    }

    @Test
    @DisplayName("Deve lançar UserAlreadyBorrowedBookException quando o usuário tiver livro emprestado")
    void shouldThrowExceptionWhenUserHasLoan() {
        when(userRepository.findById(userAsLoanId)).thenReturn(Optional.of(userEntityWithBookLoan));

        final UserAlreadyBorrowedBookException res = Assertions.assertThrows(UserAlreadyBorrowedBookException.class,
                () -> bookLoanService.insertUsingIds(new RequestLoanDto(userAsLoanId, bookAvailableId)));
        Assertions.assertEquals("O usuário já possui um empréstimo ativo!", res.getMessage());
    }

    @Test
    @DisplayName("Deve lançar BookAlreadyLoanedException quando o livro estiver emprestado")
    void shouldThrowBookAlreadyLoanedExceptionWhenBookInUse() {
        when(userRepository.findById(userWithoutLoanId)).thenReturn(Optional.of(userEntityWithoutBookLoan));
        when(bookRepository.findById(bookInUseId)).thenReturn(Optional.of(bookEntityInUse));

        final BookAlreadyLoanedException res = Assertions.assertThrows(BookAlreadyLoanedException.class,
                () -> bookLoanService.insertUsingIds(new RequestLoanDto(userWithoutLoanId, bookInUseId)));
        Assertions.assertEquals("O livro não está disponível para empréstimo!", res.getMessage());
    }

    @Test
    @DisplayName("O método findAll deve retornar uma página")
    void findAllShouldReturnPage() {
        final PageRequest pageable = PageRequest.of(0, 2);
        when(bookLoanRepository.findAll(pageable)).thenReturn(BookLoanFactory.createBookLoanPage());

        final Page<BookLoanReportDto> res = bookLoanService.findAllLoans(pageable);

        Assertions.assertNotNull(res);
        Assertions.assertEquals(2, res.getContent().size());
        Assertions.assertEquals("O Guarani", res.getContent().get(0).bookTitle());
        Assertions.assertEquals("Iracema", res.getContent().get(1).bookTitle());
        Assertions.assertEquals("Juvenal Mendes", res.getContent().get(0).userName());
        Assertions.assertEquals("Gorete Medeiros", res.getContent().get(1).userName());
    }

    @Test
    @DisplayName("Deve lançar exceção quando Id do livro for inválido")
    void returnBookShouldThrowExceptionWhenInvalidBookId() {
        when(bookRepository.findById(bookNotExistingId)).thenReturn(Optional.empty());

        final var res = Assertions.assertThrows(IllegalArgumentException.class,
                () -> bookLoanService.returnBook(bookNotExistingId));
        Assertions.assertEquals("Livro não encontrado!", res.getMessage());
    }

    @Test
    @DisplayName("Ao devolver um livro, deve desmarcar o empréstimo e deixar o usuário sem empréstimo ativo")
    void returnBookShouldUpdateStatusAndClearUserLoan() {
        Book book = BookFactory.createBookEntityInUse();
        User user = UserFactory.createUserEntityWithBookLoan();

        BookLoan activeLoan = BookLoanFactory.createBookLoanActive();
        activeLoan.setBook(book);
        activeLoan.setUser(user);

        BookLoan inactiveLoan = BookLoanFactory.createBookLoanInactive();
        inactiveLoan.setBook(book);
        inactiveLoan.setUser(user);

        when(bookRepository.findById(bookInUseId)).thenReturn(Optional.of(book));
        when(bookLoanRepository.findLoanByBook(book)).thenReturn(Optional.of(activeLoan));
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(bookLoanRepository.save(any(BookLoan.class))).thenReturn(inactiveLoan);

        ResponseBookLoanDto res = bookLoanService.returnBook(bookInUseId);

        Assertions.assertNotNull(res);
        Assertions.assertEquals("Iracema", res.bookTitle());
        Assertions.assertEquals(BookStatus.AVAILABLE, res.bookStatus());
        Assertions.assertFalse(res.userHasLoan());
        Assertions.assertFalse(res.hasActiveLoan());
    }

    @Test
    @DisplayName("Deve lançar exceção quando o livro não for cadastrado")
    void renewBookShouldThrowExceptionWhenInvalidId() {
        when(bookRepository.findById(bookNotExistingId)).thenReturn(Optional.empty());

        final var res = Assertions.assertThrows(IllegalArgumentException.class,
                () -> bookLoanService.renewBook(bookNotExistingId));
        Assertions.assertEquals("Livro não encontrado!", res.getMessage());
    }

    @Test
    @DisplayName("Deve lançar exceção quando o livro não tiver empréstimo")
    void returnBookShouldThrowExceptionWhenBookDoesNotHaveLoan() {
        when(bookRepository.findById(bookAvailableId)).thenReturn(Optional.of(bookEntityAvailable));

        final var res = Assertions.assertThrows(IllegalArgumentException.class,
                () -> bookLoanService.returnBook(bookAvailableId));
        Assertions.assertEquals("Livro não está emprestado!", res.getMessage());
    }

    @Test
    @DisplayName("Deve renovar o empréstimo com sucesso quando o livro estiver emprestado")
    void renewBookShouldExtendLoanWhenBookIsInUse() {
        Book book = BookFactory.createBookEntityInUse();
        User user = UserFactory.createUserEntityWithBookLoan();

        BookLoan activeLoan = BookLoanFactory.createBookLoanActive();
        activeLoan.setBook(book);
        activeLoan.setUser(user);

        var bookInUseId = UUID.fromString("67c07b66-b6c0-4b12-94d6-bb53fed078d9");

        when(bookRepository.findById(bookInUseId)).thenReturn(Optional.of(book));
        when(bookLoanRepository.findLoanByBook(book)).thenReturn(Optional.of(activeLoan));
        when(bookLoanRepository.save(any(BookLoan.class))).thenAnswer(inv -> inv.getArgument(0));

        ResponseBookLoanDto res = bookLoanService.renewBook(bookInUseId);

        Assertions.assertNotNull(res);
        Assertions.assertEquals(bookInUseId, res.bookId());
        Assertions.assertEquals("Iracema", res.bookTitle());
        Assertions.assertEquals(BookStatus.IN_USE, res.bookStatus());
        Assertions.assertTrue(res.userHasLoan());
        Assertions.assertTrue(res.hasActiveLoan());
    }

    @Test
    @DisplayName("Deve lançar exceção ao tentar renovar um livro que não está emprestado")
    void renewBookShouldThrowExceptionWhenBookDoesNotHaveLoan() {
        when(bookRepository.findById(bookAvailableId)).thenReturn(Optional.of(bookEntityAvailable));

        final var res = Assertions.assertThrows(IllegalArgumentException.class,
                () -> bookLoanService.renewBook(bookAvailableId));
        Assertions.assertEquals("Nenhum empréstimo ativo encontrado para o livro!", res.getMessage());
    }
}