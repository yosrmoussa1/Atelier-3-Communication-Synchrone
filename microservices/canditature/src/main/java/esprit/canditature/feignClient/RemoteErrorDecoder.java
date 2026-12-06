package esprit.canditature.feignClient;

import esprit.canditature.exception.RemoteResourceNotFoundException;
import esprit.canditature.exception.RemoteServiceUnavailableException;
import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.stereotype.Component;

@Component
public class RemoteErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        // methodKey ressemble à "JobClient#findById(Long)"
        String service = methodKey.startsWith("JobClient") ? "JOB"
                : methodKey.startsWith("CandidatClient") ? "CANDIDAT"
                : "INCONNU";

        int status = response.status();
        if (status == 404) {
            return new RemoteResourceNotFoundException(service);
        }
        if (status == 503 || status == 502 || status == 504) {
            return new RemoteServiceUnavailableException(service, "HTTP " + status);
        }
        // autres erreurs : comportement par défaut de Feign
        return defaultDecoder.decode(methodKey, response);
    }
}