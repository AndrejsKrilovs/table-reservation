package krilovs.andrejs.reservation.sms;

import lombok.extern.slf4j.Slf4j;

/** Вместо отправки пишет SMS в лог. Используется, пока не заданы настройки провайдера (см. {@link SmsConfig}). */
@Slf4j
public class LogSmsSender implements SmsSender {
    @Override
    public void send(String to, String text) {
        log.info("SMS (не отправлено, режим заглушки) на {}: {}", to, text);
    }
}
