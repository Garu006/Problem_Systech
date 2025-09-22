package run;

import dao.InMemoryDB;
import dao.Ids;
import models.*;
import enums.Rol;
import services.CertificacionService;
import services.InscripcionService;

import java.time.LocalDate;
import java.time.LocalTime;

/** Demo de punta a punta: inscribir, credencial, check-in y certificado. */
public class Main {
    public static void main(String[] args) {
        var db = new InMemoryDB();
        var inscSrv = new InscripcionService();
        var certSrv = new CertificacionService();

        // ====== Evento con sesiones y regla 70% ======
        Evento systech = new Evento(Ids.next(), "SYSTECH 2025",
                LocalDate.of(2025, 9, 10), "Olof Palme", 800);
        systech.setReglaCertificado(new ReglaCertificado(0.70));
        systech.addSesion(new Sesion(Ids.next(), "IA aplicada", LocalTime.of(9,0),  LocalTime.of(10,0), "Sala A"));
        systech.addSesion(new Sesion(Ids.next(), "Ciberseguridad", LocalTime.of(10,30), LocalTime.of(11,30), "Sala B"));
        systech.addSesion(new Sesion(Ids.next(), "Programación Avanzada", LocalTime.of(12,0), LocalTime.of(13,0), "Sala C"));
        db.save(systech);

        // ====== Usuario e inscripción ======
        Usuario ana = new Usuario(Ids.next(), "Ana López", "ana@correo.com", Rol.PARTICIPANTE);
        db.save(ana);

        var insAna = inscSrv.crearInscripcion(ana, systech);
        inscSrv.confirmarYGenerarCredencial(insAna);
        db.save(insAna);

        // ====== Check-ins (evento y sesiones) ======
        inscSrv.checkInEvento(insAna);
        // Asiste a 2 de 3 sesiones (66.6% -> NO_ELEGIBLE)
        inscSrv.checkInSesion(insAna, systech.getSesiones().get(0));
        inscSrv.checkInSesion(insAna, systech.getSesiones().get(1));

        // ====== Certificación ======
        var cert1 = certSrv.emitirSiElegible(insAna);
        db.save(cert1);
        System.out.println("Certificado 1: estado=" + cert1.getEstado());

        // Si asiste a la 3a sesión, ahora sí es elegible
        inscSrv.checkInSesion(insAna, systech.getSesiones().get(2));
        var cert2 = certSrv.emitirSiElegible(insAna);
        db.save(cert2);
        System.out.println("Certificado 2: estado=" + cert2.getEstado());
    }
}
