package modelos;

public class Persona {
    private String apellido1;
    private String apellido2;
    private String nombre;
    private String documento;

    public Persona(String apellido1, String apellido2, String nombre, String documento) {
        this.apellido1 = apellido1;
        this.apellido2 = apellido2;
        this.nombre = nombre;
        this.documento = documento;
    }

    public String getNombreCompleto() {
        return apellido1 + " " + apellido2 + " " + nombre;
    }

    public String getDocumento() {
        return documento;
    }

    public String escribeCSV() {
        return String.format("%s,%s,%s,%s", apellido1, apellido2, nombre, documento);
    }
    // Getters adicionales si los llegas a necesitar
    public String getApellido1() { return apellido1; }
    public String getApellido2() { return apellido2; }
    public String getNombre() { return nombre; }
}