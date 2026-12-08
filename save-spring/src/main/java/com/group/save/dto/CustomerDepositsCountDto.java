package com.group.save.dto;

import java.util.UUID;

public class CustomerDepositsCountDto {
    private Long id;
    private UUID publicId;
    private String lastName;
    private String firstName;
    private Long totalCards;

    public CustomerDepositsCountDto(Long id, UUID publicId, String lastName, String firstName, Long totalCards) {
        this.id = id;
        this.publicId = publicId;
        this.lastName = lastName;
        this.firstName = firstName;
        this.totalCards = totalCards;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getPublicId() {
        return publicId;
    }

    public void setPublicId(UUID publicId) {
        this.publicId = publicId;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public Long getTotalCards() {
        return totalCards;
    }

    public void setTotalCards(Long totalCards) {
        this.totalCards = totalCards;
    }
}
