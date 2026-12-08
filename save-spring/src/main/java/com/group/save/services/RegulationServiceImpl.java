package com.group.save.services;

import com.group.save.dto.RegulationRequestDto;
import com.group.save.dto.RegulationResponseDto;
import com.group.save.entity.Regulation;
import com.group.save.entity.User;
import com.group.save.exception.BadRequestException;
import com.group.save.exception.ResourceNotFoundException;
import com.group.save.mapper.RegulationMapper;
import com.group.save.repository.RegulationRepository;
import com.group.save.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class RegulationServiceImpl implements RegulationService {

    private final RegulationRepository regulationRepository;
    private final RegulationMapper regulationMapper;
    private final UserRepository userRepository;

    public RegulationServiceImpl(
            RegulationRepository regulationRepository,
            RegulationMapper regulationMapper,
            UserRepository userRepository
    ) {
        this.regulationRepository = regulationRepository;
        this.regulationMapper = regulationMapper;
        this.userRepository = userRepository;
    }

    // ============================================================
    // Création
    // ============================================================

    @Override
    @Transactional
    public RegulationResponseDto createRegulation(
            RegulationRequestDto dto,
            Long userId
    ) {
        validateRegulationRequest(dto);

        String name = normalize(dto.getName());
        String description = normalize(dto.getDescription());

        /*
         * Vérification de l'unicité du nom.
         */
        if (regulationRepository.existsByNameIgnoreCase(name)) {
            throw new BadRequestException(
                    "Une régulation avec ce nom existe déjà."
            );
        }

        User user = findUserById(userId);

        /*
         * On normalise les données avant de les transmettre
         * au mapper.
         */
        dto.setName(name);
        dto.setDescription(description);

        Regulation regulation =
                regulationMapper.toEntity(dto, user);

        Regulation savedRegulation =
                regulationRepository.save(regulation);

        return regulationMapper.toDto(savedRegulation);
    }

    // ============================================================
    // Lecture
    // ============================================================

    @Override
    public List<RegulationResponseDto> getAllRegulations() {
        return regulationRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(
                        regulation -> regulation.getName().toLowerCase()
                ))
                .map(regulationMapper::toDto)
                .toList();
    }

    @Override
    public RegulationResponseDto getRegulationByPublicId(
            UUID publicId
    ) {
        Regulation regulation =
                findRegulationByPublicId(publicId);

        return regulationMapper.toDto(regulation);
    }

    // ============================================================
    // Modification
    // ============================================================

    @Override
    @Transactional
    public RegulationResponseDto updateRegulation(
            UUID publicId,
            RegulationRequestDto dto,
            Long userId
    ) {
        validateRegulationRequest(dto);

        /*
         * Récupération de la régulation existante.
         */
        Regulation regulation =
                findRegulationByPublicId(publicId);

        String name = normalize(dto.getName());
        String description = normalize(dto.getDescription());

        /*
         * Vérifie que le nom n'est pas déjà utilisé
         * par une AUTRE régulation.
         */
        if (regulationRepository.existsByNameIgnoreCaseAndPublicIdNot(
                name,
                publicId
        )) {
            throw new BadRequestException(
                    "Une régulation avec ce nom existe déjà."
            );
        }

        User user = findUserById(userId);

        /*
         * Mise à jour de l'entité existante.
         */
        regulation.setName(name);
        regulation.setDescription(description);
        regulation.setUpdateAt(LocalDateTime.now());
        regulation.setUser(user);

        Regulation savedRegulation =
                regulationRepository.save(regulation);

        return regulationMapper.toDto(savedRegulation);
    }

    // ============================================================
    // Suppression
    // ============================================================

    @Override
    @Transactional
    public void deleteRegulation(UUID publicId) {
        Regulation regulation =
                findRegulationByPublicId(publicId);

        regulationRepository.delete(regulation);
    }

    // ============================================================
    // Validation
    // ============================================================

    private void validateRegulationRequest(
            RegulationRequestDto dto
    ) {
        if (dto == null) {
            throw new BadRequestException(
                    "Les données de la régulation sont obligatoires."
            );
        }

        if (isBlank(dto.getName())) {
            throw new BadRequestException(
                    "Le nom est obligatoire."
            );
        }

        if (isBlank(dto.getDescription())) {
            throw new BadRequestException(
                    "La description est obligatoire."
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

    private Regulation findRegulationByPublicId(
            UUID publicId
    ) {
        if (publicId == null) {
            throw new BadRequestException(
                    "L'identifiant public de la régulation "
                            + "est obligatoire."
            );
        }

        return regulationRepository.findByPublicId(publicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Régulation introuvable."
                        )
                );
    }

    // ============================================================
    // Utilitaires
    // ============================================================

    private String normalize(String value) {
        return value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}