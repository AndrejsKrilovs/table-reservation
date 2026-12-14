package krilovs.andrejs.reservation.sms;

import krilovs.andrejs.reservation.config.AppConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

/**
 * Переменные окружения: TWILIO_ACCOUNT_SID, TWILIO_AUTH_TOKEN, TWILIO_FROM (номер или имя отправителя).
 * Если TWILIO_ACCOUNT_SID не задан, SMS только пишутся в лог (подходит для разработки).
 */
@Slf4j
@Configuration
public class SmsConfig {
    @Bean
    SmsSender smsSender(Environment env) {
        var sid = env.getProperty("TWILIO_ACCOUNT_SID");
        if (StringUtils.isBlank(sid)) {
            if (!AppConfig.isDev(env)) {
                log.warn("TWILIO_ACCOUNT_SID не задан: SMS не отправляются, коды подтверждения попадут только в лог");
            }
            return new LogSmsSender();
        }
        return new TwilioSmsSender(sid, env.getRequiredProperty("TWILIO_AUTH_TOKEN"), env.getRequiredProperty("TWILIO_FROM"));
    }
}
