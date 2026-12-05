package cl.eternaluz.model;

public class ServicioSepultura extends ServicioFunerario {

    private String tipoSepultura;

    public ServicioSepultura(int codigo, String nombre, String descripcion, double precio,
                             String tipoSepultura) {
        super(codigo, nombre, descripcion, precio);
        this.tipoSepultura = tipoSepultura;
    }

    public ServicioSepultura() {
    }

    public String getTipoSepultura() {
        return tipoSepultura;
    }

    public void setTipoSepultura(String tipoSepultura) {
        this.tipoSepultura = tipoSepultura;
    }

    @Override
    public String toString() {
        return "ServicioSepultura{" +
                "tipoSepultura='" + tipoSepultura + '\'' +
                "} " + super.toString();
    }
}