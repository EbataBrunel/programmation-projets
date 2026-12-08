package com.group.save.mapper;

import com.group.save.dto.DepositResponseDto;
import com.group.save.dto.CardRequestDto;
import com.group.save.dto.CardResponseDto;
import com.group.save.entity.Deposit;
import com.group.save.entity.Card;
import com.group.save.entity.Customer;
import com.group.save.entity.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CardMapper {

    public Card toEntity(CardRequestDto dto, Customer customer, User user){
        Card card = new Card();

        card.setAmount(dto.getAmount());
        card.setFirstDeposit(dto.getFirstDeposit());
        card.setCustomer(customer);
        card.setUser(user);
        return  card;
    }

    private DepositResponseDto toDepositDto(Deposit deposit) {
        DepositResponseDto dto = new DepositResponseDto();
        dto.setPublicId(deposit.getPublicId());
        dto.setAmount(deposit.getAmount());
        dto.setCardId(deposit.getCard().getId());
        dto.setCardNumber(deposit.getCard().getNumber());
        dto.setUserId(deposit.getUser().getId());
        dto.setUserLastName(deposit.getUser().getProfile().getLastName());
        dto.setUserFirstName(deposit.getUser().getProfile().getFirstName());
        dto.setCreatedAt(deposit.getCreatedAt());
        return dto;
    }

    public CardResponseDto toDto(Card card){

        CardResponseDto dto = new CardResponseDto();

        dto.setId(card.getId());
        dto.setPublicId(card.getPublicId());
        dto.setNumber(card.getNumber());
        dto.setMaxDeposit(card.getMaxDeposit());
        dto.setMaxSpaceRemove(card.getMaxSpaceRemove());
        dto.setAmount(card.getAmount());
        dto.setFirstDeposit(card.getFirstDeposit());
        dto.setAmountTotal(card.getAmountTotal());
        dto.setAuthorizedTotal(card.getAuthorizedTotal());
        dto.setWithdrawnTotal(card.getWithdrawnTotal());
        dto.setStartDate(card.getStartDate());
        dto.setEndDate(card.getEndDate());
        dto.setWithdrawnDate(card.getWithdrawnDate());
        dto.setPassageDate(card.getPassageDate());
        dto.setClosed(card.getClosed());
        dto.setFinished(card.getFinished());
        dto.setWithdrawn(card.getWithdrawn());
        dto.setCustomerId(card.getCustomer().getId());
        dto.setCustomerLastName(card.getCustomer().getLastName());
        dto.setCustomerFirstName(card.getCustomer().getFirstName());
        dto.setUserId(card.getUser().getId());
        dto.setUserLastName(card.getUser().getProfile().getLastName());
        dto.setUserFirstName(card.getUser().getProfile().getFirstName());
        dto.setDeposits(card.getDeposits() == null
                ? List.of()
                : card.getDeposits()
                    .stream()
                    .map(this::toDepositDto)
                    .toList()
        );
        return  dto;
    }
}
