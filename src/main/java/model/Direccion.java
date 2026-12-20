package model;
//Representa una dirección física asociada a una persona.

public class Direccion {
    private String calle, ciudad, region;
    private int num;

    private static String sanitizar(String texto) {
        return texto == null ? "" : texto.replace(";", ",").trim();
    }

    //Constructor, construye una nueva dirección.
    public Direccion(String calle, int num, String ciudad, String region) {
        this.calle = sanitizar(calle);
        this.num = num;
        this.ciudad = sanitizar(ciudad);
        this.region = sanitizar(region);
    }
    //Getter
    public String getCalle() {return calle;}
    public String getCiudad() {return ciudad;}
    public String getRegion() {return region;}
    public int getNum() {return num;}

    //Setter
    public void setCalle(String calle) {
        this.calle = sanitizar(calle);}
    public void setCiudad(String ciudad) {
        this.ciudad = sanitizar(ciudad);}
    public void setRegion(String region) {
        this.region = sanitizar(region);}
    public void setNum(int num) {
        this.num = num;}

    //Genera To String para la dirección en formato legible
    @Override
    public String toString() {
        return calle + " " + num + "," + ciudad + ',' + region;
    }
}