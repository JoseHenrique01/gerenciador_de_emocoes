package com.mindlog.service;

import com.mindlog.dto.RegistroEmocaoRequest;
import com.mindlog.dto.RegistroEmocaoResponse;
import com.mindlog.dto.ResumoResponse;
import com.mindlog.exception.RegistroNaoEncontradoException;
import com.mindlog.mapper.RegistroEmocaoMapper;
import com.mindlog.model.Emocao;
import com.mindlog.model.RegistroEmocao;
import com.mindlog.repository.RegistroEmocaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RegistroEmocaoService {

    private static final LocalDateTime INICIO_DOS_TEMPOS = LocalDateTime.of(2000, 1, 1, 0, 0);

    private final RegistroEmocaoRepository repository;
    private final RegistroEmocaoMapper mapper;

    public RegistroEmocaoService(RegistroEmocaoRepository repository, RegistroEmocaoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<RegistroEmocaoResponse> listar(Emocao emocao, Integer dias) {
        return buscarRegistros(emocao, dias).stream()
                .map(mapper::paraResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RegistroEmocaoResponse buscarPorId(Long id) {
        return mapper.paraResponse(buscarOuFalhar(id));
    }

    @Transactional
    public RegistroEmocaoResponse criar(RegistroEmocaoRequest request) {
        RegistroEmocao registro = mapper.paraEntidade(request);
        return mapper.paraResponse(repository.save(registro));
    }

    @Transactional
    public RegistroEmocaoResponse atualizar(Long id, RegistroEmocaoRequest request) {
        RegistroEmocao registro = buscarOuFalhar(id);
        mapper.atualizarEntidade(registro, request);
        return mapper.paraResponse(registro);
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscarOuFalhar(id));
    }

    @Transactional(readOnly = true)
    public ResumoResponse resumir(Integer dias) {
        List<RegistroEmocao> registros = buscarRegistros(null, dias);

        String emocaoMaisFrequente = contarPorEmocao(registros).entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(entrada -> entrada.getKey().getNome())
                .orElse(null);

        double media = registros.stream()
                .mapToInt(RegistroEmocao::getIntensidade)
                .average()
                .orElse(0);

        return new ResumoResponse(registros.size(), emocaoMaisFrequente, arredondar(media));
    }

    private List<RegistroEmocao> buscarRegistros(Emocao emocao, Integer dias) {
        LocalDateTime inicio = calcularInicio(dias);
        if (emocao == null) {
            return repository.findByDataHoraGreaterThanEqualOrderByDataHoraDesc(inicio);
        }
        return repository.findByEmocaoAndDataHoraGreaterThanEqualOrderByDataHoraDesc(emocao, inicio);
    }

    // dias = 1 significa "hoje"; dias = 7, os últimos 7 dias contando com hoje; null, sem limite
    private LocalDateTime calcularInicio(Integer dias) {
        if (dias == null) {
            return INICIO_DOS_TEMPOS;
        }
        return LocalDate.now().minusDays(dias - 1L).atStartOfDay();
    }

    private Map<Emocao, Long> contarPorEmocao(List<RegistroEmocao> registros) {
        return registros.stream().collect(Collectors.groupingBy(
                RegistroEmocao::getEmocao,
                () -> new EnumMap<>(Emocao.class),
                Collectors.counting()));
    }

    private double arredondar(double valor) {
        return Math.round(valor * 10) / 10.0;
    }

    private RegistroEmocao buscarOuFalhar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException(id));
    }
}
