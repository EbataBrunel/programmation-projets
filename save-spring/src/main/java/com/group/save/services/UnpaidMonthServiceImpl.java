package com.group.save.services;

import com.group.save.dto.UnPaidMonthRequestDto;
import com.group.save.dto.UnpaidMonthCountDto;
import com.group.save.dto.UnpaidMonthResponseDto;
import com.group.save.dto.UserUnpaidMonthCountDto;
import com.group.save.entity.UnpaidMonth;
import com.group.save.entity.User;
import com.group.save.exception.BadRequestException;
import com.group.save.exception.ResourceNotFoundException;
import com.group.save.mapper.UnpainMonthMapper;
import com.group.save.repository.UnpaidMonthRepository;
import com.group.save.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class UnpaidMonthServiceImpl implements UnpaidMonthService {

    private final UnpaidMonthRepository unpaidMonthRepository;
    private final UserRepository userRepository;
    private final UnpainMonthMapper unpainMonthMapper;

    public UnpaidMonthServiceImpl(
            UnpaidMonthRepository unpaidMonthRepository,
            UserRepository userRepository,
            UnpainMonthMapper unpainMonthMapper
    ) {
        this.unpaidMonthRepository = unpaidMonthRepository;
        this.userRepository = userRepository;
        this.unpainMonthMapper = unpainMonthMapper;
    }

    @Override
    public UnpaidMonthResponseDto createUnpaidMonth(UnPaidMonthRequestDto dto, Long adminId) {

        validateUnpaidMonthRequest(dto, adminId);

        User user = findUserById(dto.getUserId());

        User admin = findAdminById(adminId);

        if (unpaidMonthRepository.existsByUserIdAndMonth(
                user.getId(),
                dto.getMonth()
        )) {
            throw new BadRequestException(
                    "Cet utilisateur est déjà marqué comme non payé pour ce mois."
            );
        }

        UnpaidMonth unpaidMonth = unpainMonthMapper.toEntity(dto, user, admin);

        UnpaidMonth unpaidMonthSave = unpaidMonthRepository.save(unpaidMonth);
        return unpainMonthMapper.toDto(unpaidMonthSave);
    }

    @Override
    @Transactional(readOnly = true)
    public UnpaidMonthResponseDto getByPublicId(UUID publicId) {

        return unpainMonthMapper.toDto(findUnpaidMonthPublicId(publicId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UnpaidMonthResponseDto> getAll() {
        return unpaidMonthRepository.findAll()
                .stream()
                .map(unpainMonthMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UnpaidMonthResponseDto> getByUser(UUID userPublicId) {

        User user = findUserByPublicId(userPublicId);

        return unpaidMonthRepository.findByUserId(user.getId())
                .stream()
                .map(unpainMonthMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UnpaidMonthResponseDto> getByMonth(YearMonth month) {
        return unpaidMonthRepository.findByMonth(month)
                .stream()
                .map(unpainMonthMapper::toDto)
                .toList();
    }

    @Override
    public UnpaidMonthResponseDto updateUnpaidMonth(
            UnPaidMonthRequestDto dto,
            Long adminId,
            UUID publicId
    ) {

        validateUnpaidMonthRequest(dto, adminId);

        User user = findUserById(dto.getUserId());

        User admin = findAdminById(adminId);

        UnpaidMonth unpaidMonth = findUnpaidMonthPublicId(publicId);

        if (!unpaidMonth.getMonth().equals(dto.getMonth())) {

            if (unpaidMonthRepository
                    .existsByUserIdAndMonthAndPublicIdNot(
                            unpaidMonth.getUser().getId(),
                            dto.getMonth(),
                            publicId
                    )) {

                throw new BadRequestException(
                        "Cet utilisateur est déjà marqué comme non payé pour ce mois"
                );
            }
        }

        unpaidMonth.setUser(user);
        unpaidMonth.setAdmin(admin);
        unpaidMonth.setMonth(dto.getMonth());
        unpaidMonth.setReason(dto.getReason());
        unpaidMonth.setCreatedAt(LocalDateTime.now());

        return unpainMonthMapper.toDto(unpaidMonthRepository.save(unpaidMonth));
    }

    @Override
    public List<UnpaidMonthCountDto> countUnpaidMonthsByMonth() {

        return unpaidMonthRepository.countByMonth();
    }

    @Override
    public List<UserUnpaidMonthCountDto> countUnpaidMonthsByUser() {
        return unpaidMonthRepository.countUnpaidMonthsByUser();
    }

    @Override
    public void deleteUnpaidMonth(UUID publicId) {

        UnpaidMonth unpaidMonth = findUnpaidMonthPublicId(publicId);

        unpaidMonthRepository.delete(unpaidMonth);
    }

    // ============================================================
    // Validation
    // ============================================================

    private void validateUnpaidMonthRequest(UnPaidMonthRequestDto dto, Long adminId) {

        if (dto == null) {
            throw new BadRequestException(
                    "Les données de la carte sont obligatoires."
            );
        }

        if (dto.getMonth() == null) {
            throw new BadRequestException(
                    "Le mois est obligatoire."
            );
        }

        if (dto.getReason() == null || dto.getReason().isEmpty()) {
            throw new BadRequestException(
                    "Le motif est obligatoire."
            );
        }

        if (dto.getUserId() == null) {
            throw new BadRequestException(
                    "L'utilisateur est obligatoire."
            );
        }

        if (adminId == null) {
            throw new BadRequestException(
                    "L'administrateur est obligatoire."
            );
        }
    }

    private UnpaidMonth findUnpaidMonthPublicId(UUID publicId) {
        if (publicId == null) {
            throw new BadRequestException(
                    "L'identifiant public du mois impayé est obligatoire."
            );
        }

        return unpaidMonthRepository.findByPublicId(publicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Mois impayé introuvable."
                        )
                );
    }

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

    private User findAdminById(Long userId) {
        if (userId == null) {
            throw new BadRequestException(
                    "L'identifiant de l'administrateur est obligatoire."
            );
        }

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Administrateur introuvable."
                        )
                );
    }

    private User findUserByPublicId(UUID userPublicId) {
        if (userPublicId == null) {
            throw new BadRequestException(
                    "L'identifiant public de l'utilisateur est obligatoire."
            );
        }

        return userRepository.findByPublicId(userPublicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Utilisateur introuvable."
                        )
                );
    }
}