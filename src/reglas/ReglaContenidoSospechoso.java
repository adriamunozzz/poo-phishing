package reglas;

import java.util.ArrayList;
import java.util.List;
import modelo.Correo;
import modelo.Mensaje;
import modelo.Sms;

public class ReglaContenidoSospechoso implements ReglaDeteccion {
    private List<String> palabrasSospechosas;

    public ReglaContenidoSospechoso(){
        this.palabrasSospechosas = new ArrayList<>();
        this.palabrasSospechosas.add("urgente");
        this.palabrasSospechosas.add("contraseña");
        this.palabrasSospechosas.add("verificar");
        this.palabrasSospechosas.add("cuenta bloqueada");
        this.palabrasSospechosas.add("premio");
        this.palabrasSospechosas.add("malware");
    }

    public void añadirPalabra(String palabra){
        if (palabra == null || palabra.trim().equals("")){
            throw new IllegalArgumentException("La palabra sospechosa mo puede estar vacia");
        }
        this.palabrasSospechosas.add(palabra.trim().toLowerCase());
    }

    public boolean evaluar (Mensaje mensaje){
        if (mensaje == null){
            throw new IllegalArgumentException("El mensaje a evaluar no puede estar vacio");
        }

        String textoAnalizar = mensaje.getContenido().toLowerCase();

        if (mensaje instanceof Correo){
            Correo correo = (Correo) mensaje;
            textoAnalizar = textoAnalizar + " " + correo.getAsunto().toLowerCase();
        }

        for (String palabra : palabrasSospechosas){
            if (textoAnalizar.contains(palabra)){
                return true;
            }
        }
        if (mensaje instanceof Sms){
            Sms sms = (Sms) mensaje;
            if (sms.isTieneEnlaceAcortado()){
                return true;
            }
        }
        return false;
    }
    public String getNombre(){
        return "ReglaContenidoSospechoso";
    }
    
}
