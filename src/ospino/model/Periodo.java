
package ospino.model;

import java.time.LocalDate;
import java.util.Objects;

public final class Periodo implements Comparable<Periodo> {
    private final int anio;
    private final int trimestre;

    public Periodo(int anio, int trimestre){
        this.anio = anio;
        this.trimestre = trimestre;
    }

    public static Periodo de(LocalDate fecha){
        int mes = fecha.getMonthValue();
        int t = (mes <= 3) ? 1 : (mes <= 6) ? 2 : (mes <= 9) ? 3 : 4;
        return new Periodo(fecha.getYear(), t);
    }

    public static Periodo parse(String texto){
        // formato esperado: 2020-Q3
        String[] partes = texto.split("-Q");
        int anio = Integer.parseInt(partes[0]);
        int t = Integer.parseInt(partes[1]);
        return new Periodo(anio, t);
    }

    public int getAnio(){ return anio; }
    public int getTrimestre(){ return trimestre; }

    @Override
    public int compareTo(Periodo otro){
        if(this.anio != otro.anio) return Integer.compare(this.anio, otro.anio);
        return Integer.compare(this.trimestre, otro.trimestre);
    }

    @Override
    public boolean equals(Object o){
        if(!(o instanceof Periodo)) return false;
        Periodo p = (Periodo) o;
        return anio == p.anio && trimestre == p.trimestre;
    }

    @Override
    public int hashCode(){
        return Objects.hash(anio, trimestre);
    }

    @Override
    public String toString(){
        return anio + "-Q" + trimestre;
    }
}
