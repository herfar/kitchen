package house.kitchen.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    private static final String FROM_EMAIL = "autobox@yandex.ru";

    /**
     * Универсальный метод для отправки уведомлений.
     * @param to Кому отправляем
     * @param subject Тема письма
     * @param text Текст письма
     */
    public void sendNotification(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(FROM_EMAIL);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);

        try {
            mailSender.send(message);
            log.info("Письмо '{}' успешно отправлено на {}", subject, to);
        } catch (Exception e) {
            log.error("Не удалось отправить письмо на {}", to, e);
        }
    }
}