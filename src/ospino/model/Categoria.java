
package ospino.model;

public enum Categoria {
    PLATINUM(500), GOLD(350), SILVER(100);

    private final double costo;
    Categoria(double costo){ this.costo = costo; }
    public double getCosto(){ return costo; }
}
