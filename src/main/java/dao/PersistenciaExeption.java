package dao;

public class PersistenciaExeption extends RuntimeException {
    public PersistenciaExeption(String message) {
        super(message);
    }
}
