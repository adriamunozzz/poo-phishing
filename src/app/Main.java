package app;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;
import modelo.Alerta;
import modelo.Campana;
import modelo.Correo;
import modelo.EstadoAlerta;
import modelo.Mensaje;
import modelo.Sms;
import motor.MotorDeteccion;
import reglas.ReglaContenidoSospechoso;
import reglas.ReglaRemitente;

public class Main {
    public static void main(String[] args){
        Scanner teclado = new Scanner(System.in);
        MotorDeteccion motor = new MotorDeteccion();

        motor.añadirRegla(new ReglaContenidoSospechoso());
        motor.añadirRegla(new ReglaRemitente());

        boolean casosCargados = false;
        int opcion = -1;

        do {
            System.out.println("--DETECTOR DE PHISHING--");
            System.out.println(" 1. Cargar casos de prueba");
            System.out.println(" 2. Registrar y analizar nuevo mensaj ");
            System.out.println(" 3. Ver historial de mensajes");
            System.out.println(" 4. Ver historial de alertas");
            System.out.println(" 5. Revisar alerta");
            System.out.println(" 6. Ver campañas");
            System.out.println(" 0. Salir");
            System.out.print(" Selecciona una opcion: ");

            try{
                opcion = teclado.nextInt();
                teclado.nextLine();

                switch (opcion){
                    case 1:
                        if (casosCargados){
                            System.out.println(" Casos de prueba cargados ");
                        } else {
                            cargarCasosDePrueba(motor);
                            casosCargados = true;
                        }
                        break;
                    case 2:
                        registrarMensaje(teclado, motor);
                        break;

                    case 3:
                        mostrarMensajes(motor);
                        break;

                    case 4:
                        mostrarAlertas(motor);
                        break;

                    case 5:
                        revisarAlerta(teclado, motor);
                        break;

                    case 6:
                        mostrarCampanas(motor);
                        break;

                    case 0:
                        System.out.println(" Saliendo...");
                        break;

                    default:
                        System.out.println(" Tienes que elegir un numero entre 0 y 6 ");
                        break;
                }
            } catch (InputMismatchException e){
                System.out.println("Debes introducir un numero entero");
                teclado.nextLine();
            } catch (IllegalArgumentException e) {
                System.out.println("Error en los datos, " + e.getMessage());
            } catch (IllegalStateException e ){
                System.out.println("Operacion no permitida, " + e.getMessage());
            }

        } while (opcion != 0);
        teclado.close();

    }
    private static void cargarCasosDePrueba(MotorDeteccion motor){
        Mensaje m1 = new Correo("M-001", "alertas@banco-alerta.org", "2026-03-25 09:15", 
            "Es urgente verificar tu contraseña hoy mismo", "K1", "cuenta bloqueada",
        true);

        Mensaje m2 = new Sms("M-002", "+34600111222", "2026-10-30 09:20", "Accede aqui para reclamar tu acceso: bit.ly/3xFake",
            "K1", true);

        Mensaje m3 = new Correo("M-003", "envios@tienda-local.es", "2027-01-02 10:00", "Tu pedido ha salido del almacen",
            "", "Confirmacion de envio", false);

        Mensaje m4 = new Sms("M-004","+34699888777","2027-01-02 10:30",
                "Has ganado un premio exclusivo, confirma tus datos.","K2",
                false
        );

        Mensaje[] pruebas = {m1, m2, m3, m4};
        for (Mensaje m : pruebas){
            Alerta alerta = motor.analizarMensaje(m);
            if (alerta == null){
                System.out.println(" LIMPIO: " + m.getId() + " sin señales de phishing");
            } else {
                System.out.println(" ALERTA: " + alerta.getId() + " generada para " + m.getId());
            }
        }


    }
    private static void registrarMensaje(Scanner teclado, MotorDeteccion motor){
        System.out.print("Tipo de mensaje (1 = Correo, 2 = SMS): ");
        int tipo =  teclado.nextInt();
        teclado.nextLine();

        if (tipo != 1 && tipo != 2){
            throw new IllegalArgumentException("Debe ser 1 o 2");
        }

        System.out.print("ID del mensaje: ");
        String id = teclado.nextLine();
        System.out.print("Remitente: ");
        String remitente = teclado.nextLine();
        System.out.print("Fecha y hora: ");
        String fechaHora = teclado.nextLine();
        System.out.print("Contenido: ");
        String contenido = teclado.nextLine();
        System.out.print("Indicador de campaña (vacío si no tiene): ");
        String indicador = teclado.nextLine();

        Mensaje mensaje;
        if(tipo == 1){
            System.out.print("Asunto del correo: ");
            String asunto = teclado.nextLine();
            System.out.println("Tiene adjunto? (s/n)");
            boolean tieneAdjunto = teclado.nextLine().trim().toLowerCase().equals("s");
            mensaje = new Correo(id, remitente, fechaHora, contenido, indicador, asunto, tieneAdjunto);
        } else {
            System.out.print("Tiene enlace acortado? (s/n): ");
            boolean tieneEnlace = teclado.nextLine().trim().toLowerCase().equals("s");
            mensaje = new Sms(id, remitente, fechaHora, contenido, indicador, tieneEnlace);
        }

        Alerta alerta = motor.analizarMensaje(mensaje);
        if (alerta == null){
            System.out.println("Mensaje sin alerta de phishing registrado");
        } else {
            System.out.println("Alerta generada " + alerta);
        }
    }
    
