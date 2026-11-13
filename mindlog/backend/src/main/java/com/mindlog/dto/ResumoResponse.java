package com.mindlog.dto;

/**
 * Resumo de um período. Sem registros: emocaoMaisFrequente = null e intensidadeMedia = 0.
 */
public record ResumoResponse(
        long totalRegistros,
        String emocaoMaisFrequente,
        double intensidadeMedia
) {
}
