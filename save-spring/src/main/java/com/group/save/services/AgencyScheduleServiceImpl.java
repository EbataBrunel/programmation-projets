package com.group.save.services;

import com.group.save.dto.AgencyScheduleRequestDto;
import com.group.save.dto.AgencyScheduleResponseDto;
import com.group.save.entity.AgencySchedule;
import com.group.save.entity.User;
import com.group.save.exception.BadRequestException;
import com.group.save.exception.ResourceNotFoundException;
import com.group.save.mapper.AgencyScheduleMapper;
import com.group.save.repository.AgencyScheduleRepository;
import com.group.save.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class AgencyScheduleServiceImpl implements AgencyScheduleService{

    private final AgencyScheduleRepository agencyScheduleRepository;
    private final UserRepository userRepository;
    private final AgencyScheduleMapper agencyScheduleMapper;

    public AgencyScheduleServiceImpl(AgencyScheduleRepository agencyScheduleRepository, UserRepository userRepository, AgencyScheduleMapper agencyScheduleMapper) {
        this.agencyScheduleRepository = agencyScheduleRepository;
        this.userRepository = userRepository;
        this.agencyScheduleMapper = agencyScheduleMapper;
    }

    @Override
    public AgencyScheduleResponseDto createAgencySchedule(AgencyScheduleRequestDto dto, Long userId) {

        validateCardRequest(dto, userId);
        /* Verifier si la date est superieure ou égale à celle d'aujourd'hui */
        validateScheduleDate(dto.getDate());

        User user = findUserById(userId);
        /* Verifier l'existence du calendrier */
        existenceAgencySchedule(dto);

        AgencySchedule agencySchedule = agencyScheduleMapper.toEntity(dto, user);

        AgencySchedule savedAgencySchedule = agencyScheduleRepository.save(agencySchedule);

        return agencyScheduleMapper.toDto(savedAgencySchedule);
    }

    @Override
    public List<AgencyScheduleResponseDto> getAllAgencySchedules() {
        return agencyScheduleRepository.findAll()
                .stream()
                .sorted(
                        Comparator.comparing(AgencySchedule::getDate)
                                .thenComparing(AgencySchedule::getStartTime)
                                .thenComparing(AgencySchedule::getEndTime)
                )
                .map(agencyScheduleMapper::toDto)
                .toList();
    }

    @Override
    public AgencyScheduleResponseDto getAgencyScheduleByPublicId(UUID publicId) {
        AgencySchedule agencySchedule = findAgencyScheduleByPublicId(publicId);
        return agencyScheduleMapper.toDto(agencySchedule);
    }

    @Override
    public List<AgencyScheduleResponseDto> getSchedulesFromTomorrow() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        return agencyScheduleRepository.findByDateGreaterThanEqualOrderByDateAscStartTimeAscEndTimeAsc(tomorrow)
                .stream()
                .map(agencyScheduleMapper::toDto)
                .toList();
    }

    @Override
    public AgencyScheduleResponseDto updateAgencySchedule(UUID publicId, AgencyScheduleRequestDto dto, Long userId) {

        validateCardRequest(dto, userId);

        User user = findUserById(userId);

        existenceAgencyScheduleNot(publicId, dto);

        AgencySchedule agencySchedule = findAgencyScheduleByPublicId(publicId);

        agencySchedule.setDate(dto.getDate());
        agencySchedule.setStartTime(dto.getStartTime());
        agencySchedule.setEndTime(dto.getEndTime());
        agencySchedule.setUser(user);

        AgencySchedule savedAgencySchedule = agencyScheduleRepository.save(agencySchedule);

        return agencyScheduleMapper.toDto(savedAgencySchedule);
    }

    @Override
    public void deleteAgencySchedule(UUID publicId) {
        AgencySchedule agencySchedule = findAgencyScheduleByPublicId(publicId);
        agencyScheduleRepository.delete(agencySchedule);
    }

    // ============================================================
    // Validation
    // ============================================================

    private void validateCardRequest(AgencyScheduleRequestDto dto, Long userId) {

        if (dto == null) {
            throw new BadRequestException(
                    "Les données de la carte sont obligatoires."
            );
        }

        if (dto.getDate() == null) {
            throw new BadRequestException(
                    "La date est obligatoire."
            );
        }

        if (dto.getStartTime() == null) {
            throw new BadRequestException(
                    "L'heure du début est obligatoire."
            );
        }

        if (dto.getEndTime() == null) {
            throw new BadRequestException(
                    "L'heure de fin est obligatoire."
            );
        }

        if (userId == null) {
            throw new BadRequestException(
                    "L'utilisateur est obligatoire."
            );
        }

        if (dto.getStartTime().isAfter(dto.getEndTime() )) {
            throw new BadRequestException(
                    "La date de début ne peut pas être postérieure à la date de fin."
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

    private AgencySchedule findAgencyScheduleByPublicId(UUID publicId) {

        if (publicId == null) {
            throw new BadRequestException(
                    "Le calendrier d'agence public du client est obligatoire."
            );
        }

        return agencyScheduleRepository.findByPublicId(publicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Calendrier d'agence introuvable."
                        )
                );
    }

    private void existenceAgencySchedule(AgencyScheduleRequestDto dto){

        if(agencyScheduleRepository.existsByDateAndStartTimeAndEndTime(
                dto.getDate(), dto.getStartTime(), dto.getEndTime()
        )){
            throw new BadRequestException(
                    "Un calendrier avec les mêmes données existe déjà."
            );
        }
    }

    private void existenceAgencyScheduleNot(UUID publicId, AgencyScheduleRequestDto dto){

        if(agencyScheduleRepository.existsByDateAndStartTimeAndEndTimeAndPublicIdNot(
               dto.getDate(), dto.getStartTime(), dto.getEndTime(), publicId
                )){
            throw new BadRequestException(
                    "Un calendrier avec les mêmes données existe déjà."
            );
        }
    }

    private void validateScheduleDate(LocalDate date) {

        LocalDate today = LocalDate.now();

        if (date.isBefore(today)) {
            throw new BadRequestException(
                    "La date ne peut pas être antérieure à la date d'aujourd'hui."
            );
        }
    }

}
