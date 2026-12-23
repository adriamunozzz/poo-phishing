package modelo;

public class Correo extends Mensaje { //representa un mensaje recibido por correo
    // Atributos exclusivos de Correo
    private String asunto;
    private boolean tieneAdjunto;

    /// recibe los 5 datos del padre (Mensaje) + los 2 propios de Correo
    public Correo(String id, String remitente, String fechaHora, String contenido,
                  String indicador, String asunto, boolean tieneAdjunto) {
        //llama al constructor de Mensaje para guardar y validar los 5 datos comunes.
        super(id, remitente, fechaHora, contenido, indicador);

        if (asunto == null) {
            this.asunto = "";
        } else {
            this.asunto = asunto.trim();
        }
        this.tieneAdjunto = tieneAdjunto;
    }

    @Override //Sobrescribe el método abstracto getCanal() que exigía Mensaje
    public String getCanal() {
        return "CORREO"; // Identifica este objeto como canal de correo electrónico.
    }

    public String getAsunto() {
        return asunto;
    }

    public boolean isTieneAdjunto() {
        return tieneAdjunto;
    }

    @Override
    public String toString() {
        return super.toString() + " | Asunto=" + asunto + " | Adjunto=" + tieneAdjunto;
        // "super.toString()" reutiliza lo que ya montó Mensaje se le pegam al final el asunto y si tiene adjunto.
    }
}