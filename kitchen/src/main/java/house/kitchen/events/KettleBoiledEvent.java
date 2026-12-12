package house.kitchen.events;

import java.time.LocalDateTime;
import java.util.UUID;

public record KettleBoiledEvent(
        UUID kettleId,
        String name,
        double finalTemperature,
        LocalDateTime boiledAt
) {}