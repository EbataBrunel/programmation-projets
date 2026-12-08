package com.group.save.services;

import com.group.save.dto.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public interface CustomerService {
    // CREATE
    CustomerResponseDto createCustomer(CustomerRequestDto dto, Long userId, MultipartFile photoFile) throws IOException ;

    // READ
    List<CustomerResponseDto> getAllCustomers();

    // GET
    CustomerResponseDto getCustomerByPublicId(UUID publicId);

    // GET
    CustomerResponseDto getCustomerById(Long id);

    // GET
    List<CustomerResponseDto> getCustomerByAdvisor(Long advisorId);

    // GET
    CustomerResponseDto getCustomerByPhone(String phone);

    // GET
    CustomerResponseDto connexion(LoginRequest request);

    // GET
    void resetPassword(UUID publicId);

    // UPDATE
    void updatePassword(UUID publicId, ChangePasswordRequest request);

    boolean existsPassword(PasswordRequestDto dto, UUID customerPublicId);

    // GET
    List<GenderCountDto> countCustomersByGender();

    // UPDATE
    CustomerResponseDto updateEnabled(UUID publicId);

    // UPDATE
    CustomerResponseDto updateAdvise(CustomerAdviseDto dto, UUID publicId);

    // UPDATE
    CustomerResponseDto updateCustomer(UUID publicId, CustomerRequestDto dto, Long userId, MultipartFile photoFile) throws IOException;

    // DELETE
    void deleteCustomer(UUID publicId);
}
