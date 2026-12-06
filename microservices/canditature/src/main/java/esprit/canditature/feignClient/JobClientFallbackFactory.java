
package esprit.canditature.feignClient;

import esprit.canditature.dto.JobDto;
import esprit.canditature.exception.RemoteResourceNotFoundException;
import esprit.canditature.exception.RemoteServiceUnavailableException;
import feign.codec.DecodeException;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class JobClientFallbackFactory implements FallbackFactory<JobClient> {

    @Override
    public JobClient create(Throwable cause) {

        System.out.println(">>> FALLBACK JOB EXECUTE !");
        System.out.println(">>> Cause : " + cause.getMessage());

        return id -> {

            // Ne pas transformer les erreurs métier en fallback
            RemoteResourceNotFoundException notFound =
                    findCause(cause, RemoteResourceNotFoundException.class);

            if (notFound != null) {
                throw notFound;
            }

            RemoteServiceUnavailableException unavailable =
                    findCause(cause, RemoteServiceUnavailableException.class);

            if (unavailable != null) {
                throw unavailable;
            }

            DecodeException decode =
                    findCause(cause, DecodeException.class);

            if (decode != null) {
                throw decode;
            }

            // Fallback uniquement pour les autres erreurs
            System.out.println(">>> JOB indisponible : activation du fallback");

            return new JobDto(
                    null,
                    "JOB indisponible",
                    null,
                    false,
                    null,
                    null
            );
        };
    }

    private <T extends Throwable> T findCause(
            Throwable throwable, Class<T> type) {

        while (throwable != null) {
            if (type.isInstance(throwable)) {
                return type.cast(throwable);
            }

            throwable = throwable.getCause();
        }

        return null;
    }
}
