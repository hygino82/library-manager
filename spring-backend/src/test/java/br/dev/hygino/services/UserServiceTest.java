package br.dev.hygino.services;

import br.dev.hygino.dto.RequestUserDto;
import br.dev.hygino.dto.ResponseMinUserDto;
import br.dev.hygino.factories.UserFactory;
import br.dev.hygino.mappers.UserMapper;
import br.dev.hygino.models.SchoolAttribute;
import br.dev.hygino.models.User;
import br.dev.hygino.repositories.UserRepository;
import br.dev.hygino.services.exceptions.UserAlreadyBorrowedBookException;
import br.dev.hygino.services.exceptions.UserNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public final class UserServiceTest {

    @InjectMocks
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @Spy
    private UserMapper userMapper = Mappers.getMapper(UserMapper.class);

    private RequestUserDto userInsert;
    private RequestUserDto updateUserRequest;
    private UUID nonExistingId, userIdWithoutLoan, dependentId;
    private User userWithLoans, userUpdated, userEntityWithoutLoans;
    private List<User> userList;
    private PageRequest pageRequest;

    @BeforeEach
    void setUp() {
        userInsert = UserFactory.createUserRequest();
        updateUserRequest = UserFactory.createUpdateUserRequest();

        userIdWithoutLoan = UUID.fromString("7feda9c2-4c7d-41e2-9547-a190ff68fc98");
        nonExistingId = UUID.fromString("328273d5-8683-4eff-86da-104118e75677");
        dependentId = UUID.fromString("35fb65bd-43f9-4794-8b8f-8e7c3e143c04");

        userWithLoans = UserFactory.createUserEntityWithBookLoan();
        userUpdated = UserFactory.createUpdatedUserEntity();
        userEntityWithoutLoans = UserFactory.createUserEntityWithoutBookLoan();
        userList = UserFactory.createUserList();

        pageRequest = PageRequest.of(0, 6);
    }

    @Test
    @DisplayName("Insert deve retornar um usuário sem livros emprestados quando os dados inseridos forem válidos")
    public void insertShouldReturnResponseUserDtoWhenValidDataWithoutLoans() {
        when(userRepository.save(any())).thenReturn(userEntityWithoutLoans);

        final var result = userService.insert(userInsert);

        assertNotNull(result);
        assertEquals(userIdWithoutLoan, result.id());
        assertFalse(result.hasLoan());
        assertEquals(0, result.loans().size());
    }

    @Test
    @DisplayName("FindUser deve retornar um ResponseUserDto quando o Id for válido")
    public void findUserShouldReturnResponseUserDtoWhenValidId() {
        when(userRepository.findById(userIdWithoutLoan)).thenReturn(Optional.of(userEntityWithoutLoans));

        final var result = userService.findUser(userIdWithoutLoan);

        assertNotNull(result);
        assertEquals(userIdWithoutLoan, result.id());
        assertEquals("Gorete Medeiros", result.name());
        assertFalse(result.hasLoan());
        assertEquals(SchoolAttribute.SETIMO.name(), result.schoolAttribute());
        assertEquals("goretinha@email.com", result.email());
        assertEquals("4712345678", result.phoneNumber());
    }

    @Test
    @DisplayName("FindUser deve lançar UserNotFoundException quando o Id for inválido")
    public void findUserShouldThrowUserNotFoundExceptionWhenInvalidId() {
        when(userRepository.findById(nonExistingId)).thenReturn(Optional.empty());

        final var result = assertThrows(UserNotFoundException.class, () -> userService.findUser(nonExistingId));

        assertEquals("Não existe usuário com o Id: " + nonExistingId, result.getMessage());
    }

    @Test
    @DisplayName("FindUsersByName deve retornar Page<User>")
    public void findUsersByNameShouldReturnPage() {
        when(userRepository.findUsersByName(null, pageRequest))
                .thenReturn(new PageImpl<>(userList, pageRequest, userList.size()));

        final Page<ResponseMinUserDto> result = userService.findUsersByName(null, pageRequest);

        assertNotNull(result);
        assertEquals(6, result.getTotalElements());
        assertEquals("Gorete Medeiros", result.getContent().getFirst().name(), "O nome do primeiro usuário deve ser 'Gorete Medeiros'.");
        assertEquals("Camila Luz", result.getContent().getLast().name(), "O nome do último usuário deve ser 'Camila Luz'.");
    }

    @Test
    @DisplayName("Update deve retornar os dados atualizados")
    public void updateShouldReturnUpdatedUserWhenValidDataAndId() {
        when(userRepository.getReferenceById(userIdWithoutLoan)).thenReturn(userEntityWithoutLoans);
        when(userRepository.save(any(User.class))).thenReturn(userUpdated);

        final var result = userService.updateUser(userIdWithoutLoan, updateUserRequest);

        assertNotNull(result);
        assertEquals(userIdWithoutLoan, result.id());
        assertEquals("Godofredo Silva", result.name());
        assertEquals("godofredo@email.com", result.email());
        assertEquals(SchoolAttribute.SEGUNDA.name(), result.schoolAttribute());
        assertEquals("4632320045", result.phoneNumber());
        assertFalse(result.hasLoan());
    }

    @Test
    @DisplayName("RemoveUser deve lançar UserAlreadyBorrowedBookException quando o usuário tiver empréstimos")
    public void removeUserShouldThrowUserHasBookLoanExceptionWhenDependentId() {
        when(userRepository.findById(dependentId)).thenReturn(Optional.of(userWithLoans));
        doThrow(DataIntegrityViolationException.class).when(userRepository).delete(userWithLoans);

        final var result = assertThrows(UserAlreadyBorrowedBookException.class, () -> userService.removeUser(dependentId));

        assertEquals("Não é possível excluir o usuário, pois ele está associado a empréstimos.", result.getMessage());
    }

    @Test
    @DisplayName("RemoveUser não deve lançar exceção quando o usuário não tiver empréstimos")
    public void removeUserShouldDoNotThrowUserHasBookLoanExceptionWhenUserHasNoLoans() {
        when(userRepository.findById(userIdWithoutLoan)).thenReturn(Optional.of(userEntityWithoutLoans));

        assertDoesNotThrow(() -> userService.removeUser(userIdWithoutLoan));
        verify(userRepository).delete(userEntityWithoutLoans);
    }
}