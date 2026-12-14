package krilovs.andrejs.reservation.verification;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Тело POST /api/v1/verifications. */
public record CodeRequest(
        @NotBlank(message = "Укажите телефон")
        @Pattern(regexp = "\\d{8}", message = "Телефон должен состоять из 8 цифр") String phone) {
}
