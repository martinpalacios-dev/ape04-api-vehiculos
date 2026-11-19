package ec.edu.uta.venta_vehiculos_api.controller;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ec.edu.uta.venta_vehiculos_api.dto.TokenResponse;
import ec.edu.uta.venta_vehiculos_api.model.UsuarioApi;
import ec.edu.uta.venta_vehiculos_api.security.JwtService;
import ec.edu.uta.venta_vehiculos_api.service.UsuarioApiService;

@RestController
@RequestMapping("/oauth")
public class AuthController {

    private final JwtService jwtService;
    private final UsuarioApiService usuarioApiService;

    @Value("${app.security.client-id}")
    private String clientId;

    @Value("${app.security.client-secret}")
    private String clientSecret;

    public AuthController(JwtService jwtService,
                          UsuarioApiService usuarioApiService) {
        this.jwtService = jwtService;
        this.usuarioApiService = usuarioApiService;
    }

    // POST /oauth/token
    @PostMapping("/token")
    public ResponseEntity<?> token(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)
            String authorization,

            @RequestParam("grant_type") String grantType,
            @RequestParam("username") String username,
            @RequestParam("password") String password,

            @RequestParam(value = "idapli", required = false) String idapli) {

        // 1. Validar el cliente (Basic Auth)
        if (!clienteSeguro(authorization)) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "success", false,
                            "mensaje", "Cliente no autorizado"));
        }

        // 2. Validar grant_type
        if (!"password".equals(grantType)) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "success", false,
                            "mensaje", "grant_type no soportado"));
        }

        // 3. Validar usuario y contraseña contra la base de datos
        UsuarioApi usuario;
        try {
            usuario = usuarioApiService.autenticar(username, password);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "success", false,
                            "mensaje", "Usuario o contraseña incorrectos"));
        }

        String scope = "vehiculos";
        String idAplicacion = idapli == null ? "92" : idapli;

        String accessToken = jwtService.generarAccessToken(
                username, idAplicacion, scope, usuario.getRol());

        String refreshToken = jwtService.generarRefreshToken(
                username, idAplicacion, scope, usuario.getRol());

        TokenResponse respuesta = new TokenResponse(
                accessToken,
                "bearer",
                refreshToken,
                jwtService.getAccessTokenExpiresInSeconds(),
                scope);

        return ResponseEntity.ok(respuesta);
    }

    // Archivo 25: si el Basic viene mal formado (Base64 inválido),
    // responde false (401) en vez de lanzar la excepción.
    private boolean clienteSeguro(String authorization) {
        try {
            return clienteValido(authorization);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private boolean clienteValido(String authorization) {

        if (authorization == null || !authorization.startsWith("Basic ")) {
            return false;
        }

        String base64 = authorization.substring(6);

        String credenciales = new String(
                Base64.getDecoder().decode(base64),
                StandardCharsets.UTF_8);

        String[] partes = credenciales.split(":", 2);

        if (partes.length != 2) {
            return false;
        }

        return clientId.equals(partes[0]) && clientSecret.equals(partes[1]);
    }
}