package house.kitchen.events;

import java.time.LocalDateTime;
import java.util.UUID;

public record KettleOffEvent(UUID kettleId,
                             String name,
                             LocalDateTime OffAt) {

}
