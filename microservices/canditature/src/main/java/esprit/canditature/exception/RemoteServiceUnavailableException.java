package esprit.canditature.exception;

public class RemoteServiceUnavailableException extends RuntimeException {
    private final String service;

    public RemoteServiceUnavailableException(String service, String detail) {
        super("Microservice " + service + " indisponible : " + detail);
        this.service = service;
    }

    public String getService() { return service; }
}