package cl.eternaluz.model;

public class Fallecido extends Persona {

    private String fechaFallecimiento;
    private String lugarFallecimiento;

    public Fallecido(String rut, String nombre, String apellido, int edad, String domicilio,
                     String fechaFallecimiento, String lugarFallecimiento) {
        super(rut, nombre, apellido, edad, domicilio);
        this.fechaFallecimiento = fechaFallecimiento;
        this.lugarFallecimiento = lugarFallecimiento;
    }

    public Fallecido() {
    }

    public String getFechaFallecimiento() {
        return fechaFallecimiento;
    }

    public void setFechaFallecimiento(String fechaFallecimiento) {
        this.fechaFallecimiento = fechaFallecimiento;
    }

    public String getLugarFallecimiento() {
        return lugarFallecimiento;
    }

    public void setLugarFallecimiento(String lugarFallecimiento) {
        this.lugarFallecimiento = lugarFallecimiento;
    }

    @Override
    public String toString() {
        return "Fallecido{" +
                "fechaFallecimiento='" + fechaFallecimiento + '\'' +
                ", lugarFallecimiento='" + lugarFallecimiento + '\'' +
                "} " + super.toString();
    }
}