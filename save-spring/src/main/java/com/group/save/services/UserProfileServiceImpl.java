package com.group.save.services;

import com.group.save.dto.GenderCountDto;
import com.group.save.dto.UserProfileReasonRemovalDto;
import com.group.save.dto.UserProfileRequestDto;
import com.group.save.dto.UserProfileResponseDto;
import com.group.save.entity.User;
import com.group.save.entity.UserProfile;
import com.group.save.enums.Reason;
import com.group.save.exception.BadRequestException;
import com.group.save.exception.ResourceNotFoundException;
import com.group.save.mapper.UserProfileMapper;
import com.group.save.repository.UserProfileRepository;
import com.group.save.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class UserProfileServiceImpl implements UserProfileService {

    private final UserProfileRepository userProfileRepository;
    private final UserRepository userRepository;
    private final UserProfileMapper profileMapper;
    private final FileStorageService fileStorageService;

    public UserProfileServiceImpl(
            UserProfileRepository userProfileRepository,
            UserRepository userRepository,
            UserProfileMapper profileMapper,
            FileStorageService fileStorageService
    ) {
        this.userProfileRepository = userProfileRepository;
        this.userRepository = userRepository;
        this.profileMapper = profileMapper;
        this.fileStorageService = fileStorageService;
    }

    // ============================================================
    // Création
    // ============================================================

    @Override
    @Transactional
    public UserProfileResponseDto createProfile(
            UserProfileRequestDto dto,
            MultipartFile photoFile
    ) throws IOException {

        validateProfileRequest(dto);

        User user = findUserById(dto.getUserId());

        /*
         * La photo est obligatoire uniquement si votre règle métier
         * l'impose. Ici, on permet la création sans photo.
         */
        String fileName = null;

        if (photoFile != null && !photoFile.isEmpty()) {
            fileName = fileStorageService.saveFile(photoFile);
        }

        UserProfile profile = profileMapper.toEntity(
                dto,
                user,
                fileName
        );

        UserProfile savedProfile =
                userProfileRepository.save(profile);

        return profileMapper.toDto(savedProfile);
    }

    // ============================================================
    // Lecture
    // ============================================================

    @Override
    public List<UserProfileResponseDto> getAllProfiles() {
        return userProfileRepository.findAll()
                .stream()
                .map(profileMapper::toDto)
                .toList();
    }

    @Override
    public UserProfileResponseDto getProfileByPublicId(
            UUID publicId
    ) {
        UserProfile profile = findProfileByPublicId(publicId);

        return profileMapper.toDto(profile);
    }

    @Override
    public UserProfileResponseDto getProfileByUser(
            UUID userPublicId
    ) {
        User user = findUserByPublicId(userPublicId);

        UserProfile profile = userProfileRepository.findByUser(user);

        if (profile == null) {
            throw new ResourceNotFoundException(
                    "Profil introuvable pour cet utilisateur."
            );
        }

        return profileMapper.toDto(profile);
    }

    @Override
    public List<UserProfileResponseDto> getTodayRegistrations() {
        return userProfileRepository
                .findByRegistrationDate(LocalDate.now())
                .stream()
                .map(profileMapper::toDto)
                .toList();
    }

    // ============================================================
    // Statistiques
    // ============================================================

    @Override
    public List<GenderCountDto> countProfilesByGender() {
        return userProfileRepository.countProfilesByGender()
                .stream()
                .map(this::mapToGenderCountDto)
                .toList();
    }

    @Override
    public List<UserProfileResponseDto> getProfilesByReasonRemovalNot() {
        return userProfileRepository
                .findByReasonRemovalNot(
                        Reason.JE_SUIS_INTERESSE
                )
                .stream()
                .map(profileMapper::toDto)
                .toList();
    }

    // ============================================================
    // Modification du motif de suppression
    // ============================================================

    @Override
    @Transactional
    public UserProfileResponseDto updateReasonRemoval(
            UUID publicId,
            UserProfileReasonRemovalDto dto
    ) {
        if (dto == null) {
            throw new BadRequestException(
                    "Les données sont obligatoires."
            );
        }

        if (dto.getReasonRemoval() == null) {
            throw new BadRequestException(
                    "Le motif est obligatoire."
            );
        }

        UserProfile profile = findProfileByPublicId(publicId);

        profile.setReasonRemoval(
                dto.getReasonRemoval()
        );

        UserProfile savedProfile =
                userProfileRepository.save(profile);

        return profileMapper.toDto(savedProfile);
    }

    // ============================================================
    // Modification du profil
    // ============================================================

    @Override
    @Transactional
    public UserProfileResponseDto updateProfile(
            UUID publicId,
            UserProfileRequestDto dto
    ) {
        validateProfileRequest(dto);

        UserProfile profile = findProfileByPublicId(publicId);

        User user = findUserById(dto.getUserId());

        /*
         * Mise à jour du profil existant.
         */
        profile.setLastName(dto.getLastName());
        profile.setFirstName(dto.getFirstName());
        profile.setDateBirth(dto.getDateBirth());
        profile.setGender(dto.getGender());
        profile.setPhone(dto.getPhone());
        profile.setAddress(dto.getAddress());
        profile.setCountry(dto.getCountry());
        profile.setCity(dto.getCity());
        profile.setBorough(dto.getBorough());
        profile.setProfession(dto.getProfession());
        profile.setUser(user);

        UserProfile savedProfile =
                userProfileRepository.save(profile);

        return profileMapper.toDto(savedProfile);
    }

    // ============================================================
    // Modification de la photo
    // ============================================================

    @Override
    @Transactional
    public UserProfileResponseDto updatePhotoProfile(
            UUID publicId,
            MultipartFile photoFile
    ) throws IOException {

        UserProfile profile = findProfileByPublicId(publicId);

        if (photoFile == null || photoFile.isEmpty()) {
            throw new BadRequestException(
                    "La photo est obligatoire."
            );
        }

        /*
         * Sauvegarde de la nouvelle photo.
         */
        String newFileName =
                fileStorageService.saveFile(photoFile);

        /*
         * Suppression de l'ancienne photo après avoir
         * réussi à enregistrer la nouvelle.
         *
         * Cette séquence évite de perdre l'ancienne photo
         * si l'enregistrement de la nouvelle échoue.
         */
        String oldFileName = profile.getPhoto();

        profile.setPhoto(newFileName);

        UserProfile savedProfile =
                userProfileRepository.save(profile);

        /*
         * Suppression de l'ancienne photo.
         *
         * Idéalement, cette opération devrait être fournie
         * directement par FileStorageService.
         */
        if (oldFileName != null && !oldFileName.isBlank()) {
            fileStorageService.deleteFile(oldFileName);
        }

        return profileMapper.toDto(savedProfile);
    }

    // ============================================================
    // Suppression
    // ============================================================

    @Override
    @Transactional
    public void deleteProfile(UUID publicId) {
        UserProfile profile = findProfileByPublicId(publicId);

        /*
         * Suppression de la photo associée avant
         * suppression du profil.
         */
        if (profile.getPhoto() != null
                && !profile.getPhoto().isBlank()) {

            fileStorageService.deleteFile(
                    profile.getPhoto()
            );
        }

        userProfileRepository.delete(profile);
    }

    // ============================================================
    // Validation
    // ============================================================

    private void validateProfileRequest(
            UserProfileRequestDto dto
    ) {
        if (dto == null) {
            throw new BadRequestException(
                    "Les données du profil sont obligatoires."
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

        if (dto.getGender() == null) {
            throw new BadRequestException(
                    "Le genre est obligatoire."
            );
        }

        if (isBlank(dto.getPhone())) {
            throw new BadRequestException(
                    "Le téléphone est obligatoire."
            );
        }

        if (isBlank(dto.getAddress())) {
            throw new BadRequestException(
                    "L'adresse est obligatoire."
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

        if (isBlank(dto.getProfession())) {
            throw new BadRequestException(
                    "La profession est obligatoire."
            );
        }

        if (dto.getUserId() == null) {
            throw new BadRequestException(
                    "L'utilisateur est obligatoire."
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

    private User findUserByPublicId(UUID publicId) {
        if (publicId == null) {
            throw new BadRequestException(
                    "L'identifiant public de l'utilisateur "
                            + "est obligatoire."
            );
        }

        return userRepository.findByPublicId(publicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Utilisateur introuvable."
                        )
                );
    }

    private UserProfile findProfileByPublicId(
            UUID publicId
    ) {
        if (publicId == null) {
            throw new BadRequestException(
                    "L'identifiant public du profil "
                            + "est obligatoire."
            );
        }

        return userProfileRepository.findByPublicId(publicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Profil introuvable."
                        )
                );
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

    // ============================================================
    // Utilitaires
    // ============================================================

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
