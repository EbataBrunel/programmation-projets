package com.group.save.mapper;


import com.group.save.dto.DepositPdfDto;
import com.group.save.dto.DepositRequestDto;
import com.group.save.dto.DepositResponseDto;
import com.group.save.dto.TableDepositDto;
import com.group.save.entity.Card;
import com.group.save.entity.Deposit;
import com.group.save.entity.User;
import org.springframework.stereotype.Component;

@Component
public class DepositMapper {

    public Deposit toEntity(DepositRequestDto dto, Card card, User user){
        Deposit deposit = new Deposit();
        deposit.setCard(card);
        deposit.setAmount(dto.getAmount());
        deposit.setUser(user);
        return deposit;
    }

    public DepositResponseDto toDto(Deposit deposit){
        DepositResponseDto dto = new DepositResponseDto();
        dto.setPublicId(deposit.getPublicId());
        dto.setCardId(deposit.getCard().getId());
        dto.setCardNumber(deposit.getCard().getNumber());
        dto.setAmount(deposit.getAmount());
        dto.setCreatedAt(deposit.getCreatedAt());
        dto.setUserId(deposit.getUser().getId());
        dto.setUserLastName(deposit.getUser().getProfile().getLastName());
        dto.setUserFirstName(deposit.getUser().getProfile().getFirstName());

        return  dto;
    }

    public DepositPdfDto toDtoPDF(Deposit deposit){

        DepositPdfDto dto = new DepositPdfDto();

        dto.setPublicId(deposit.getPublicId());

        dto.setUserName(
                deposit.getCard().getUser().getProfile().getLastName()+" "+deposit.getCard().getUser().getProfile().getFirstName());

        dto.setAmount(deposit.getAmount());

        dto.setDate(deposit.getCreatedAt());

        return dto;
    }
}
