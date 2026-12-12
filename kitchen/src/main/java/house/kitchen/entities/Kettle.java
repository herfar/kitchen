package house.kitchen.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "kettles")
@Getter
@Setter
@NoArgsConstructor
public class Kettle {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(name = "current_temperature")
    private double currentTemperature;

    @Column(name = "target_temperature")
    private double targetTemperature;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private KettleState state;

    @Column(name = "last_boiled_at")
    private LocalDateTime lastBoiledAt;

    @Column(name = "boil_finish_at")
    private LocalDateTime boilFinishAt;

    public Kettle(String name, double targetTemperature) {
        this.name = name;
        this.targetTemperature = targetTemperature;
        this.currentTemperature = 20.0; // Комнатная температура по умолчанию
        this.state = KettleState.IDLE;
    }
}