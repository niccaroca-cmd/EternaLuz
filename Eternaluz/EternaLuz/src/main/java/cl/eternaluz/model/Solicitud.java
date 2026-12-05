package cl.eternaluz.model;

public class Solicitud {

    private int codigo;
    private Cliente cliente;
    private Fallecido fallecido;
    private ServicioFunerario servicio;
    private String paquete;
    private String fechaSolicitud;
    private String estado;

    public Solicitud(int codigo, Cliente cliente, Fallecido fallecido,
                     ServicioFunerario servicio, String paquete,
                     String fechaSolicitud, String estado) {
        this.codigo = codigo;
        this.cliente = cliente;
        this.fallecido = fallecido;
        this.servicio = servicio;
        this.paquete = paquete;
        this.fechaSolicitud = fechaSolicitud;
        this.estado = estado;
    }

    public Solicitud() {
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Fallecido getFallecido() {
        return fallecido;
    }

    public void setFallecido(Fallecido fallecido) {
        this.fallecido = fallecido;
    }

    public ServicioFunerario getServicio() {
        return servicio;
    }

    public void setServicio(ServicioFunerario servicio) {
        this.servicio = servicio;
    }

    public String getPaquete() {
        return paquete;
    }

    public void setPaquete(String paquete) {
        this.paquete = paquete;
    }

    public String getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(String fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "Solicitud{" +
                "codigo=" + codigo +
                ", cliente=" + cliente +
                ", fallecido=" + fallecido +
                ", servicio=" + servicio +
                ", paquete='" + paquete + '\'' +
                ", fechaSolicitud='" + fechaSolicitud + '\'' +
                ", estado='" + estado + '\'' +
                '}';
    }
}
