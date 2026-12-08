package com.group.save.mapper;

import com.group.save.dto.CustomerRequestDto;
import com.group.save.dto.CustomerResponseDto;
import com.group.save.entity.Customer;
import com.group.save.entity.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CustomerMapper {

    private final CardMapper cardMapper;

    public CustomerMapper(CardMapper cardMapper) {
        this.cardMapper = cardMapper;
    }

    public Customer toEntity(CustomerRequestDto dto, User user, String fileName){
        Customer customer = new Customer();
        customer.setLastName(dto.getLastName());
        customer.setFirstName(dto.getFirstName());
        customer.setDateBirth(dto.getDateBirth());
        customer.setGender(dto.getGender());
        customer.setPhone(dto.getPhone());
        customer.setCountry(dto.getCountry());
        customer.setCity(dto.getCity());
        customer.setBorough(dto.getBorough());
        customer.setAddress(dto.getAddress());
        customer.setProfession(dto.getProfession());
        customer.setPhoto(fileName);
        customer.setUser(user);
        customer.setAdvise(user);

        return customer;
    }

    public CustomerResponseDto toDto(Customer customer){

        CustomerResponseDto dto = new CustomerResponseDto();

        dto.setId(customer.getId());
        dto.setPublicId(customer.getPublicId());
        dto.setLastName(customer.getLastName());
        dto.setFirstName(customer.getFirstName());
        dto.setDateBirth(customer.getDateBirth());
        dto.setGender(customer.getGender().name());
        dto.setPhone(customer.getPhone());
        dto.setCountry(customer.getCountry());
        dto.setCity(customer.getCity());
        dto.setBorough(customer.getBorough());
        dto.setAddress(customer.getAddress());
        dto.setProfession(customer.getProfession());
        dto.setPhoto(customer.getPhoto());
        dto.setEnabled(customer.getEnabled());
        dto.setUserId(customer.getUser().getId());
        dto.setUserLastName(customer.getUser().getProfile().getLastName());
        dto.setUserFirstName(customer.getUser().getProfile().getFirstName());
        dto.setAdviseId(customer.getAdvise().getId());
        dto.setAdviseLastName(customer.getAdvise().getProfile().getLastName());
        dto.setAdviseFirstName(customer.getAdvise().getProfile().getFirstName());
        dto.setCaards(
                customer.getCards() == null
                    ? List.of()
                    : customer.getCards()
                        .stream()
                        .map(cardMapper::toDto)
                        .toList()
        );
        dto.setPassword(customer.getPassword());

        return dto;
    }
}
