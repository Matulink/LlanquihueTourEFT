package model;
//Representa una dirección física asociada a una persona.

public class Direccion {
    private String calle, ciudad, region;
    private int num;

    //Constructor, construye una nueva dirección.
    public Direccion(String calle, int num, String ciudad, String region) {
        this.calle = calle;
        this.num = num;
        this.ciudad = ciudad;
        this.region = region;
    }
    //Getter
    public String getCalle() {return calle;}
    public String getCiudad() {return ciudad;}
    public String getRegion() {return region;}
    public int getNum() {return num;}

    //Setter
    public void setCalle(String calle) {
        this.calle = calle;}
    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;}
    public void setRegion(String region) {
        this.region = region;}
    public void setNum(int num) {
        this.num = num;}

    //Genera To String para la dirección en formato legible
    @Override
    public String toString() {
        return calle + " " + num + "," + ciudad + ',' + region;
    }
}