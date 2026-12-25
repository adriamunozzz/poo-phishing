package reglas;

import java.util.ArrayList;
import java.util.List;
import modelo.Mensaje;

public class ReglaRemitente implements ReglaDeteccion {
    private List<String> remitentesSospechosos;

    public ReglaRemitente(){
        this.remitentesSospechosos = new ArrayList<>();
        this.remitentesSospechosos.add("@phishing.com");
        this.remitentesSospechosos.add("@soporte-falso.net");
        this.remitentesSospechosos.add("@banco-alerta.org");
        this.remitentesSospechosos.add("@example.com");
    }
    
    public void agregarRemitenteSospechoso(String patron) {
        if (patron == null || patron.trim().equals("")) {
            throw new IllegalArgumentException("El patrón de remitente no puede estar vacío.");
        }
        this.remitentesSospechosos.add(patron.trim().toLowerCase());
    }

    public boolean evaluar(Mensaje mensaje) {
        if (mensaje == null) {
            throw new IllegalArgumentException("El mensaje a evaluar no puede ser nulo.");
        }

        String remitente = mensaje.getRemitente().toLowerCase();

        for (String sospechoso : remitentesSospechosos) {
            if (remitente.contains(sospechoso)) {
                return true;
            }
        }

        return false;
    }

    public String getNombre(){
        return "ReglaRemitente";
    }
}
