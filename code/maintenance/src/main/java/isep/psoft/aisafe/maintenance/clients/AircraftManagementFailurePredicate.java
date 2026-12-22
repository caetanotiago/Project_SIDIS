package isep.psoft.aisafe.maintenance.clients;

import isep.sidis.common.remote.RemoteServiceUnavailableException;
import org.springframework.web.server.ResponseStatusException;

import java.util.function.Predicate;

public class AircraftManagementFailurePredicate implements Predicate<Throwable> {

    @Override
    public boolean test(Throwable error) {
        if (error instanceof RemoteServiceUnavailableException) {
            return true;
        }
        return error instanceof ResponseStatusException status && status.getStatusCode().is5xxServerError();
    }
}
