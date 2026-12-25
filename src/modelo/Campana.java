package modelo;

import java.util.ArrayList;
import java.util.List;

public class Campana{
    private String indicador;
    private List<Alerta> alertas;//lista que solo puede guardar objetos de tipo alerta
    //el <alerta> sirve para que no deje meter un string o un int por error

    public Campana(String indicador){
        if (indicador == null || indicador.trim().equals("")){
            throw new IllegalArgumentException("El indicador de la campaña no puede estar vacio");
        }
        this.indicador = indicador.trim();
        this.alertas = new ArrayList<>(); //se crea la lista vacia en memoria
        //si no se hiciese new ArrayList<>(), la variable alertas valdria null 
    }

    public void añadirAlerta(Alerta alerta){
        if (alerta == null){
            throw new IllegalArgumentException("No se puede añadir una alerta vacia");
        }
        this.alertas.add(alerta);
    }
    public String getID(){
        return indicador;
    }
    public List<Alerta> getAlertas(){
        return new ArrayList<>(alertas); //crea una copia independiente de la lista para proteger la original
    }

    @Override
    public String toString(){
        return "Campaña [" + indicador + "] - Total alertas: " + alertas.size();
    }
}