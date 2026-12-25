package modelo;

import java.util.ArrayList;
import java.util.List;

//clase que almacena un historial ordenado 
public class Historial<T> {
    private List<T> elementos;

    public Historial(){
        this.elementos = new ArrayList<>();
    }
    public void agregar(T elemento){
        if (elemento == null){
            throw new IllegalArgumentException("No se puede añadir un elemento vacio ");
        }
        
    this.elementos.add(elemento);
    }

    public List<T> obtener() {
        return new ArrayList<>(elementos);
    }

    public int total(){
        return elementos.size();
    }

    public boolean vacio(){
        return elementos.isEmpty();
    }
    

}

