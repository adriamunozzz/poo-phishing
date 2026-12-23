package modelo;

public abstract class Mensaje{ //public: accesible desde cualquier parte del proyecto
    //abstract: solo puedes crear hijas, no puedes hacer new Mensaje();
    private String id;//private: nadie fuera de esta clase puede tocar el atributo directamente
    private String remitente; //correo/numero de quien envia
    private String fechaHora; //fecha y hora en que llegó el mensaje
    private String contenido; //texto del mensaje
    private String indicador; //codigo para agrupar alertas en campaña

    public Mensaje(String id, String remitente, String fechaHora, String contenido, String indicador) { 
        this.id = validarObligatorio(id, "id"); //atributo de la clase.
        this.remitente = validarObligatorio(remitente, "remitente");
        this.fechaHora = validarObligatorio(fechaHora, "fechaHora");
        this.contenido = validarObligatorio(contenido, "contenido");

        if (indicador == null) { //si el mensaje no pertenece a ninguna campaña no tiene indicador
            this.indicador = ""; //si llega vacio, se guarda "" como indicador
        } else {
            this.indicador = indicador.trim(); //si no llega vacio, se le quita espacios al principio y final
        }
    }

    private String validarObligatorio(String valor, String nombreCampo) {
        // Comprueba si el dato es null O si al quitarle los espacios queda vacío
        if (valor == null || valor.trim().equals("")) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' no puede estar vacío.");
            // Lanza una excepción para impedir crear mensajes rotos.
        }
        return valor.trim();
    }
    //Obliga a que todas las clases hijas programen su propia versión de getCanal()
    public abstract String getCanal();

    //GETTERS: permiten leer los atributos privados desde fuera sin dejar modificarlos
    public String getId(){
        return id;
    }
    public String getRemitente() {
        return remitente;
    }
    public String getFechaHora() {
        return fechaHora;
    }
    public String getContenido() {
        return contenido;
    }
    public String getIndicador() {
        return indicador;
    }

    @Override //avisa al compilador de que estamos sobrescribiendo el toString() que trae Java
    public String toString() {
        String textoIndicador;
        if (indicador.equals("")) {
            textoIndicador = "N/A";
        } else {
            textoIndicador = indicador;
        }

        return "[" + getCanal() + "] ID=" + id
                + " | Remitente=" + remitente
                + " | Indicador=" + textoIndicador;
    }
}

