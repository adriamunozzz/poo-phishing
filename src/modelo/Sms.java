package modelo;

public class Sms extends Mensaje { //representa un mensaje recibido por sms
    // Atributo exclusivo de Sms: true si contiene un enlace acortado
    private boolean tieneEnlaceAcortado; 

    // Constructor: recibe los 5 datos comunes de Mensaje + el dato propio de Sms
    public Sms(String id, String remitente, String fechaHora, String contenido,
               String indicador, boolean tieneEnlaceAcortado) {

        // Llama primero al constructor de Mensaje para inicializar y validar los atributos heredados.
        super(id, remitente, fechaHora, contenido, indicador);
        this.tieneEnlaceAcortado = tieneEnlaceAcortado;
    }

    @Override
    public String getCanal() {
        return "SMS";// Identifica este objeto como canal SMS
    }

    public boolean isTieneEnlaceAcortado() {
        return tieneEnlaceAcortado;
    }

    @Override // Sobrescribe toString() reutilizando el del padre y añadiendo el campo específico de Sms.
    public String toString() {
        return super.toString() + " | EnlaceAcortado=" + tieneEnlaceAcortado;
    }
}
