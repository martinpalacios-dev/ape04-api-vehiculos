package ec.edu.uta.venta_vehiculos_api.exception;

public class ApiError extends RuntimeException {
    public final int estado;
    public final String codigo;

    public ApiError(int estado, String codigo, String detalle) {
        super(detalle);
        this.estado = estado;
        this.codigo = codigo;
    }
}
