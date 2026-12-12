package house.kitchen.events;

import java.util.UUID;

public record KettleOnEvent(
        UUID kettleId,
        String name,
        double startTemperature,
        int secondsToBoil
) {}
