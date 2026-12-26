package com.example.inventory.security;

import com.example.inventory.entity.RefreshToken;
import com.example.inventory.entity.User;
import com.example.inventory.exception.InvalidRefreshTokenException;
import com.example.inventory.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class RefreshTokenService {
    private final RefreshTokenRepository tokenRepository;
private final Long refreshExpirationMs;

    public RefreshTokenService(@Value("${jwt.refresh-expiration-ms}") Long refreshExpirationMs,
            RefreshTokenRepository tokenRepository) {
        this.tokenRepository = tokenRepository;
        this.refreshExpirationMs = refreshExpirationMs;
    }


    @Transactional
    public RefreshToken createRefreshToken(User user){
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken( UUID.randomUUID().toString());
        refreshToken.setExpiresAt(Instant.now().plusMillis(refreshExpirationMs));
        refreshToken.setRevoked(false);
        return tokenRepository.save(refreshToken);

    }


    @Transactional
    public RefreshToken verifyAndRotate(String token){
        RefreshToken foundToken = tokenRepository.findByToken(token)
                .orElseThrow(()-> new InvalidRefreshTokenException("invalid refresh token"));

        if (foundToken.isRevoked() || foundToken.getExpiresAt().isBefore(Instant.now())){
            throw new InvalidRefreshTokenException("invalid refresh token");
        }
        foundToken.setRevoked(true);
        tokenRepository.save(foundToken);
       return createRefreshToken(foundToken.getUser());

    }

    @Transactional
    public void revoke(String token){
        RefreshToken foundToken = tokenRepository.findByToken(token)
                .orElseThrow(()-> new InvalidRefreshTokenException("invalid refresh token"));
        foundToken.setRevoked(true);
        tokenRepository.save(foundToken);
    }




}
