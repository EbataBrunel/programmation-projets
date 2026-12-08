package com.group.save.services;

import com.group.save.dto.ContractRequestDto;
import com.group.save.dto.ContractResponseDto;
import com.group.save.dto.UserContractCountDto;
import com.group.save.dto.UserResponseDto;
import com.group.save.entity.Contract;
import com.group.save.entity.User;
import com.group.save.enums.ContractStatus;
import com.group.save.enums.ContractType;
import com.group.save.exception.BadRequestException;
import com.group.save.exception.ResourceNotFoundException;
import com.group.save.mapper.ContractMapper;
import com.group.save.mapper.UserMapper;
import com.group.save.repository.ContractRepository;
import com.group.save.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ContractServiceImpl implements ContractService {

    private final ContractRepository contractRepository;
    private final UserRepository userRepository;
    private final ContractMapper contractMapper;
    private final ContractPdfService contractPdfService;
    private final UserMapper userMapper;

    public ContractServiceImpl(
            ContractRepository contractRepository,
            UserRepository userRepository,
            ContractMapper contractMapper, ContractPdfService contractPdfService, UserMapper userMapper) {
        this.contractRepository = contractRepository;
        this.userRepository = userRepository;
        this.contractMapper = contractMapper;
        this.contractPdfService = contractPdfService;
        this.userMapper = userMapper;
    }

    @Override
    public ContractResponseDto createContract(
            ContractRequestDto dto,
            Long adminId
    ) {

        validateContractRequest(dto, adminId);

        User user = findUserById(dto.getUserId());

        User admin = findAdminById(adminId);

        validateDates(dto.getStartDate(), dto.getEndDate());

        validateNoOverlappingContract(
                user.getId(),
                dto.getStartDate(),
                dto.getEndDate(),
                null
        );

        Contract contract = contractMapper.toEntity(dto, user, admin);

        contract.setStartDate(dto.getStartDate());
        if(dto.getContractType().equals(ContractType.CDI)){
            contract.setEndDate(null);
        }else{
            contract.setEndDate(dto.getEndDate());
        }

        Contract contractSave = contractRepository.save(contract);

        return contractMapper.toDto(contractSave);
    }

    @Override
    @Transactional(readOnly = true)
    public ContractResponseDto getByPublicId(UUID publicId) {

        return contractMapper.toDto(findContractPublicId(publicId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContractResponseDto> getAll() {
        return contractRepository.findAll()
                .stream()
                .map(contract -> {
                    ContractResponseDto dto = contractMapper.toDto(contract);

                    dto.setContractStatus(getContractStatus(contract.getEndDate()));

                    return dto;
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContractResponseDto> getByUser(UUID userPublicId) {

        User user = findUserByPublicId(userPublicId);

        return contractRepository.findByUserId(user.getId())
                .stream()
                .map(contract -> {
                    ContractResponseDto dto = contractMapper.toDto(contract);

                    dto.setContractStatus(getContractStatus(contract.getEndDate()));

                    return dto;
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContractResponseDto> getByContractType(
            ContractType contractType
    ) {
        return contractRepository.findByContractType(contractType)
                .stream()
                .map(contract -> {
                    ContractResponseDto dto = contractMapper.toDto(contract);

                    dto.setContractStatus(getContractStatus(contract.getEndDate()));

                    return dto;
                })
                .toList();
    }

    @Override
    public ContractResponseDto updateContract(
            ContractRequestDto dto,
            Long adminId,
            UUID publicId
    ) {

        validateContractRequest(dto, adminId);

        Contract contract = findContractPublicId(publicId);

        validateDates(dto.getStartDate(), dto.getEndDate());

        validateNoOverlappingContract(
                contract.getUser().getId(),
                dto.getStartDate(),
                dto.getEndDate(),
                publicId
        );

        contract.setStartDate(dto.getStartDate());
        if(dto.getContractType().equals(ContractType.CDI)){
            contract.setEndDate(null);
        }else{
            contract.setEndDate(dto.getEndDate());
        }

        contract.setMonthlySalary(dto.getMonthlySalary());
        contract.setContractType(dto.getContractType());

        Contract contractSave = contractRepository.save(contract);

        return contractMapper.toDto(contractSave);
    }

    @Override
    public void deleteContract(UUID publicId) {

        Contract contract = findContractPublicId(publicId);

        contractRepository.delete(contract);
    }

    @Override
    @Transactional(readOnly = true)
    public List<YearMonth> getContractMonths(
            UUID contractPublicId
    ) {

        Contract contract = findContractPublicId(contractPublicId);

        YearMonth startMonth =
                YearMonth.from(contract.getStartDate());

        YearMonth endMonth =
                contract.getEndDate() != null
                        ? YearMonth.from(contract.getEndDate())
                        : YearMonth.now();

        List<YearMonth> months = new ArrayList<>();

        for (YearMonth month = startMonth;
             !month.isAfter(endMonth);
             month = month.plusMonths(1)) {

            months.add(month);
        }

        return months;
    }

    @Override
    public List<UserContractCountDto> countContractsByUser() {
        return contractRepository.countContractsByUser();
    }

    @Override
    public ContractStatus getContractStatus(LocalDate endDate) {
        // Pas de date de fin = contrat en cours
        if (endDate == null) {
            return ContractStatus.EN_COURS;
        }

        LocalDate today = LocalDate.now();

        // Contrat terminé
        if (endDate.isBefore(today)) {
            return ContractStatus.TERMINE;
        }

        // Date de fin dans plus de 2 mois
        LocalDate twoMonthsLater = today.plusMonths(2);

        if (endDate.isAfter(twoMonthsLater)) {
            return ContractStatus.EN_COURS;
        }

        // Date de fin dans les 2 prochains mois
        return ContractStatus.ARRIVE_A_ECHEANCE;
    }

    @Override
    public List<ContractResponseDto> getContractsByTypeWithStatus(ContractType contractType) {
        return contractRepository.findByContractType(contractType)
                .stream()
                .map(contract -> {
                    ContractResponseDto dto = contractMapper.toDto(contract);

                    dto.setContractStatus(getContractStatus(contract.getEndDate()));

                    return dto;
                })
                .toList();
    }

    @Override
    public ContractResponseDto getContractByUserAndMonth(Long userId, YearMonth month) {
        if (userId == null) {
            throw new BadRequestException(
                    "L'identifiant de l'utilisateur est obligatoire."
            );
        }

        if (month == null) {
            throw new BadRequestException(
                    "Le mois est obligatoire."
            );
        }

        LocalDate monthStart = month.atDay(1);
        LocalDate monthEnd = month.atEndOfMonth();

        Contract contract = contractRepository.findContractByUserAndMonth(
                        userId,
                        monthStart,
                        monthEnd
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucun contrat trouvé pour cet utilisateur et ce mois."
                ));

        return contractMapper.toDto(contract);
    }

    @Override
    public boolean hasActiveContract(Long userId) {
        return contractRepository.hasActiveContract(
                userId,
                LocalDate.now()
        );
    }

    @Override
    public List<UserResponseDto> findUsersWithActiveContract() {
        return contractRepository.findUsersWithActiveContract(LocalDate.now())
                .stream()
                .map(userMapper::toDto)
                .toList();
    }

    @Override
    public byte[] exportPdf(UUID contractPublicId) throws Exception {
        Contract contract = findContractPublicId(contractPublicId);

        return contractPdfService.generate(contractMapper.toDto(contract));
    }

    // ============================================================
    // Validation
    // ============================================================

    private void validateContractRequest(ContractRequestDto dto, Long adminId) {

        if (dto == null) {
            throw new BadRequestException(
                    "Les données du contrat sont obligatoires."
            );
        }

        if (dto.getMonthlySalary() == null) {
            throw new BadRequestException(
                    "Le montant est obligatoire."
            );
        }

        if (dto.getContractType().equals(ContractType.CDD)){
            if (dto.getEndDate() == null) {
                throw new BadRequestException(
                        "La date de fin est obligatoire."
                );
            }
        }

        if (dto.getStartDate() == null) {
            throw new BadRequestException(
                    "La date du début est obligatoire."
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

        if (dto.getContractType() == null) {
            throw new BadRequestException(
                    "Le type est obligatoire."
            );
        }
    }

    private void validateDates(
            LocalDate startDate,
            LocalDate endDate
    ) {

        if (startDate == null) {
            throw new BadRequestException(
                    "La date du début est obligatoire"
            );
        }

        if (endDate != null && endDate.isBefore(startDate)) {
            throw new BadRequestException(
                    "La date du début doit être inférieure à celle de fin."
            );
        }
    }

    private Contract findContractPublicId(UUID publicId) {
        if (publicId == null) {
            throw new BadRequestException(
                    "L'identifiant public du contrat est obligatoire."
            );
        }

        return contractRepository.findByPublicId(publicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Contrat introuvable."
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

    private void validateNoOverlappingContract(
            Long userId,
            LocalDate startDate,
            LocalDate endDate,
            UUID publicId
    ) {
        if (endDate == null) {

            boolean hasOverlappingContract =
                    contractRepository.existsOverlappingOpenEndedContract(
                            userId,
                            startDate,
                            publicId
                    );

            if (hasOverlappingContract) {
                throw new BadRequestException(
                        "La période du contrat chevauche un contrat existant."
                );
            }

            return;
        }

        boolean hasOverlappingContract =
                contractRepository.existsOverlappingContract(
                        userId,
                        startDate,
                        endDate,
                        publicId
                );

        if (hasOverlappingContract) {
            throw new BadRequestException(
                    "La période du contrat chevauche un contrat existant."
            );
        }
    }
}
