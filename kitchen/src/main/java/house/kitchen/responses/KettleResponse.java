package house.kitchen.responses;

import house.kitchen.entities.KettleState;
import java.util.UUID;

public record KettleResponse(
        UUID id,
        String name,
        double currentTemperature,
        double targetTemperature,
        KettleState state
) {}