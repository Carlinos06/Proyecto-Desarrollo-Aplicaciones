package com.corpaliv.auth.repository;

import com.corpaliv.auth.model.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    @Modifying
    @Query("update PasswordResetToken t set t.usadoEn = :now where t.usuario.id = :userId and t.usadoEn is null")
    int invalidateAllByUserId(@Param("userId") Long userId, @Param("now") Instant now);

    @Modifying
    @Query("delete from PasswordResetToken t where t.expiraEn < :cutoff or t.usadoEn < :cutoff")
    int deleteOldBefore(@Param("cutoff") Instant cutoff);
}
