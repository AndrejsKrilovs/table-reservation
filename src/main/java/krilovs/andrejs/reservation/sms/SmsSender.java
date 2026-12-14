package krilovs.andrejs.reservation.sms;

/** Отправка SMS. Номер получателя передаётся в международном формате: +37120000000. */
public interface SmsSender {
    /** @throws SmsSendException если сообщение не удалось отправить */
    void send(String to, String text);
}
