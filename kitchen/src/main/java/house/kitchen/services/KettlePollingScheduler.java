package house.kitchen.services;

import house.kitchen.entities.Kettle;
import house.kitchen.entities.KettleState;
import house.kitchen.events.KettleBoiledEvent;
import house.kitchen.events.KettleOffEvent;
import house.kitchen.repositories.KettleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class KettlePollingScheduler {

    private final KettleRepository repository;
    private final KettleEventProducer producer;

    @Scheduled(fixedDelay = 5000)
    public void checkBoiledKettles() {
        LocalDateTime now = LocalDateTime.now();

        List<Kettle> readyKettles = repository.findAllByStateAndBoilFinishAtLessThanEqual(
                KettleState.HEATING, now
        );

        for (Kettle kettle : readyKettles) {
            kettle.setState(KettleState.BOILED);
            kettle.setBoilFinishAt(null);
            repository.save(kettle);

            log.info("Чайник {} вскипел!", kettle.getName());

            // 2. Отправляем события
            producer.sendKettleBoiledEvent(new KettleBoiledEvent(
                    kettle.getId(), kettle.getName(),
                    kettle.getTargetTemperature(), LocalDateTime.now()
            ));

            producer.sendKettleOffEvent(new KettleOffEvent(
                    kettle.getId(), kettle.getName(), LocalDateTime.now()
            ));

            log.info("События для {} отправлены", kettle.getName());
        }
    }
}