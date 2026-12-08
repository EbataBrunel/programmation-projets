
package com.group.save.services;

// Import des DTO utilisés pour les requêtes et les réponses.
import com.group.save.dto.ChangePasswordRequest;
import com.group.save.dto.CustomerResponseDto;
import com.group.save.dto.LoginRequest;
import com.group.save.dto.PasswordRequestDto;

// Import de l'entité Customer.
import com.group.save.entity.Customer;

// Import des exceptions métier pouvant être lancées par le service.
import com.group.save.exception.BadRequestException;
import com.group.save.exception.ResourceNotFoundException;

// Import du mapper et des repositories utilisés par le service.
import com.group.save.mapper.CustomerMapper;
import com.group.save.repository.CustomerRepository;
import com.group.save.repository.UserRepository;

// Imports de JUnit pour préparer et exécuter les tests.
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

// Imports de Mockito pour créer et injecter les objets simulés.
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

// Import de l'encodeur de mots de passe.
import org.springframework.security.crypto.password.PasswordEncoder;

// Import des classes utilitaires.
import java.util.Optional;
import java.util.UUID;

// Import des assertions JUnit et des méthodes Mockito.
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Active l'intégration de Mockito avec JUnit 5.
// Les mocks seront initialisés automatiquement avant chaque test.
@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    // Simule le repository des clients sans utiliser réellement la base de données.
    @Mock
    private CustomerRepository customerRepository;

    // Simule le repository des utilisateurs.
    @Mock
    private UserRepository userRepository;

    // Simule le mapper qui transforme une entité en DTO.
    @Mock
    private CustomerMapper customerMapper;

    // Simule le service responsable du stockage des fichiers.
    @Mock
    private FileStorageService fileStorageService;

    // Simule l'encodeur qui vérifie et encode les mots de passe.
    @Mock
    private PasswordEncoder passwordEncoder;

    // Crée le service à tester et lui injecte les mocks ci-dessus.
    @InjectMocks
    private CustomerServiceImpl customerService;

    // Objets réutilisés dans les différents tests.
    private Customer customer;
    private CustomerResponseDto responseDto;
    private UUID publicId;

    // Cette méthode s'exécute avant chaque test.
    // Elle prépare les objets simulés et un identifiant unique.
    @BeforeEach
    void setUp() {
        customer = mock(Customer.class);
        responseDto = mock(CustomerResponseDto.class);
        publicId = UUID.randomUUID();
    }

    // ==========================================
    // 1. Recherche d'un client par identifiant
    // ==========================================

    @Test
    void shouldReturnCustomerByPublicId() {
        // Arrange : simule la recherche d'un client existant.
        // Optional.of(customer) signifie qu'un client a été trouvé.
        when(customerRepository.findByPublicId(publicId))
                .thenReturn(Optional.of(customer));

        // Simule la conversion du client en DTO.
        when(customerMapper.toDto(customer))
                .thenReturn(responseDto);

        // Act : appelle la méthode réelle du service.
        CustomerResponseDto result =
                customerService.getCustomerByPublicId(publicId);

        // Assert : vérifie que le résultat n'est pas null.
        assertNotNull(result);

        // Vérifie que le résultat est exactement le DTO simulé.
        assertSame(responseDto, result);

        // Vérifie que le repository a recherché le client.
        verify(customerRepository).findByPublicId(publicId);

        // Vérifie que le mapper a converti le client en DTO.
        verify(customerMapper).toDto(customer);
    }

    @Test
    void shouldThrowExceptionWhenCustomerDoesNotExist() {
        // Simule une recherche qui ne trouve aucun client.
        when(customerRepository.findByPublicId(publicId))
                .thenReturn(Optional.empty());

        // Vérifie que le service lance ResourceNotFoundException.
        assertThrows(
                ResourceNotFoundException.class,
                () -> customerService.getCustomerByPublicId(publicId)
        );

        // Vérifie que le mapper n'est jamais appelé :
        // aucun client n'a été trouvé pour être converti.
        verify(customerMapper, never()).toDto(any());
    }

    @Test
    void shouldThrowExceptionWhenPublicIdIsNull() {
        // Un identifiant null doit déclencher une erreur métier.
        assertThrows(
                BadRequestException.class,
                () -> customerService.getCustomerByPublicId(null)
        );

        // Vérifie que le repository n'a reçu aucun appel.
        // L'identifiant aurait dû être rejeté avant la recherche.
        verifyNoInteractions(customerRepository);
    }

    // ==========================================
    // 2. Connexion du client
    // ==========================================

    @Test
    void shouldRejectLoginWhenUsernameIsBlank() {
        // Crée une requête de connexion simulée.
        LoginRequest request = mock(LoginRequest.class);

        // Configure le mock pour retourner un nom d'utilisateur vide.
        when(request.getUsername()).thenReturn(" ");

        // La connexion doit être rejetée avec une exception métier.
        assertThrows(
                BadRequestException.class,
                () -> customerService.connexion(request)
        );

        // Aucune recherche de client ne doit être faite.
        verifyNoInteractions(customerRepository);

        // L'encodeur ne doit pas non plus être appelé.
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void shouldRejectLoginWhenPasswordIsIncorrect() {
        // Crée la requête de connexion simulée.
        LoginRequest request = mock(LoginRequest.class);

        // Configure les identifiants transmis par l'utilisateur.
        when(request.getUsername()).thenReturn("0612345678");
        when(request.getPassword()).thenReturn("wrongPassword");

        // Simule la recherche d'un client par son numéro de téléphone.
        when(customerRepository.findByPhone("0612345678"))
                .thenReturn(Optional.of(customer));

        // Simule le mot de passe encodé enregistré sur le client.
        when(customer.getPassword()).thenReturn("hashedPassword");

        // Simule la comparaison : le mot de passe fourni est incorrect.
        when(passwordEncoder.matches(
                "wrongPassword", "hashedPassword"))
                .thenReturn(false);

        // La connexion doit échouer avec BadRequestException.
        assertThrows(
                BadRequestException.class,
                () -> customerService.connexion(request)
        );

        // Vérifie que le service a comparé le mot de passe fourni
        // avec le mot de passe encodé du client.
        verify(passwordEncoder).matches(
                "wrongPassword", "hashedPassword");

        // Le mapper ne doit pas être appelé après un échec de connexion.
        verify(customerMapper, never()).toDto(any());
    }

    @Test
    void shouldLoginWhenCredentialsAreCorrect() {
        // Crée une requête de connexion simulée.
        LoginRequest request = mock(LoginRequest.class);

        // Configure les identifiants corrects.
        when(request.getUsername()).thenReturn("0612345678");
        when(request.getPassword()).thenReturn("correctPassword");

        // Simule la recherche du client.
        when(customerRepository.findByPhone("0612345678"))
                .thenReturn(Optional.of(customer));

        // Simule le mot de passe encodé enregistré.
        when(customer.getPassword()).thenReturn("hashedPassword");

        // Indique que le mot de passe correspond au hash.
        when(passwordEncoder.matches(
                "correctPassword", "hashedPassword"))
                .thenReturn(true);

        // Simule la conversion du client en DTO.
        when(customerMapper.toDto(customer))
                .thenReturn(responseDto);

        // Act : exécute la connexion.
        CustomerResponseDto result =
                customerService.connexion(request);

        // Vérifie que le DTO attendu est retourné.
        assertSame(responseDto, result);

        // Vérifie que le mot de passe a été contrôlé.
        verify(passwordEncoder).matches(
                "correctPassword", "hashedPassword");

        // Vérifie que le mapper a été appelé.
        verify(customerMapper).toDto(customer);
    }

    // ==========================================
    // 3. Vérification d'un mot de passe
    // ==========================================

    @Test
    void shouldReturnTrueWhenPasswordExists() {
        // Crée une requête contenant le mot de passe à vérifier.
        PasswordRequestDto request = mock(PasswordRequestDto.class);

        // Simule la recherche du client par son identifiant public.
        when(customerRepository.findByPublicId(publicId))
                .thenReturn(Optional.of(customer));

        // Configure le mot de passe transmis.
        when(request.getPassword()).thenReturn("myPassword");

        // Configure le mot de passe encodé enregistré sur le client.
        when(customer.getPassword()).thenReturn("hashedPassword");

        // Simule une comparaison réussie du mot de passe.
        when(passwordEncoder.matches(
                "myPassword", "hashedPassword"))
                .thenReturn(true);

        // Act : demande au service de vérifier le mot de passe.
        boolean result =
                customerService.existsPassword(request, publicId);

        // Assert : le résultat attendu est true.
        assertTrue(result);
    }

    @Test
    void shouldReturnFalseWhenPasswordIsIncorrect() {
        // Crée une requête de vérification simulée.
        PasswordRequestDto request = mock(PasswordRequestDto.class);

        // Simule la recherche du client.
        when(customerRepository.findByPublicId(publicId))
                .thenReturn(Optional.of(customer));

        // Configure un mot de passe incorrect.
        when(request.getPassword()).thenReturn("wrongPassword");

        // Configure le hash stocké sur le client.
        when(customer.getPassword()).thenReturn("hashedPassword");

        // Simule l'échec de la comparaison des mots de passe.
        when(passwordEncoder.matches(
                "wrongPassword", "hashedPassword"))
                .thenReturn(false);

        // Exécute la vérification.
        boolean result =
                customerService.existsPassword(request, publicId);

        // Le service doit retourner false.
        assertFalse(result);
    }

    // ==========================================
    // 4. Modification du mot de passe
    // ==========================================

    @Test
    void shouldRejectPasswordChangeWhenOldPasswordIsIncorrect() {
        // Crée une requête de changement de mot de passe.
        ChangePasswordRequest request =
                mock(ChangePasswordRequest.class);

        // Simule la récupération du client.
        when(customerRepository.findByPublicId(publicId))
                .thenReturn(Optional.of(customer));

        // Configure un ancien mot de passe incorrect.
        when(request.getOldPassword()).thenReturn("wrongOldPassword");

        // Configure le hash du mot de passe actuellement enregistré.
        when(customer.getPassword()).thenReturn("hashedPassword");

        // Simule une comparaison incorrecte de l'ancien mot de passe.
        when(passwordEncoder.matches(
                "wrongOldPassword", "hashedPassword"))
                .thenReturn(false);

        // La modification doit échouer avec une exception métier.
        assertThrows(
                BadRequestException.class,
                () -> customerService.updatePassword(publicId, request)
        );

        // Aucun enregistrement ne doit être effectué après cet échec.
        verify(customerRepository, never()).save(any());
    }

    @Test
    void shouldRejectPasswordChangeWhenConfirmationDoesNotMatch() {
        // Crée une requête de changement de mot de passe.
        ChangePasswordRequest request =
                mock(ChangePasswordRequest.class);

        // Simule la récupération du client.
        when(customerRepository.findByPublicId(publicId))
                .thenReturn(Optional.of(customer));

        // Configure l'ancien mot de passe et le nouveau.
        when(request.getOldPassword()).thenReturn("oldPassword");
        when(request.getNewPassword()).thenReturn("newPassword");

        // La confirmation ne correspond pas au nouveau mot de passe.
        when(request.getConfirmPassword()).thenReturn("differentPassword");

        // Configure le hash du mot de passe actuel.
        when(customer.getPassword()).thenReturn("oldHash");

        // Simule la validation de l'ancien mot de passe.
        when(passwordEncoder.matches("oldPassword", "oldHash"))
                .thenReturn(true);

        // Le service doit rejeter la demande car les deux nouveaux
        // mots de passe ne correspondent pas.
        assertThrows(
                BadRequestException.class,
                () -> customerService.updatePassword(publicId, request)
        );

        // Vérifie qu'aucune sauvegarde n'a eu lieu.
        verify(customerRepository, never()).save(any());
    }

    @Test
    void shouldUpdatePasswordWhenAllChecksPass() {
        // Crée une requête valide de changement de mot de passe.
        ChangePasswordRequest request =
                mock(ChangePasswordRequest.class);

        // Simule la récupération du client existant.
        when(customerRepository.findByPublicId(publicId))
                .thenReturn(Optional.of(customer));

        // Configure l'ancien mot de passe et le nouveau.
        when(request.getOldPassword()).thenReturn("oldPassword");
        when(request.getNewPassword()).thenReturn("newPassword");
        when(request.getConfirmPassword()).thenReturn("newPassword");

        // Simule le hash de l'ancien mot de passe.
        when(customer.getPassword()).thenReturn("oldHash");

        // L'ancien mot de passe est valide.
        when(passwordEncoder.matches("oldPassword", "oldHash"))
                .thenReturn(true);

        // Le nouveau mot de passe est différent de l'ancien.
        when(passwordEncoder.matches("newPassword", "oldHash"))
                .thenReturn(false);

        // Simule l'encodage du nouveau mot de passe.
        when(passwordEncoder.encode("newPassword"))
                .thenReturn("newHash");

        // Exécute la modification du mot de passe.
        customerService.updatePassword(publicId, request);

        // Vérifie que le nouveau hash est affecté au client.
        verify(customer).setPassword("newHash");

        // Vérifie que le client modifié est enregistré.
        verify(customerRepository).save(customer);
    }

    // ==========================================
    // 5. Activation / désactivation du client
    // ==========================================

    @Test
    void shouldDisableCustomerWhenCurrentlyEnabled() {
        // Simule la récupération du client.
        when(customerRepository.findByPublicId(publicId))
                .thenReturn(Optional.of(customer));

        // Le client est actuellement activé.
        when(customer.getEnabled()).thenReturn(true);

        // Simule l'enregistrement du client modifié.
        when(customerRepository.save(customer))
                .thenReturn(customer);

        // Simule la conversion du client enregistré en DTO.
        when(customerMapper.toDto(customer))
                .thenReturn(responseDto);

        // Exécute la modification de l'état du client.
        CustomerResponseDto result =
                customerService.updateEnabled(publicId);

        // Vérifie que le DTO attendu est retourné.
        assertSame(responseDto, result);

        // L'état doit passer de true à false.
        verify(customer).setEnabled(false);

        // Vérifie que le client a été sauvegardé.
        verify(customerRepository).save(customer);
    }

    @Test
    void shouldEnableCustomerWhenCurrentlyDisabled() {
        // Simule la récupération du client.
        when(customerRepository.findByPublicId(publicId))
                .thenReturn(Optional.of(customer));

        // Le client est actuellement désactivé.
        when(customer.getEnabled()).thenReturn(false);

        // Simule la sauvegarde du client.
        when(customerRepository.save(customer))
                .thenReturn(customer);

        // Simule la conversion en DTO.
        when(customerMapper.toDto(customer))
                .thenReturn(responseDto);

        // Exécute la modification de l'état.
        customerService.updateEnabled(publicId);

        // L'état doit passer de false à true.
        verify(customer).setEnabled(true);

        // Vérifie que le client a été sauvegardé.
        verify(customerRepository).save(customer);
    }

    // ==========================================
    // 6. Suppression du client
    // ==========================================

    @Test
    void shouldDeleteCustomerWhenItExists() {
        // Simule la récupération du client existant.
        when(customerRepository.findByPublicId(publicId))
                .thenReturn(Optional.of(customer));

        // Exécute la suppression.
        customerService.deleteCustomer(publicId);

        // Vérifie que le repository reçoit l'ordre de supprimer le client.
        verify(customerRepository).delete(customer);
    }

    @Test
    void shouldNotDeleteCustomerWhenItDoesNotExist() {
        // Simule une recherche sans résultat.
        when(customerRepository.findByPublicId(publicId))
                .thenReturn(Optional.empty());

        // La suppression doit échouer si le client n'existe pas.
        assertThrows(
                ResourceNotFoundException.class,
                () -> customerService.deleteCustomer(publicId)
        );

        // Vérifie qu'aucune suppression n'a été effectuée.
        verify(customerRepository, never()).delete(any());
    }
}
