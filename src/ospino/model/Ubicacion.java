
package ospino.model;

public enum Ubicacion {
    PLATINUM("P", 250.50),
    GOLD("G", 150.50),
    VIP("V", 95.00);

    private final String codigo;
    private final double costo;

    Ubicacion(String codigo, double costo){
        this.codigo = codigo;
        this.costo = costo;
    }

    public String getCodigo(){ return codigo; }
    public double getCosto(){ return costo; }
}
