package krilovs.andrejs.reservation.verification;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import krilovs.andrejs.reservation.model.PhoneVerification;
import krilovs.andrejs.reservation.sms.SmsSender;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Objects;

/**
 * Коды подтверждения телефона: 6 цифр, живут 5 минут, 5 попыток ввода, новый код не чаще раза в минуту.
 * В базе лежит только SHA-256 от «телефон:код». Телефоны хранятся без кода страны, он добавляется при отправке
 * (переменная окружения SMS_COUNTRY_CODE, по умолчанию +371).
 */
@Service
public class VerificationService {
    private static final Duration TTL = Duration.ofMinutes(5);
    private static final Duration RESEND_DELAY = Duration.ofSeconds(60);
    private static final int MAX_ATTEMPTS = 5;

    @PersistenceContext
    private EntityManager em;

    private final SmsSender sms;
    private final String countryCode;
    private final SecureRandom random = new SecureRandom();

    public VerificationService(SmsSender sms, Environment env) {
        this.sms = sms;
        this.countryCode = env.getProperty("SMS_COUNTRY_CODE", "+371");
    }

    /** Если SMS не отправилась, транзакция откатывается: повторить можно сразу, а не через минуту. */
    @Transactional
    public void send(String phone) {
        var now = Instant.now();
        var existing = em.find(PhoneVerification.class, phone, LockModeType.PESSIMISTIC_WRITE);
        if (Objects.nonNull(existing)) {
            var retryAt = existing.getSentAt().plus(RESEND_DELAY);
            if (retryAt.isAfter(now)) {
                var seconds = Duration.between(now, retryAt).toSeconds() + 1;
                throw new TooManyRequestsException("Код уже отправлен. Новый можно запросить через " + seconds + " с");
            }
        }

        var code = "%06d".formatted(random.nextInt(1_000_000));
        var verification = Objects.requireNonNullElseGet(existing, PhoneVerification::new);
        verification.setPhone(phone);
        verification.setCodeHash(hash(phone, code));
        verification.setSentAt(now);
        verification.setExpiresAt(now.plus(TTL));
        verification.setAttempts((short) 0);
        if (Objects.isNull(existing)) {
            em.persist(verification); // Hibernate запоминает состояние в момент persist, поля заполняем до него
        }
        em.flush(); // сначала запись в базу, потом SMS: код, которого нет в базе, отправлять нельзя

        sms.send(countryCode + phone, "Код подтверждения: " + code);
    }

    /**
     * Проверяет код и «погашает» его. Счётчик неверных попыток должен сохраниться, поэтому откат по
     * {@link InvalidCodeException} отключён; у вызывающих методов (бронь, отмена) он отключён тоже.
     */
    @Transactional(noRollbackFor = InvalidCodeException.class)
    public void verify(String phone, String code) {
        var verification = em.find(PhoneVerification.class, phone, LockModeType.PESSIMISTIC_WRITE);
        if (Objects.isNull(verification)
                || verification.getExpiresAt().isBefore(Instant.now())
                || verification.getAttempts() >= MAX_ATTEMPTS) {
            throw new InvalidCodeException("Код недействителен. Запросите новый");
        }
        if (!MessageDigest.isEqual(hash(phone, code).getBytes(StandardCharsets.UTF_8),
                verification.getCodeHash().getBytes(StandardCharsets.UTF_8))) {
            verification.setAttempts((short) (verification.getAttempts() + 1));
            throw new InvalidCodeException("Неверный код");
        }
        em.remove(verification);
    }

    private static String hash(String phone, String code) {
        try {
            var digest = MessageDigest.getInstance("SHA-256")
                    .digest((phone + ":" + code).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e); // SHA-256 есть в любой JVM
        }
    }
}
