package house.kitchen.services;

import house.kitchen.entities.Kettle;
import house.kitchen.entities.KettleState;
import house.kitchen.events.KettleOffEvent;
import house.kitchen.events.KettleOnEvent;
import house.kitchen.requests.KettleRequest;
import house.kitchen.responses.KettleResponse;
import house.kitchen.repositories.KettleRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class KettleService {

    private final KettleRepository repository;

    private final KettleEventProducer kettleEventProducer;

    /**
     * Сохранить предмет
     * @param request
     * @return
     */
    public KettleResponse create(KettleRequest request) {
        Kettle kettle = new Kettle(request.name(), request.targetTemperature());
        Kettle saved = repository.save(kettle);
        return mapToResponse(saved);
    }

    /**
     * Включить предмет
     * @param request
     * @return
     */
    public KettleResponse itemTernsOn(KettleRequest request) {
        Kettle kettle = repository.getByName(request.name());

        kettle.setState(KettleState.HEATING);

        int heatingTime = calculateHeatingTime(
                kettle.getCurrentTemperature(),
                kettle.getTargetTemperature()
        );

        kettle.setBoilFinishAt(LocalDateTime.now().plusSeconds(heatingTime));
        repository.save(kettle);

        KettleOnEvent onEvent = new KettleOnEvent(
                kettle.getId(),
                kettle.getName(),
                kettle.getCurrentTemperature(),
                heatingTime
        );
        kettleEventProducer.sendKettleOnEvent(onEvent);

        return mapToResponse(kettle);
    }

    /**
     * Включить все предметы
     * @return
     */
    public void turnAllKettlesOn() {
        List<Kettle> kettles = repository.findAll();

        kettles.forEach(kettle -> {
            kettle.setState(KettleState.HEATING);
            repository.save(kettle);
        });
    }

    /**
     * Удалить предмет
     * @param name
     */
    public void deleteItem(String name) {
        repository.deleteByName(name);
    }

    /**
     * Удалить все предметы
     * @return
     */
    public List<KettleResponse> getAll() {
        return repository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private KettleResponse mapToResponse(Kettle kettle) {
        return new KettleResponse(
                kettle.getId(),
                kettle.getName(),
                kettle.getCurrentTemperature(),
                kettle.getTargetTemperature(),
                kettle.getState()
        );
    }

    @Transactional
    public void turnAllKettlesOff() {
        List<Kettle> heatingKettles = repository.findAllByState(KettleState.HEATING);

        for (Kettle kettle : heatingKettles) {
            kettle.setState(KettleState.IDLE);
            kettle.setBoilFinishAt(null);
            repository.save(kettle);

            kettleEventProducer.sendKettleOffEvent(new KettleOffEvent(
                    kettle.getId(),
                    kettle.getName(),
                    LocalDateTime.now()
            ));
        }
    }

    private int calculateHeatingTime(double currentTemp, double targetTemp) {
        double tempDiff = targetTemp - currentTemp;
        if (tempDiff <= 0) return 0;
        return (int) Math.ceil(tempDiff * 1.5);
    }
}