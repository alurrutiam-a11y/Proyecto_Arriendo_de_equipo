package dao;

public class PersistenciaExeption extends Exception {
    private static final long serialVersionUID = 1L;
    public PersistenciaExeption(String menssage) {
        super(menssage);
    }

    public PersistenciaExeption(String message, Throwable cause) {
        super(message, cause);
    }
}
