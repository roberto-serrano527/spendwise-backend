package com.spendwise.service;

import com.spendwise.dto.CreditCardRequest;
import com.spendwise.dto.CreditCardResponse;
import com.spendwise.exception.ResourceNotFoundException;
import com.spendwise.model.CreditCard;
import com.spendwise.model.User;
import com.spendwise.repository.CreditCardRepository;
import com.spendwise.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreditCardService {

    private final CreditCardRepository creditCardRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<CreditCardResponse> getCards(UUID userId) {
        return creditCardRepository.findByUserIdAndIsActiveTrue(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CreditCardResponse createCard(UUID userId, CreditCardRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        CreditCard card = CreditCard.builder()
                .user(user)
                .alias(request.alias())
                .lastFourDigits(request.lastFourDigits())
                .cardType(request.cardType())
                .cutOffDay(request.cutOffDay())
                .paymentDueDay(request.paymentDueDay())
                .creditLimit(request.creditLimit())
                .build();

        card = creditCardRepository.save(card);
        return toResponse(card);
    }

    @Transactional
    public CreditCardResponse updateCard(UUID userId, UUID cardId, CreditCardRequest request) {
        CreditCard card = creditCardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Tarjeta no encontrada"));

        if (!card.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Tarjeta no encontrada");
        }

        card.setAlias(request.alias());
        card.setLastFourDigits(request.lastFourDigits());
        card.setCardType(request.cardType());
        card.setCutOffDay(request.cutOffDay());
        card.setPaymentDueDay(request.paymentDueDay());
        card.setCreditLimit(request.creditLimit());

        card = creditCardRepository.save(card);
        return toResponse(card);
    }

    @Transactional
    public void deleteCard(UUID userId, UUID cardId) {
        CreditCard card = creditCardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Tarjeta no encontrada"));

        if (!card.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Tarjeta no encontrada");
        }

        card.setIsActive(false);
        creditCardRepository.save(card);
    }

    private CreditCardResponse toResponse(CreditCard card) {
        return new CreditCardResponse(
                card.getId(),
                card.getAlias(),
                card.getLastFourDigits(),
                card.getCardType(),
                card.getCutOffDay(),
                card.getPaymentDueDay(),
                card.getCreditLimit(),
                card.getIsActive(),
                card.getCreatedAt()
        );
    }
}
