package esprit.canditature.exception;

public class RemoteResourceNotFoundException extends RuntimeException {
    private final String service;

    public RemoteResourceNotFoundException(String service) {
        super("Ressource introuvable dans le microservice " + service);
        this.service = service;
    }

    public String getService() { return service; }
}