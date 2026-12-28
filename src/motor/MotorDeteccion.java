package motor;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import modelo.Alerta;
import modelo.Campana;
import modelo.EstadoAlerta;
import modelo.Historial;
import modelo.Mensaje;
import reglas.ReglaDeteccion;


public class MotorDeteccion { //analiza mensajes, genera alertas y agrupa campañas
    private List<ReglaDeteccion> reglas;
    private Historial<Mensaje> historialMensajes;
    private Historial<Alerta> historialAlertas;
    private Map<String, Campana> campanas; //para buscar una campaña por su código directamente
    private int contadorAlertas;

    public MotorDeteccion(){ //constructor
        this.reglas = new ArrayList<>(); //lista vacia de reglas
        this.historialMensajes = new Historial<>(); //historial vacio de mensajes
        this.historialAlertas = new Historial<>(); //historial vacio de alertas
        this.campanas = new HashMap<>();
        this.contadorAlertas = 1;//la primera será A-1
    }

    public void añadirRegla(ReglaDeteccion regla){
        if (regla == null){
            throw new IllegalArgumentException("La regla no puede ser nula");
        }
        this.reglas.add(regla); //añade la regla a la lista de reglas que se ejecutan sobre cada mensaje
    }

    public Alerta analizarMensaje(Mensaje mensaje){ //recibe el mensaje y lo pasa por todas las reglas
        //si salta alguna regla crea la alerta y la mete en su campaña
        if (mensaje == null){
            throw new IllegalArgumentException("El mensaje a analizar no puede estar vacio");
        }
        this.historialMensajes.agregar(mensaje); //aqui se guardan todos los mensajes que entran

        String reglasActivadas = ""; //para ir acumulando las reglas que saltan
        for(ReglaDeteccion regla : reglas){
            if (regla.evaluar(mensaje)){
                if(reglasActivadas.equals("")){ //si es la primera regla que salta se guarda solo su nombre
                    reglasActivadas = regla.getNombre();
                } else{
                    //si ya habia saltado otra antes se pega separada por una ,
                    reglasActivadas = reglasActivadas + " , " + regla.getNombre();
                }
            }
        }
        if (reglasActivadas.equals("")){
            return null;
        }
        String idAlerta = "A-" + contadorAlertas; //si saltó alguna regla se genera un id nuevo y se sube el contador
        contadorAlertas++;

        Alerta alerta = new Alerta(idAlerta, mensaje, reglasActivadas); //nace en estado pendiente 
        this.historialAlertas.agregar(alerta);

        String indicador = mensaje.getIndicador(); //se mira si el mensaje tenía id ya
        if (!indicador.equals("")) {
            Campana campana = this.campanas.get(indicador); //busca en el map si ya existe una campaña creada para ese id
            if (campana == null) { //es la primera alerta de esa campaña; se crea y se guarda en el map
                campana = new Campana(indicador);
                this.campanas.put(indicador, campana);
            }
            campana.añadirAlerta(alerta);
        }

        return alerta;
    }

    public Alerta buscarID(String idAlerta){ //busca una alerta por su id
        if (idAlerta == null || idAlerta.trim().equals("")){ //devuelve null si recibe null o texto vacio
            return null;
        }

        String buscado = idAlerta.trim();

        for (Alerta alerta : historialAlertas.obtener()) { //se recorren todas las alertas del historial
            if (alerta.getId().equalsIgnoreCase(buscado)) {
                return alerta; //cuando la encuentra la devuelve y corta el bucle
            }
        }
        return null;
    }

    //localiza alerta por su id y pide que ejecutre su revisión
    public void revisarAlerta(String idAlerta, String analista, EstadoAlerta nuevoEstado, String motivo) {
        Alerta alerta = buscarID(idAlerta); //se reutiliza el metodo de arriba para buscar la alerta
        if (alerta == null) { //si no existe ese id lanza erro para que main avise al user
            throw new IllegalArgumentException("No existe ninguna alerta con ID: " + idAlerta);
        }
        alerta.revisar(analista, nuevoEstado, motivo); //se delega el cambio de estado en la clase alerta
    }

    public EstadoAlerta obtenerEstadoCampana(String indicador) { //calcula el estado de una campaña
        //1º phishing - si hay aunque sea una confirmada - 2º pendiente - si no hay phishing pero queda alguna sin revisar
        // 3º falso positivo solo si todas han sido descartadas
        Campana campana = this.campanas.get(indicador);
        if (campana == null) {
            throw new IllegalArgumentException("No existe ninguna campaña con indicador: " + indicador);
        }

        boolean hayPendiente = false; //para recordar si ha habido alguna alerta pendiente 

        for (Alerta alerta : campana.getAlertas()) { //bucle for para todas las alertas de esta campaña
            if (alerta.getEstado() == EstadoAlerta.PHISHING) { //tiene prioridad.
                //si hay tan solo una alerta como phishing toda la campaña es phishing
                return EstadoAlerta.PHISHING; 
            }
            if (alerta.getEstado() == EstadoAlerta.PENDIENTE) { //si no es phishing se comprueba si sigue pendiente y se cambia el boolean
                hayPendiente = true;
            }
        }

        if (hayPendiente) { //si se acaba el for y el boolean está en true, la campaña sigue pendiente
            return EstadoAlerta.PENDIENTE;
        }
        return EstadoAlerta.FALSO_POSITIVO; //si no habia phishing ni pendiente todas son falso positivo
    }

    //getters
    public List<Mensaje> getMensajes() {
        return historialMensajes.obtener(); //devuelve copia de la lista de mensajes
    }

    public List<Alerta> getAlertas() {
        return historialAlertas.obtener(); //devuelve copia de la list de alertas
    }

    public List<Campana> getCampanas() {
        return new ArrayList<>(campanas.values()); //saca todos los objetos campaña del map sin las claves
        //y lo mete en una lista
    }

    public int getTotalMensajes() {
        return historialMensajes.total(); //devuelve los mensajes registrados totales
    }

    public int getTotalAlertas() {
        return historialAlertas.total(); //devuelve cuantas alertas se han generado
    }
}
