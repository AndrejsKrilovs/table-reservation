package krilovs.andrejs.reservation.reservation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Параметры DELETE /api/v1/reservations/{phone}/{date}. Длина телефона совпадает с Customer. */
public record ReservationCancelRequest(
        @NotBlank(message = "Укажите телефон")
        @Pattern(regexp = "\\d{8}", message = "Телефон должен состоять из 8 цифр") String phone,
        @NotBlank(message = "Введите код из SMS")
        @Pattern(regexp = "\\d{6}", message = "Код состоит из 6 цифр") String code,
        @NotNull(message = "Выберите дату") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
}
