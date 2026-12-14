package krilovs.andrejs.reservation.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** Последний отправленный на телефон код подтверждения (хранится только хэш). Одна строка на телефон. */
@Entity
@Getter
@Setter
public class PhoneVerification {
    @Id
    @Column(length = 8)
    private String phone;

    @Column(nullable = false, length = 64)
    private String codeHash;

    @Column(nullable = false)
    private Instant sentAt;

    @Column(nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private short attempts;
}
