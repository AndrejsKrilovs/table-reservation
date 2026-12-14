package krilovs.andrejs.reservation.admin;

import jakarta.validation.Valid;
import krilovs.andrejs.reservation.reservation.ReservationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.TreeMap;

/**
 * GET /api/v1/admin/reservations?start=2026-11-21&end=2026-12-21 - брони за период (включительно), сгруппированные по дате
 * DELETE /api/v1/admin/reservations/{phone}/{date} - отменить бронь без кода из SMS
 */
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdminService adminService;

    @DeleteMapping("/reservations/{phone}/{date}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable String phone,
                       @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        adminService.cancel(phone, date);
    }

    @GetMapping("/reservations")
    public TreeMap<LocalDate, List<ReservationResponse>> showReservations(@Valid ReservationPeriodRequest period) {
        return adminService.showReservations(period.start(), period.end());
    }
}
