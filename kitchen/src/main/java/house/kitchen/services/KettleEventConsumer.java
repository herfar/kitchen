package house.kitchen.services;

import house.kitchen.events.KettleBoiledEvent;
import house.kitchen.events.KettleOffEvent;
import house.kitchen.events.KettleOnEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class KettleEventConsumer {

    private final EmailService emailService;
    private static final String EMAIL = "your@mail.ru";

    @KafkaListener(
            topics = "kettle-events",
            groupId = "kitchen-group",
            properties = {"spring.json.value.default.type=house.kitchen.events.KettleBoiledEvent"}
    )
    public void consumeKettleBoiledEvent(KettleBoiledEvent event) {
        log.info("Получено событие о закипании: {}", event);
        emailService.sendNotification(
                EMAIL,
                "Чайник вскипел!",
                "Ваш чайник '" + event.name() + "' достиг целевой температуры."
        );
    }

    @KafkaListener(
            topics = "kettle-on-event",
            groupId = "kitchen-group",
            properties = {"spring.json.value.default.type=house.kitchen.events.KettleOnEvent"}
    )
    public void consumeKettleOnEvent(KettleOnEvent event) {
        log.info("Получено событие о включении: {}", event);
        emailService.sendNotification(
                EMAIL,
                "Чайник включен",
                "Ваш чайник '" + event.name() + "' начал нагреваться. Ожидаемое время: "
                        + event.secondsToBoil() + " сек."
        );
    }

    @KafkaListener(
            topics = "kettle-off-event",
            groupId = "kitchen-group",
            properties = {"spring.json.value.default.type=house.kitchen.events.KettleOffEvent"}
    )
    public void consumeKettleOffEvent(KettleOffEvent event) {
        log.info("Получено событие о выключении: {}", event);
        emailService.sendNotification(
                EMAIL,
                "Чайник выключен",
                "Ваш чайник '" + event.name() + "' завершил работу."
        );
    }
}