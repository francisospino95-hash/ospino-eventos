
package ospino.model;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

public final class Evento {
    private final int id;
    private final String nombre;
    private final LocalDate fecha;
    private final String direccion;
    private final int capacidad;
    private final Categoria categoria;
    private final LocalTime horaIngreso;
    private final LocalTime horaSalida;
    private final boolean temporadaAlta;
    private final Expositor expositor;

    public Evento(int id, String nombre, LocalDate fecha, String direccion, int capacidad,
                  Categoria categoria, LocalTime horaIngreso, LocalTime horaSalida,
                  boolean temporadaAlta, Expositor expositor){
        this.id = id;
        this.nombre = nombre;
        this.fecha = fecha;
        this.direccion = direccion;
        this.capacidad = capacidad;
        this.categoria = categoria;
        this.horaIngreso = horaIngreso;
        this.horaSalida = horaSalida;
        this.temporadaAlta = temporadaAlta;
        this.expositor = expositor;
    }

    public int getId(){ return id; }
    public String getNombre(){ return nombre; }
    public LocalDate getFecha(){ return fecha; }
    public String getDireccion(){ return direccion; }
    public int getCapacidad(){ return capacidad; }
    public Categoria getCategoria(){ return categoria; }
    public LocalTime getHoraIngreso(){ return horaIngreso; }
    public LocalTime getHoraSalida(){ return horaSalida; }
    public boolean isTemporadaAlta(){ return temporadaAlta; }
    public Expositor getExpositor(){ return expositor; }

    public double getCosto(){ return categoria.getCosto(); }
    public Duration getDuracion(){ return Duration.between(horaIngreso, horaSalida); }

    public int getMes(){ return fecha.getMonthValue(); }
    public DayOfWeek getDiaSemana(){ return fecha.getDayOfWeek(); }

    public String trimestre(){
        return "Q" + Periodo.de(fecha).getTrimestre();
    }

    public Periodo getPeriodo(){
        return Periodo.de(fecha);
    }

    /** Dos eventos se traslapan si son el mismo día y sus horarios se cruzan. */
    public boolean seSolapaCon(Evento otro){
        if(!this.fecha.equals(otro.fecha)) return false;
        return this.horaIngreso.isBefore(otro.horaSalida) && otro.horaIngreso.isBefore(this.horaSalida);
    }

    /** Devuelve una copia del evento con un nuevo id, útil al actualizar en un repositorio. */
    public Evento conId(int nuevoId){
        return new Evento(nuevoId, nombre, fecha, direccion, capacidad, categoria,
                horaIngreso, horaSalida, temporadaAlta, expositor);
    }

    @Override
    public String toString(){
        return String.format("#%d %s | %s (%s) | %s-%s | cap:%d | %s S/.%.2f | expositor:%s | %s",
                id, nombre, fecha, getDiaSemana(), horaIngreso, horaSalida, capacidad,
                categoria, getCosto(), expositor != null ? expositor.getNombreCompleto() : "-", trimestre());
    }
}
