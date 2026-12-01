package cl.elcaldero.el_caldero_backend.service;

import java.security.SecureRandom;
import java.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.time.OffsetDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import cl.elcaldero.el_caldero_backend.model.SesionRefresh;
import cl.elcaldero.el_caldero_backend.repository.SesionRefreshRepository;




@Service
public class SesionRefreshService {

    private final SesionRefreshRepository sesionRefreshRepository;

    @Value("${jwt.refresh-expiration}")
    private long expiracionRefresh;

    public SesionRefreshService(SesionRefreshRepository sesionRefreshRepository) {
        this.sesionRefreshRepository = sesionRefreshRepository;
    }

    private String generarRefreshToken() {
        SecureRandom secureRandom = new SecureRandom();
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String generarHash(String token) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] hash = messageDigest.digest(token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Error al generar el hash del token", e);
        }
    }

    public String crearSesion(Integer idUsuario) {
        String refreshToken = generarRefreshToken();

        SesionRefresh sesion = new SesionRefresh();

        sesion.setIdUsuario(idUsuario);
        sesion.setTokenHash(generarHash(refreshToken));
        sesion.setFechaExpiracion(
            OffsetDateTime.now().plusSeconds(expiracionRefresh / 1000)
        );
        sesion.setRevocado(false);

        sesionRefreshRepository.save(sesion);

        return refreshToken;
    }

    @Transactional
    public SesionRefresh validarSesion(String refreshToken) {
        String tokenHash = generarHash(refreshToken);

        SesionRefresh sesion = sesionRefreshRepository.findByTokenHash(tokenHash);

        if (sesion == null) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Refresh Token invalido"
            );
        }

        if (Boolean.TRUE.equals(sesion.getRevocado())) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Refresh Token revocado"
            );
        }

        if (!sesion.getFechaExpiracion().isAfter(OffsetDateTime.now())) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Refresh Token expirado"
            );
        }

        return sesion;
    }

    @Transactional
    public String renovarSesion(String refreshToken) {
        SesionRefresh sesion = validarSesion(refreshToken);

        sesion.setRevocado(true);
        sesionRefreshRepository.save(sesion);

        return crearSesion(sesion.getIdUsuario());
    }

    @Transactional
    public void revocarSesion(String refreshToken) {
        String tokenHash = generarHash(refreshToken);

        SesionRefresh sesion = sesionRefreshRepository.findByTokenHash(tokenHash);

        if (sesion != null && !Boolean.TRUE.equals(sesion.getRevocado())) {
            sesion.setRevocado(true);
            sesionRefreshRepository.save(sesion);
        }
    }

    @Transactional
    public void revocarSesionesUsuario(Integer idUsuario) {
        sesionRefreshRepository.revocarSesionesPorUsuario(idUsuario);
    }

    public Integer identificarUsuario(String refreshToken) {
        String tokenHash = generarHash(refreshToken);

        return sesionRefreshRepository.buscarIdUsuarioPorTokenHash(tokenHash);
    }
}