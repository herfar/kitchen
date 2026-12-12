package house.kitchen.services;

import house.kitchen.events.KettleBoiledEvent;
import house.kitchen.events.KettleOffEvent;
import house.kitchen.events.KettleOnEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@RequiredArgsConstructor
@Slf4j
public class KettleEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendKettleBoiledEvent(KettleBoiledEvent event) {
        log.info("Отправка события в Kafka: {}", event);
        kafkaTemplate.send("kettle-events", event.kettleId().toString(), event);
    }

    public void sendKettleOffEvent(KettleOffEvent offEvent) {
        log.info("Отправка события о завершении работы: {}", offEvent);
        kafkaTemplate.send("kettle-off-event", offEvent.kettleId().toString(), offEvent);
    }

    public void sendKettleOnEvent(KettleOnEvent onEvent) {
        log.info("Отправка события о включении: {}", onEvent);
        kafkaTemplate.send("kettle-on-event", onEvent.kettleId().toString(), onEvent);
    }
}

