package esprit.canditature;

import esprit.canditature.exception.RemoteResourceNotFoundException;
import esprit.canditature.exception.RemoteServiceUnavailableException;
import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 404 d'un microservice distant, levée par RemoteErrorDecoder (CANDIDAT ou JOB)
   // @ExceptionHandler(RemoteResourceNotFoundException.class)
    //public ProblemDetail remoteNotFound(RemoteResourceNotFoundException e) {
    //    return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
   // }
    @ExceptionHandler(RemoteResourceNotFoundException.class)
    public ProblemDetail remoteNotFound(RemoteResourceNotFoundException e) {

        System.out.println(">>> GLOBAL EXCEPTION HANDLER EXECUTE !");
        System.out.println(">>> Exception : " + e.getMessage());

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                e.getMessage()
        );
    }

    // 502/503/504 d'un microservice distant, levée par RemoteErrorDecoder -> 503
    @ExceptionHandler(RemoteServiceUnavailableException.class)
    public ProblemDetail remoteUnavailable(RemoteServiceUnavailableException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
    }

    // JSON distant illisible pour le DTO -> 502
    @ExceptionHandler(DecodeException.class)
    public ProblemDetail unreadable(DecodeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "Réponse distante illisible : " + e.getMessage());
    }

    // service arrêté ou connexion refusée -> 503
    @ExceptionHandler(RetryableException.class)
    public ProblemDetail unavailable(RetryableException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, "Microservice distant indisponible");
    }

    // autres erreurs Feign -> 503
    @ExceptionHandler(FeignException.class)
    public ProblemDetail feign(FeignException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, "Microservice distant indisponible : " + e.getMessage());
    }

    // filet de sécurité si la contrainte d'unicité SQL se déclenche (deux POST simultanés)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail duplicate(DataIntegrityViolationException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Candidature déjà existante pour ce couple candidat/job");
    }
}