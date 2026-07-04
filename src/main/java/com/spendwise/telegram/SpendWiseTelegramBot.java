package com.spendwise.telegram;

import com.spendwise.dto.ExpenseRequest;
import com.spendwise.model.ExpenseSource;
import com.spendwise.model.TelegramUser;
import com.spendwise.repository.TelegramUserRepository;
import com.spendwise.service.ExpenseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@ConditionalOnProperty(name = "telegram.bot.enabled", havingValue = "true")
public class SpendWiseTelegramBot extends TelegramLongPollingBot {

    private final String botUsername;
    private final TelegramUserRepository telegramUserRepository;
    private final ExpenseMessageParser expenseMessageParser;
    private final ExpenseService expenseService;

    /**
     * Stores temporary link codes: code → telegramId.
     * In production, use Redis or a DB table with expiration.
     */
    private final Map<String, Long> pendingLinkCodes = new ConcurrentHashMap<>();

    public SpendWiseTelegramBot(
            @Value("${telegram.bot.token}") String botToken,
            @Value("${telegram.bot.username}") String botUsername,
            TelegramUserRepository telegramUserRepository,
            ExpenseMessageParser expenseMessageParser,
            ExpenseService expenseService
    ) {
        super(botToken);
        this.botUsername = botUsername;
        this.telegramUserRepository = telegramUserRepository;
        this.expenseMessageParser = expenseMessageParser;
        this.expenseService = expenseService;
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }

        String text = update.getMessage().getText().trim();
        Long chatId = update.getMessage().getChatId();
        Long telegramId = update.getMessage().getFrom().getId();

        try {
            if (text.startsWith("/")) {
                handleCommand(text, chatId, telegramId, update);
            } else {
                handleExpenseMessage(text, chatId, telegramId);
            }
        } catch (Exception e) {
            log.error("Error processing Telegram message", e);
            sendText(chatId, "❌ Ocurrió un error. Intenta de nuevo.");
        }
    }

    private void handleCommand(String text, Long chatId, Long telegramId, Update update) {
        String command = text.split("\\s+")[0].toLowerCase();

        switch (command) {
            case "/start" -> handleStart(chatId, telegramId, update);
            case "/help" -> sendHelp(chatId);
            case "/vincular" -> handleLink(chatId, telegramId);
            default -> sendText(chatId, "Comando no reconocido. Usa /help para ver los comandos disponibles.");
        }
    }

    private void handleStart(Long chatId, Long telegramId, Update update) {
        String username = update.getMessage().getFrom().getUserName();
        String firstName = update.getMessage().getFrom().getFirstName();

        Optional<TelegramUser> existing = telegramUserRepository.findByTelegramId(telegramId);

        if (existing.isPresent()) {
            sendText(chatId, String.format(
                    "👋 ¡Hola de nuevo, %s!\n\n" +
                    "Tu cuenta ya está vinculada. Simplemente envía un mensaje con tu gasto.\n\n" +
                    "Ejemplo: `150 almuerzo`\n\n" +
                    "Usa /help para más opciones.",
                    firstName != null ? firstName : "usuario"
            ));
        } else {
            sendText(chatId, String.format(
                    "👋 ¡Bienvenido a SpendWise, %s!\n\n" +
                    "Para empezar, necesitas vincular tu cuenta.\n\n" +
                    "1️⃣ Usa /vincular para obtener un código\n" +
                    "2️⃣ Ingresa el código en tu dashboard web (Configuración → Vincular Telegram)\n\n" +
                    "Una vez vinculado, podrás registrar gastos con solo enviar un mensaje.\n" +
                    "Ejemplo: `café 45`",
                    firstName != null ? firstName : "usuario"
            ));
        }
    }

    private void handleLink(Long chatId, Long telegramId) {
        Optional<TelegramUser> existing = telegramUserRepository.findByTelegramId(telegramId);

        if (existing.isPresent()) {
            sendText(chatId, "✅ Tu cuenta ya está vinculada. ¡Puedes enviar gastos directamente!");
            return;
        }

        // Generate a 6-char link code
        String code = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        pendingLinkCodes.put(code, telegramId);

        sendText(chatId, String.format(
                "🔗 *Código de vinculación:*\n\n`%s`\n\n" +
                "Ingresa este código en tu dashboard web:\n" +
                "Configuración → Vincular Telegram\n\n" +
                "⏳ El código expira en 10 minutos.",
                code
        ));

        // Auto-expire after 10 minutes
        new Thread(() -> {
            try {
                Thread.sleep(600_000); // 10 min
                pendingLinkCodes.remove(code);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    private void handleExpenseMessage(String text, Long chatId, Long telegramId) {
        Optional<TelegramUser> telegramUser = telegramUserRepository.findByTelegramId(telegramId);

        if (telegramUser.isEmpty()) {
            sendText(chatId, "⚠️ Tu cuenta no está vinculada.\nUsa /start para obtener instrucciones.");
            return;
        }

        Optional<ParsedExpense> parsed = expenseMessageParser.parse(text);

        if (parsed.isEmpty()) {
            sendText(chatId,
                    "🤔 No entendí el formato.\n\n" +
                    "Envía tu gasto así:\n" +
                    "• `150 almuerzo`\n" +
                    "• `gasté 80.50 en taxi`\n" +
                    "• `café 45`"
            );
            return;
        }

        ParsedExpense expense = parsed.get();
        UUID userId = telegramUser.get().getUser().getId();

        ExpenseRequest request = new ExpenseRequest(
                expense.getAmount(),
                expense.getDescription(),
                null,  // category (auto-detect in future)
                null   // today's date
        );

        expenseService.createExpense(userId, request, ExpenseSource.TELEGRAM);

        sendText(chatId, String.format(
                "✅ Registrado:\n\n" +
                "💰 *$%,.2f*\n" +
                "📝 %s\n" +
                "📱 Fuente: Telegram",
                expense.getAmount(),
                expense.getDescription()
        ));
    }

    private void sendHelp(Long chatId) {
        sendText(chatId,
                "📖 *Comandos de SpendWise*\n\n" +
                "/start — Iniciar y ver estado\n" +
                "/vincular — Vincular con tu cuenta web\n" +
                "/help — Ver esta ayuda\n\n" +
                "*Para registrar un gasto*, simplemente envía un mensaje:\n" +
                "• `150 almuerzo`\n" +
                "• `gasté 80.50 en taxi`\n" +
                "• `café 45`\n\n" +
                "Los gastos aparecerán en tu dashboard web automáticamente. 🚀"
        );
    }

    private void sendText(Long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId.toString());
        message.setText(text);
        message.enableMarkdown(true);
        try {
            execute(message);
        } catch (TelegramApiException e) {
            log.error("Failed to send Telegram message to chat {}", chatId, e);
        }
    }

    /**
     * Public method for other services (like ReminderScheduler) to send messages.
     */
    public void sendNotification(Long telegramId, String text) {
        sendText(telegramId, text);
    }

    /**
     * Used by the TelegramLinkService to consume a pending code.
     */
    public Long consumeLinkCode(String code) {
        return pendingLinkCodes.remove(code.toUpperCase());
    }
}
