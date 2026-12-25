package reglas;

import modelo.Mensaje;

public interface ReglaDeteccion {
    boolean evaluar(Mensaje mensaje);
    String getNombre();
    
}
