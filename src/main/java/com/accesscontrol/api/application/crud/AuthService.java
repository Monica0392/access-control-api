package com.accesscontrol.api.application.crud;

import com.accesscontrol.api.application.crud.support.StatusMapper;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.AuthUser;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.LoginRequest;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.LoginResponse;
import com.accesscontrol.api.domain.exception.DomainException;
import com.accesscontrol.api.infrastructure.persistence.entity.UsuarioEntity;
import com.accesscontrol.api.infrastructure.persistence.repository.ConjuntoJpaRepository;
import com.accesscontrol.api.infrastructure.persistence.repository.UsuarioJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioJpaRepository usuarioRepository;
    private final ConjuntoJpaRepository conjuntoRepository;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        UsuarioEntity user = usuarioRepository.findByCorreoIgnoreCase(request.correo())
                .orElseThrow(() -> new DomainException("Credenciales inválidas"));

        if (user.getPassword() == null || !user.getPassword().equals(request.password())) {
            throw new DomainException("Credenciales inválidas");
        }

        String[] names = StatusMapper.splitName(user.getNombre());
        String conjuntoId = user.getConjuntoId() != null ? user.getConjuntoId().toString() : "";
        String conjuntoNombre = "";
        if (user.getConjuntoId() != null) {
            conjuntoNombre = conjuntoRepository.findById(user.getConjuntoId())
                    .map(c -> c.getNombre() != null ? c.getNombre() : "")
                    .orElse("");
        }

        AuthUser authUser = new AuthUser(
                user.getId().toString(),
                names[0],
                names[1],
                nullToEmpty(user.getCorreo()),
                nullToEmpty(user.getRol()),
                conjuntoId,
                conjuntoNombre
        );
        return new LoginResponse("token-" + user.getId(), authUser);
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
