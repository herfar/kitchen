package house.kitchen.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record KettleRequest(
        @NotBlank(message = "Имя чайника не может быть пустым")
        String name,

        @Min(value = 30, message = "Температура не может быть ниже 30 градусов")
        double targetTemperature
) {}