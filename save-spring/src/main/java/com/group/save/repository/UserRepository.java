package com.group.save.repository;

import com.group.save.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByPublicId(UUID publicId);
    List<User> findAllByIdNot(Long id);

    @Query("""
        SELECT DISTINCT u
        FROM User u
        LEFT JOIN FETCH u.roles
        WHERE u.username = :username
    """)
    Optional<User> findByUsernameWithRoles(@Param("username") String username);

    // Liste des users impayés pour le mois selectionnée
    @Query("""
        SELECT u
        FROM User u
        WHERE NOT EXISTS (
            SELECT sp.id
            FROM SalaryPayment sp
            WHERE sp.user.id = u.id
              AND sp.salaryMonth = :salaryMonth
        )
        AND NOT EXISTS (
            SELECT up.id
            FROM UnpaidMonth up
            WHERE up.user.id = u.id
              AND up.month = :salaryMonth
        )
    """)
    List<User> findUsersNotPaidForMonth(
            @Param("salaryMonth") YearMonth salaryMonth
    );
}
