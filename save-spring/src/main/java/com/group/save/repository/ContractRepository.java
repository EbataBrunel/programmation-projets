package com.group.save.repository;

import com.group.save.dto.UserContractCountDto;
import com.group.save.entity.Contract;
import com.group.save.entity.User;
import com.group.save.enums.ContractType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContractRepository
        extends JpaRepository<Contract, Long> {

    Optional<Contract> findByPublicId(UUID publicId);

    List<Contract> findByUserId(Long userId);

    List<Contract> findByContractType(
            ContractType contractType
    );

    boolean existsByUser_Id(Long userId);

    boolean existsByUserIdAndStartDateAndEndDate(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    );

    boolean existsByUserIdAndStartDateAndEndDateAndPublicIdNot(
            Long userId,
            LocalDate startDate,
            LocalDate endDate,
            UUID publicId
    );

    /*
     * Vérifie si un contrat avec une date de fin chevauche
     * un contrat existant.
     */
    @Query("""
        SELECT COUNT(c) > 0
        FROM Contract c
        WHERE c.user.id = :userId
          AND (:publicId IS NULL OR c.publicId <> :publicId)
          AND c.startDate <= :endDate
          AND (c.endDate IS NULL OR c.endDate >= :startDate)
    """)
    boolean existsOverlappingContract(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("publicId") UUID publicId
    );

    /*
     * Vérifie si un nouveau contrat sans date de fin
     * chevauche un contrat existant.
     *
     * Pas besoin de LocalDate.MAX.
     */
    @Query("""
        SELECT COUNT(c) > 0
        FROM Contract c
        WHERE c.user.id = :userId
          AND (:publicId IS NULL OR c.publicId <> :publicId)
          AND (
              c.endDate IS NULL
              OR c.endDate >= :startDate
          )
    """)
    boolean existsOverlappingOpenEndedContract(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("publicId") UUID publicId
    );

    @Query("""
        SELECT new com.group.save.dto.UserContractCountDto(
            c.user.id,
            c.user.publicId,
            c.user.profile.lastName,
            c.user.profile.firstName,
            COUNT(c.id)
        )
        FROM Contract c
        GROUP BY c.user.id,
                 c.user.publicId,
                 c.user.profile.lastName,
                 c.user.profile.firstName
        ORDER BY COUNT(c.id) DESC
    """)
    List<UserContractCountDto> countContractsByUser();

    /*
     * Trouver le contrat d'un user à partir du mois.
     */
    @Query("""
        SELECT c
        FROM Contract c
        WHERE c.user.id = :userId
          AND c.startDate <= :monthEnd
          AND (c.endDate IS NULL OR c.endDate >= :monthStart)
    """)
    Optional<Contract> findContractByUserAndMonth(
            @Param("userId") Long userId,
            @Param("monthStart") LocalDate monthStart,
            @Param("monthEnd") LocalDate monthEnd
    );


    /*
    * Vérifier si un utilisateur possède un contrat en cours
     */
    @Query("""
        SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END
        FROM Contract c
        WHERE c.user.id = :userId
          AND c.startDate <= :today
          AND (c.endDate IS NULL OR c.endDate >= :today)
    """)
    boolean hasActiveContract(
            @Param("userId") Long userId,
            @Param("today") LocalDate today
    );

    /*
     * Récupérer les utilisateurs ayant un contrat en cours
     */
    @Query("""
        SELECT DISTINCT c.user
        FROM Contract c
        WHERE c.startDate <= :today
          AND (c.endDate IS NULL OR c.endDate >= :today)
    """)
    List<User> findUsersWithActiveContract(
            @Param("today") LocalDate today
    );
}