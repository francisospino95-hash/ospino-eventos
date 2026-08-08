
package ospino.model;

public final class Expositor {
    private final String codigo;
    private final String nombre;
    private final String apellidos;
    private final double sueldo;
    private final String correo;

    public Expositor(String codigo, String nombre, String apellidos, double sueldo, String correo){
        this.codigo = codigo;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.sueldo = sueldo;
        this.correo = correo;
    }

    public String getCodigo(){ return codigo; }
    public String getNombre(){ return nombre; }
    public String getApellidos(){ return apellidos; }
    public double getSueldo(){ return sueldo; }
    public String getCorreo(){ return correo; }

    public String getNombreCompleto(){
        return nombre + " " + apellidos;
    }

    @Override
    public String toString(){
        return getNombreCompleto() + " (" + codigo + ")";
    }
}
