package pe.nexosoftware.planilla360.notificacion.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import pe.nexosoftware.planilla360.boleta.BoletaApi;
import pe.nexosoftware.planilla360.compartido.excepcion.RecursoNoEncontradoException;
import pe.nexosoftware.planilla360.compartido.tenant.TenantContext;
import pe.nexosoftware.planilla360.empresa.EmpresaApi;
import pe.nexosoftware.planilla360.notificacion.mensajeria.CorreoBoleta;
import pe.nexosoftware.planilla360.notificacion.plantilla.PlantillaCorreo;

/**
 * Envía el aviso de boleta disponible y marca la boleta como enviada cuando el servidor de correo lo acepta. Si el
 * trabajador no tiene correo o los correos están apagados, lo registra y sigue.
 */
@Service
public class EnvioCorreoService {

    private static final Logger LOG = LoggerFactory.getLogger(EnvioCorreoService.class);

    /** Solo los datos que usa el aviso, en una única lectura. */
    private static final String SQL_FICHA = """
            SELECT e.id, e.apellidos || ', ' || e.nombres AS nombre_completo, e.email
              FROM empleado e
             WHERE e.id = :empleado
               AND e.tenant_id = :tenant
            """;

    private record Ficha(UUID id, String nombreCompleto, String email) {
    }

    private final ObjectProvider<JavaMailSender> correo;
    private final JdbcClient jdbc;
    private final EmpresaApi empresas;
    private final BoletaApi boletas;
    private final boolean habilitado;
    private final String remitente;
    private final PlantillaCorreo plantilla = PlantillaCorreo.cargar("templates/correo/boleta.html");

    public EnvioCorreoService(
            ObjectProvider<JavaMailSender> correo,
            JdbcClient jdbc,
            EmpresaApi empresas,
            BoletaApi boletas,
            @Value("${app.notificaciones.habilitadas:false}") boolean habilitado,
            @Value("${app.notificaciones.remitente:no-responder@planilla360.ejemplo.pe}") String remitente) {
        this.correo = correo;
        this.jdbc = jdbc;
        this.empresas = empresas;
        this.boletas = boletas;
        this.habilitado = habilitado;
        this.remitente = remitente;
    }

    public void enviarAvisoDeBoleta(CorreoBoleta aviso) {
        JavaMailSender enviador = correo.getIfAvailable();
        if (!habilitado || enviador == null) {
            LOG.info("Correos apagados: no se avisa de la boleta {}", aviso.boletaId());
            return;
        }
        Ficha ficha = leerFicha(aviso.empleadoId());
        if (ficha.email() == null || ficha.email().isBlank()) {
            LOG.warn("El trabajador {} no tiene correo: no se avisa de la boleta {}", ficha.id(), aviso.boletaId());
            return;
        }
        String empresa = empresas.buscarPorId(TenantContext.requerido()).map(e -> e.razonSocial()).orElse("Planilla360");
        String documento = "GRATIFICACION".equals(aviso.tipo()) ? "boleta de gratificación"
                : "CTS".equals(aviso.tipo()) ? "constancia de depósito de CTS" : "boleta de pago";
        String html = plantilla.renderizar(Map.of(
                "empresa", empresa,
                "nombre", ficha.nombreCompleto(),
                "documento", documento,
                "periodo", aviso.periodo()));
        String asunto = "Tu " + documento + " de " + aviso.periodo() + " está disponible";
        entregar(enviador, componer(enviador, ficha.email(), asunto, html), aviso.boletaId());
    }

    private MimeMessage componer(JavaMailSender enviador, String destinatario, String asunto, String html) {
        try {
            MimeMessage mensaje = enviador.createMimeMessage();
            MimeMessageHelper ayudante = new MimeMessageHelper(mensaje, false, StandardCharsets.UTF_8.name());
            ayudante.setFrom(remitente);
            ayudante.setTo(destinatario);
            ayudante.setSubject(asunto);
            ayudante.setText(html, true);
            return mensaje;
        } catch (MessagingException e) {
            throw new IllegalStateException("No se pudo armar el correo", e);
        }
    }

    private void entregar(JavaMailSender enviador, MimeMessage mensaje, UUID boletaId) {
        try {
            enviador.send(mensaje);
            boletas.marcarEnviada(boletaId);
        } catch (MailException e) {
            LOG.warn("No se pudo enviar el aviso de la boleta {}", boletaId, e);
        }
    }

    private Ficha leerFicha(UUID empleadoId) {
        return jdbc.sql(SQL_FICHA)
                .param("empleado", empleadoId)
                .param("tenant", TenantContext.requerido())
                .query((rs, n) -> new Ficha(
                        rs.getObject("id", UUID.class), rs.getString("nombre_completo"), rs.getString("email")))
                .optional()
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el trabajador del aviso."));
    }
}
