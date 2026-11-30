package com.AgriPecu.AgriPecu.domain;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Atividade rural, com o tipo de produção a que pertence e os nomes aceitos na API. */
public enum Atividade {
    COLHEITA(TipoProducao.AGRICULTURA, "colheita"),
    PLANTIO(TipoProducao.AGRICULTURA, "plantio"),
    ARAGEM(TipoProducao.AGRICULTURA, "aragem", "preparo do solo"),
    PULVERIZACAO(TipoProducao.AGRICULTURA, "pulverizacao"),
    PASTOREIO(TipoProducao.PECUARIA, "pasto", "pastoreio"),
    MANEJO(TipoProducao.PECUARIA, "confinamento", "manejo"),
    REPRODUCAO(TipoProducao.PECUARIA, "reproducao", "parto"),
    PRODUCAO_LEITE(TipoProducao.PECUARIA, "leite", "producao de leite");

    private final TipoProducao tipo;
    private final List<String> nomes;

    Atividade(TipoProducao tipo, String... nomes) {
        this.tipo = tipo;
        this.nomes = List.of(nomes);
    }

    public TipoProducao tipo() {
        return tipo;
    }

    /** Procura a atividade pelo nome entre as atividades do tipo informado. */
    public static Optional<Atividade> de(TipoProducao tipo, String texto) {
        if (texto == null) {
            return Optional.empty();
        }
        String normalizado = texto.toLowerCase(Locale.ROOT);
        return Arrays.stream(values())
                .filter(atividade -> atividade.tipo == tipo && atividade.nomes.contains(normalizado))
                .findFirst();
    }
}
