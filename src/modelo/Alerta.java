package modelo;

import java.time.LocalDateTime;

//alerta generada cunado el motor detecta un posible phishing

public class Alerta{
    private String id;
    private Mensaje mensaje; //mensaje que originó la alerta
    private EstadoAlerta estado;
    private String reglaAplicada; //nombre de la regla que detectó la alerta
    private String motivo;
    private String analista;
    private String fechaRevision;

    public Alerta(String id, Mensaje mensaje, String reglaAplicada){
        if (id == null || id.trim().equals("")){
            throw new IllegalArgumentException("El id no puede estar vacio");
        }
        if (mensaje == null){
            throw new IllegalArgumentException("La alerta tiene que estar asociada a un mensaje");
        }
        if(reglaAplicada == null || reglaAplicada.trim().equals("")){
            throw new IllegalArgumentException("La regla aplicada no puede estar vacía");

        }

        this.id = id.trim();
        this.mensaje = mensaje;
        this.estado = EstadoAlerta.PENDIENTE;
        this.reglaAplicada = reglaAplicada.trim();
        this.motivo = "";
        this.analista = "";
        this.fechaRevision = "";
    }

    public void revisar(String analista, EstadoAlerta nuevoEstado, String motivo){
        if (this.estado != EstadoAlerta.PENDIENTE){
            throw new IllegalArgumentException("La alerta no puede cambiar de estado, ya fue revisada");
        }
        if (nuevoEstado == null || nuevoEstado == EstadoAlerta.PENDIENTE){
            throw new IllegalArgumentException("El nuevo estado debe ser PHISHING o FALSO_POSITIVO");
        }
        if (analista == null || analista.trim().equals("")){
            throw new IllegalArgumentException("El analista no puede estar vacio");
        }
        if (motivo == null || motivo.trim().equals("")){
            throw new IllegalArgumentException("El motivo de revisión no puede estar vacio");
        }

        this.analista = analista.trim();
        this.estado = nuevoEstado;
        this.motivo = motivo.trim();
        this.fechaRevision = LocalDateTime.now().toString();

    }
    //getters
    public String getId(){
        return id;
    }
    public Mensaje getMensaje(){
        return mensaje;
    }
    public EstadoAlerta getEstado() {
        return estado;
    }
    public String getReglaAplicada() {
        return reglaAplicada;
    }
    public String getMotivo() {
        return motivo;
    }
    public String getAnalista() {
        return analista;
    }

    public String getFechaRevision() {
        return fechaRevision;
    }

    @Override
    public String toString(){
        String texto = "Alerta ID: " + id + " , Estado: " + estado + " , Regla Aplicada: " + reglaAplicada + " , mensaje: " + mensaje.getId();
        if (estado != EstadoAlerta.PENDIENTE){
            texto = texto + " Analista: " + analista + " , motivo: " + motivo + " , revisada: " + fechaRevision;
        }
        return texto;
    }
}