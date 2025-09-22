package services;

import dao.Ids;
import enums.EstadoInscripcion;
import enums.TipoCheckIn;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/** Casos de uso: inscripción, credencial, check-in. */
public class InscripcionService {

    /** Crea inscripción (estado CREADA). */
    public Inscripcion crearInscripcion(Usuario usuario, Evento evento) {
        Objects.requireNonNull(usuario);
        Objects.requireNonNull(evento);
        return new Inscripcion(Ids.next(), usuario, evento, LocalDate.now());
    }

    /** Confirma inscripción y emite credencial con QR. */
    public void confirmarYGenerarCredencial(Inscripcion inscripcion) {
        inscripcion.setEstado(EstadoInscripcion.CONFIRMADA);
        var cred = new Credencial(Ids.next(),
                "QR-" + inscripcion.getId() + "-" + System.nanoTime(),
                LocalDate.now());
        inscripcion.setCredencial(cred);
    }

    /** Registra check-in al EVENTO. */
    public void checkInEvento(Inscripcion inscripcion) {
        var c = new CheckIn(Ids.next(), LocalDateTime.now(), TipoCheckIn.EVENTO, null);
        inscripcion.getCredencial().addCheckIn(c);
    }

    /** Registra check-in a una SESION específica. */
    public void checkInSesion(Inscripcion inscripcion, Sesion sesion) {
        var c = new CheckIn(Ids.next(), LocalDateTime.now(), TipoCheckIn.SESION, sesion);
        inscripcion.getCredencial().addCheckIn(c);
    }
}