    private static void mostrarMensajes(MotorDeteccion motor){
        List<Mensaje> mensajes = motor.getMensajes();
        if (mensajes.isEmpty()){
            System.out.println("No hay mensajes registrados todavia");
            return;
        }
        System.out.println("--HISTORIAL DE MENSAJES (" + motor.getTotalMensajes() + ")--");
        for (Mensaje m : mensajes){
            System.out.println(m);
        }
    }
    private static void mostrarAlertas(MotorDeteccion motor){
        List<Alerta> alertas = motor.getAlertas();
        if (alertas.isEmpty()){
            System.out.println("No hay alertas guardadas todavia");
            return;
        }
        System.out.println("--HISTORIAL DE ALERTAS (" + motor.getTotalAlertas() + ")--");
        for (Alerta a : alertas){
            System.out.println(a);
        }
    }

    private static void revisarAlerta(Scanner teclado, MotorDeteccion motor){
        System.out.println("ID de la alerta a revisar: ");
        String idAlerta = teclado.nextLine();

        System.out.print("Nombre del analista: ");
        String analista = teclado.nextLine();

        System.out.print("Clasificación (1 = PHISHING, 2 = FALSO_POSITIVO): ");
        int eleccion = teclado.nextInt();
        teclado.nextLine();

        EstadoAlerta nuevoEstado;
        if (eleccion == 1){
            nuevoEstado = EstadoAlerta.PHISHING;
        } else if (eleccion == 2){
            nuevoEstado = EstadoAlerta.FALSO_POSITIVO;
        } else {
            throw new IllegalArgumentException(" Usa 1 o 2");
        }

        System.out.print("Motivo de la decision: ");
        String motivo = teclado.nextLine();

        motor.revisarAlerta(idAlerta, analista, nuevoEstado, motivo);
        System.out.println(" Alerta: " + idAlerta + " actualizada a " + nuevoEstado);
    }

    private static void mostrarCampanas(MotorDeteccion motor){
        List<Campana> campanas = motor.getCampanas();
        if (campanas.isEmpty()){
            System.out.println("No hay campañas registradas todavia");
            return;
        }
        System.out.println("--CAMPAÑAS AGRUPADAS--");
        for (Campana c : campanas){
            EstadoAlerta estadoGlobal = motor.obtenerEstadoCampana(c.getID());
            System.out.println(c + " Estado global= " + estadoGlobal);
            for( Alerta a : c.getAlertas()){
                System.out.println("  --> " + a);
            }
        }
    }

}

