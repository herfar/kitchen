package house.kitchen.repositories;

import house.kitchen.entities.Kettle;
import house.kitchen.entities.KettleState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface KettleRepository extends JpaRepository<Kettle, UUID> {

    Kettle getByName(String name);

    void deleteByNameAndCurrentTemperature(String name, double currentTemperature);

    void deleteByName(String name);

    Kettle getAllByState(KettleState state);

    List<Kettle> findAllByStateAndBoilFinishAtLessThanEqual(KettleState state, LocalDateTime now);

    List<Kettle> findAllByState(KettleState state);
}