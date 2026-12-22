package isep.psoft.aisafe.maintenance.saga;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SagaCommandLogRepository extends JpaRepository<SagaCommandLog, String> {

    List<SagaCommandLog> findBySagaIdOrderByFirstReceivedAtAsc(String sagaId);
}
