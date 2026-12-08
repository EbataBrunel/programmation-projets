package com.group.save.services;

import com.group.save.dto.*;
import com.group.save.entity.Customer;
import com.group.save.entity.User;
import com.group.save.exception.BadRequestException;
import com.group.save.exception.ResourceNotFoundException;
import com.group.save.mapper.CustomerMapper;
import com.group.save.repository.CustomerRepository;
import com.group.save.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final CustomerMapper customerMapper;
    private final  FileStorageService fileStorageService;
    private final PasswordEncoder passwordEncoder;

    public CustomerServiceImpl(
            CustomerRepository customerRepository,
            UserRepository userRepository,
            CustomerMapper customerMapper, FileStorageService fileStorageService, PasswordEncoder passwordEncoder
    ) {
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.customerMapper = customerMapper;
        this.fileStorageService = fileStorageService;
        this.passwordEncoder = passwordEncoder;
    }

    // ============================================================
    // Création
    // ============================================================

    @Override
    @Transactional
    public CustomerResponseDto createCustomer(
            CustomerRequestDto dto,
            Long userId,
            MultipartFile photoFile
    ) throws IOException {

        validateCustomerRequest(dto);

        String phone = normalizePhone(dto.getPhone());

        /*
         * Vérification de l'unicité du numéro de téléphone.
         */
        if (customerRepository.existsByPhone(phone)) {
            throw new BadRequestException(
                    "Un client avec le même numéro de téléphone existe déjà."
            );
        }

        User user = findUserById(userId);

        /*
         * Normalisation des données avant sauvegarde.
         */
        normalizeCustomerData(dto);

        // Génération automatique du mot de passe
        String generatedPassword = generatePassword(
                dto.getFirstName(),
                dto.getDateBirth()
        );

        // Hachage BCrypt
        String hashedPassword = passwordEncoder.encode(generatedPassword);

        dto.setPassword(hashedPassword);
        /*
         * La gestion de photoFile dépend de la façon dont
         * les photos sont stockées dans votre application.
         *
         * Si le CustomerMapper gère déjà la photo, vous pouvez
         * conserver cette logique dans le mapper.
         */

        String fileName = fileStorageService.saveFile(photoFile);

        Customer customer = customerMapper.toEntity(dto, user, fileName);

        Customer savedCustomer = customerRepository.save(customer);

        return customerMapper.toDto(savedCustomer);
    }

    // ============================================================
    // Lecture
    // ============================================================

    @Override
    public List<CustomerResponseDto> getAllCustomers() {
        return customerRepository.findAllCustomersOrderByName()
                .stream()
                .map(customerMapper::toDto)
                .toList();
    }

    @Override
    public CustomerResponseDto getCustomerByPublicId(UUID publicId) {
        Customer customer = findCustomerByPublicId(publicId);

        return customerMapper.toDto(customer);
    }

    @Override
    public CustomerResponseDto getCustomerById(Long id) {
        Customer customer = findCustomerById(id);

        return customerMapper.toDto(customer);
    }

    @Override
    public List<CustomerResponseDto> getCustomerByAdvisor(Long advisorId) {
        return customerRepository.findByAdviseIdOrderByLastNameAscFirstNameAsc(advisorId)
                .stream()
                .map(customerMapper::toDto)
                .toList();

    }

    @Override
    public CustomerResponseDto getCustomerByPhone(String phone) {
        Customer customer = findCustomerByPhone(phone);
        return customerMapper.toDto(customer);
    }

    @Override
    public CustomerResponseDto connexion(LoginRequest request) {

        if (isBlank(request.getUsername()) || isBlank(request.getPassword())) {
            throw new BadRequestException(
                    "Le nom utilisateur et le mot de passe sont obligatoires."
            );
        }

        // Récupérer le client uniquement avec son téléphone
        Customer customer = findCustomerByPhone(request.getUsername());

        // Vérifier le mot de passe avec BCrypt
        if (!passwordEncoder.matches(
                request.getPassword(),
                customer.getPassword()
        )) {
            throw new BadRequestException(
                    "Nom utilisateur ou mot de passe incorrect."
            );
        }

        return customerMapper.toDto(customer);
    }

    @Override
    @Transactional
    public void resetPassword(UUID publicId) {

        System.out.println("Ok ok : "+publicId);
        Customer customer = findCustomerByPublicId(publicId);
        // Génération automatique du mot de passe
        String generatedPassword = generatePassword(
                customer.getFirstName(),
                customer.getDateBirth()
        );

        // Hachage BCrypt
        String hashedPassword = passwordEncoder.encode(generatedPassword);

        customer.setPassword(hashedPassword);

        customerRepository.save(customer);

    }

    @Override
    @Transactional
    public void updatePassword(UUID publicId, ChangePasswordRequest request) {
        Customer customer = findCustomerByPublicId(publicId);

        // Vérification de l'ancien mot de passe
        if (!passwordEncoder.matches(request.getOldPassword(), customer.getPassword())) {
            throw new BadRequestException("Ancien mot de passe incorrect");
        }

        // Vérification de la confirmation
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("Les mots de passe ne correspondent pas");
        }

        // Vérification qu'il est différent de l'ancien
        if (passwordEncoder.matches(request.getNewPassword(), customer.getPassword())) {
            throw new BadRequestException("Le nouveau mot de passe doit être différent de l'ancien");
        }

        customer.setPassword(passwordEncoder.encode(request.getNewPassword()));
        customerRepository.save(customer);
    }

    @Override
    public boolean existsPassword(PasswordRequestDto dto, UUID customerPublicId) {
        Customer customer = findCustomerByPublicId(customerPublicId);

        if (dto == null || dto.getPassword() == null || customer.getPassword() == null) {
            return false;
        }

        // Vérifier l'ancien mot de passe
        if (!passwordEncoder.matches(dto.getPassword(), customer.getPassword())) {
            return false;
        }

        return true;
    }

    @Override
    public List<GenderCountDto> countCustomersByGender() {
        return customerRepository.countCustomersByGender()
                .stream()
                .map(this::mapToGenderCountDto)
                .toList();
    }

    @Override
    @Transactional
    public CustomerResponseDto updateEnabled(UUID publicId) {
        Customer customer = findCustomerByPublicId(publicId);

        if (customer.getEnabled()){
            customer.setEnabled(false);
        } else {
            customer.setEnabled(true);
        }
        Customer customerSave = customerRepository.save(customer);
        return customerMapper.toDto(customerSave);
    }

    @Override
    @Transactional
    public CustomerResponseDto updateAdvise(CustomerAdviseDto dto, UUID publicId) {

        Customer customer = findCustomerByPublicId(publicId);

        User advise = findUserById(dto.getAdviseId());

        customer.setAdvise(advise);

        return customerMapper.toDto(customerRepository.save(customer));
    }

    // ============================================================
    // Modification
    // ============================================================

    @Override
    @Transactional
    public CustomerResponseDto updateCustomer(
            UUID publicId,
            CustomerRequestDto dto,
            Long userId,
            MultipartFile photoFile
    ) throws IOException {

        validateCustomerRequest(dto);

        /*
         * Récupération du client existant.
         */
        Customer customer = findCustomerByPublicId(publicId);

        String phone = normalizePhone(dto.getPhone());

        /*
         * Vérifie que le numéro appartient éventuellement
         * à un autre client, mais pas à celui qu'on est
         * actuellement en train de modifier.
         */
        if (customerRepository.existsByPhoneAndPublicIdNot(
                phone,
                publicId
        )) {
            throw new BadRequestException(
                    "Un client avec le même numéro de téléphone existe déjà."
            );
        }

        User user = findUserById(userId);

        /*
         * Normalisation des données.
         */
        normalizeCustomerData(dto);

        /*
         * Mise à jour du client existant.
         *
         * IMPORTANT :
         * On ne fait surtout pas :
         *
         * Customer customer = new Customer();
         *
         * car cela créerait un nouvel enregistrement.
         */
        customer.setLastName(dto.getLastName());
        customer.setFirstName(dto.getFirstName());
        customer.setDateBirth(dto.getDateBirth());
        customer.setPhone(phone);
        customer.setCountry(dto.getCountry());
        customer.setCity(dto.getCity());
        customer.setBorough(dto.getBorough());
        customer.setAddress(dto.getAddress());
        customer.setProfession(dto.getProfession());
        customer.setUser(user);

        /*
         * Mise à jour de la photo.
         *
         * Si la photo est déjà gérée dans le DTO :
         */
        if (photoFile != null && !photoFile.isEmpty()) {

            // Garder le nom de l'ancienne photo
            String oldPhoto = customer.getPhoto();

            // Sauvegarder d'abord la nouvelle photo
            String fileName = fileStorageService.saveFile(photoFile);

            // Mettre la nouvelle photo dans le customer
            customer.setPhoto(fileName);

            // Supprimer l'ancienne photo seulement après
            if (oldPhoto != null && !oldPhoto.isBlank()) {

                Path oldPath = Paths.get("uploads").resolve(oldPhoto);

                try {

                    Files.deleteIfExists(oldPath);

                    System.out.println(
                            "Ancienne photo supprimée : " + oldPath
                    );

                } catch (IOException e) {

                    System.err.println(
                            "Impossible de supprimer l'ancienne photo : "
                                    + oldPath
                    );

                    e.printStackTrace();
                }
            }
        }

        /*
         * Si photoFile doit réellement être utilisé pour stocker
         * un fichier, ajoutez ici votre logique de stockage.
         */

        Customer savedCustomer = customerRepository.save(customer);

        return customerMapper.toDto(savedCustomer);
    }

    // ============================================================
    // Suppression
    // ============================================================

    @Override
    @Transactional
    public void deleteCustomer(UUID publicId) {
        Customer customer = findCustomerByPublicId(publicId);

        customerRepository.delete(customer);
    }

    // ============================================================
    // Validation
    // ============================================================

    private void validateCustomerRequest(CustomerRequestDto dto) {

        if (dto == null) {
            throw new BadRequestException(
                    "Les données du client sont obligatoires."
            );
        }

        if (isBlank(dto.getLastName())) {
            throw new BadRequestException(
                    "Le nom est obligatoire."
            );
        }

        if (isBlank(dto.getFirstName())) {
            throw new BadRequestException(
                    "Le prénom est obligatoire."
            );
        }

        if (dto.getDateBirth() == null) {
            throw new BadRequestException(
                    "La date de naissance est obligatoire."
            );
        }

        if (isBlank(dto.getCountry())) {
            throw new BadRequestException(
                    "Le pays est obligatoire."
            );
        }

        if (isBlank(dto.getCity())) {
            throw new BadRequestException(
                    "La ville est obligatoire."
            );
        }

        if (isBlank(dto.getBorough())) {
            throw new BadRequestException(
                    "La zone est obligatoire."
            );
        }

        if (isBlank(dto.getAddress())) {
            throw new BadRequestException(
                    "L'adresse est obligatoire."
            );
        }

        if (isBlank(dto.getPhone())) {
            throw new BadRequestException(
                    "Le téléphone est obligatoire."
            );
        }

        if (isBlank(dto.getProfession())) {
            throw new BadRequestException(
                    "La profession est obligatoire."
            );
        }
    }

    // ============================================================
    // Recherche des entités
    // ============================================================

    private User findUserById(Long userId) {

        if (userId == null) {
            throw new BadRequestException(
                    "L'identifiant de l'utilisateur est obligatoire."
            );
        }

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Utilisateur introuvable."
                        )
                );
    }

    private Customer findCustomerById(Long id) {

        if (id == null) {
            throw new BadRequestException(
                    "L'identifiant du client est obligatoire."
            );
        }

        return customerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Client introuvable."
                        )
                );
    }

    private Customer findCustomerByPublicId(UUID publicId) {

        if (publicId == null) {
            throw new BadRequestException(
                    "L'identifiant public du client est obligatoire."
            );
        }

        return customerRepository.findByPublicId(publicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Client introuvable."
                        )
                );
    }

    private Customer findCustomerByPhone(String phone) {

        if (phone == null) {
            throw new BadRequestException(
                    "Le nom utilisateur est obligatoire."
            );
        }

        return customerRepository.findByPhone(phone)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Téléphone introuvable."
                        )
                );
    }

    // ============================================================
    // Normalisation
    // ============================================================

    private void normalizeCustomerData(CustomerRequestDto dto) {
        dto.setLastName(dto.getLastName().trim());
        dto.setFirstName(dto.getFirstName().trim());
        dto.setCountry(dto.getCountry().trim());
        dto.setCity(dto.getCity().trim());
        dto.setBorough(dto.getBorough().trim());
        dto.setAddress(dto.getAddress().trim());
        dto.setPhone(normalizePhone(dto.getPhone()));
        dto.setProfession(dto.getProfession().trim());
    }

    private String normalizePhone(String phone) {
        return phone == null
                ? null
                : phone.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    // ============================================================
    // Mapping
    // ============================================================

    private GenderCountDto mapToGenderCountDto(
            Object[] obj
    ) {
        return new GenderCountDto(
                obj[0].toString(),
                (Long) obj[1]
        );
    }

    private String generatePassword(String firstName, LocalDate dateBirth) {

        if (firstName == null || firstName.isBlank() || dateBirth == null) {
            throw new BadRequestException(
                    "Le prénom et la date de naissance sont obligatoires."
            );
        }

        // Récupérer uniquement le premier prénom
        String firstNamePart = firstName.trim().split("\\s+")[0];

        // Calculer l'âge réel
        int age = dateBirth.getYear();

        return firstNamePart + age;
    }
}