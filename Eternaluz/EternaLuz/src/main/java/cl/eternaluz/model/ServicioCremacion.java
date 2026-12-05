package cl.eternaluz.model;

public class ServicioCremacion extends ServicioFunerario {

    private String tipoCremacion;

    public ServicioCremacion(int codigo, String nombre, String descripcion, double precio,
                             String tipoCremacion) {
        super(codigo, nombre, descripcion, precio);
        this.tipoCremacion = tipoCremacion;
    }

    public ServicioCremacion() {
    }

    public String getTipoCremacion() {
        return tipoCremacion;
    }

    public void setTipoCremacion(String tipoCremacion) {
        this.tipoCremacion = tipoCremacion;
    }

    @Override
    public String toString() {
        return "ServicioCremacion{" +
                "tipoCremacion='" + tipoCremacion + '\'' +
                "} " + super.toString();
    }
}