package krilovs.andrejs.reservation.verification;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** POST /api/v1/verifications - отправить SMS с кодом на телефон (нужен для брони и отмены). */
@RestController
@RequestMapping("/verifications")
@RequiredArgsConstructor
public class VerificationController {
    private final VerificationService verifications;

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void send(@Valid @RequestBody CodeRequest request) {
        verifications.send(request.phone());
    }
}
