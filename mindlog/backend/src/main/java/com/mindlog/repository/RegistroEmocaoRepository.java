package com.mindlog.repository;

import com.mindlog.model.Emocao;
import com.mindlog.model.RegistroEmocao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface RegistroEmocaoRepository extends JpaRepository<RegistroEmocao, Long> {

    List<RegistroEmocao> findByDataHoraGreaterThanEqualOrderByDataHoraDesc(LocalDateTime inicio);

    List<RegistroEmocao> findByEmocaoAndDataHoraGreaterThanEqualOrderByDataHoraDesc(
            Emocao emocao, LocalDateTime inicio);
}
