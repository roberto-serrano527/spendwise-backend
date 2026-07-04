package com.spendwise.telegram;

import com.spendwise.model.TelegramUser;
import com.spendwise.model.User;
import com.spendwise.exception.ResourceNotFoundException;
import com.spendwise.repository.TelegramUserRepository;
import com.spendwise.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@ConditionalOnBean(SpendWiseTelegramBot.class)
public class TelegramLinkService {

    private final SpendWiseTelegramBot bot;
    private final TelegramUserRepository telegramUserRepository;
    private final UserRepository userRepository;

    @Transactional
    public void linkAccount(UUID userId, String linkCode) {
        Long telegramId = bot.consumeLinkCode(linkCode);

        if (telegramId == null) {
            throw new IllegalArgumentException("Código de vinculación inválido o expirado");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        if (telegramUserRepository.existsByUserId(userId)) {
            throw new IllegalArgumentException("Tu cuenta ya está vinculada con Telegram");
        }

        TelegramUser telegramUser = TelegramUser.builder()
                .user(user)
                .telegramId(telegramId)
                .build();

        telegramUserRepository.save(telegramUser);

        bot.sendNotification(telegramId,
                "🎉 *¡Cuenta vinculada exitosamente!*\n\n" +
                "Ahora puedes registrar gastos enviando mensajes directamente.\n" +
                "Ejemplo: `café 45`"
        );
    }
}
