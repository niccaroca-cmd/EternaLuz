
package cl.eternaluz.model;

    public class Cliente extends Persona {

        private String telefono;
        private String correo;


        public Cliente(String rut, String nombre, String apellido, int edad, String domicilio,
                       String telefono, String correo) {
            super(rut, nombre, apellido, edad, domicilio);
            this.telefono = telefono;
            this.correo = correo;
        }

        public Cliente() {
        }

        public String getTelefono() {
            return telefono;
        }

        public void setTelefono(String telefono) {
            this.telefono = telefono;
        }

        public String getCorreo() {
            return correo;
        }

        public void setCorreo(String correo) {
            this.correo = correo;
        }

        @Override
        public String toString() {
            return "Cliente{" +
                    "telefono='" + telefono + '\'' +
                    ", correo='" + correo + '\'' +
                    "} " + super.toString();
        }
    }