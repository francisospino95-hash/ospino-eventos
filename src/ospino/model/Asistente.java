
package ospino.model;

public final class Asistente {
    private final String codigo;
    private final String nombre;
    private final String apellidos;
    private final String correo;
    private final String telefono;
    private final String direccion;
    private final Ubicacion ubicacion;
    private final int eventoId;

    public Asistente(String codigo, String nombre, String apellidos, String correo,
                      String telefono, String direccion, Ubicacion ubicacion, int eventoId){
        this.codigo = codigo;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.correo = correo;
        this.telefono = telefono;
        this.direccion = direccion;
        this.ubicacion = ubicacion;
        this.eventoId = eventoId;
    }

    public String getCodigo(){ return codigo; }
    public String getNombre(){ return nombre; }
    public String getApellidos(){ return apellidos; }
    public String getCorreo(){ return correo; }
    public String getTelefono(){ return telefono; }
    public String getDireccion(){ return direccion; }
    public Ubicacion getUbicacion(){ return ubicacion; }
    public int getEventoId(){ return eventoId; }
    public double getCostoEntrada(){ return ubicacion.getCosto(); }

    @Override
    public String toString(){
        return nombre + " " + apellidos + " (" + codigo + ") - " + ubicacion
                + " S/." + getCostoEntrada() + " - evento " + eventoId;
    }
}
