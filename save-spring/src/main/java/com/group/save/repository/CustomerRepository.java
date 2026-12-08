package com.group.save.repository;

import com.group.save.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByPublicId(UUID publicId);

    Optional<Customer> findByPhone(String phone);

    List<Customer> findByAdviseIdOrderByLastNameAscFirstNameAsc(Long adviseId);

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndPublicIdNot(String phone, UUID publicId);

    Optional<Customer> findByIdAndAdviseId(Long customerId, Long advisorId);

    @Query("""
        SELECT c
        FROM Customer c
        ORDER BY c.lastName ASC, c.firstName ASC
    """)
    List<Customer> findAllCustomersOrderByName();

    @Query("""
        SELECT c.gender, COUNT(c)
        FROM Customer c
        WHERE c.gender IS NOT NULL
        GROUP BY c.gender
    """)
    List<Object[]> countCustomersByGender();

}
