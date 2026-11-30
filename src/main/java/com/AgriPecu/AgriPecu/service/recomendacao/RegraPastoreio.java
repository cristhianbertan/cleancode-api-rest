package com.AgriPecu.AgriPecu.service.recomendacao;

import com.AgriPecu.AgriPecu.client.CondicaoClimatica;
import com.AgriPecu.AgriPecu.domain.Atividade;
import com.AgriPecu.AgriPecu.domain.FaixaTemperatura;
import org.springframework.stereotype.Component;

@Component
public class RegraPastoreio implements RegraRecomendacao {

    private static final FaixaTemperatura FAIXA_IDEAL = FaixaTemperatura.fechada(18, 28);
    private static final double LIMITE_ESTRESSE_TERMICO = 32;

    @Override
    public Atividade atividade() {
        return Atividade.PASTOREIO;
    }

    @Override
    public String recomendar(CondicaoClimatica clima) {
        double temperatura = clima.temperatura();
        if (FAIXA_IDEAL.contem(temperatura)) {
            return "Temperatura ideal para pastoreio.";
        }
        if (temperatura > LIMITE_ESTRESSE_TERMICO) {
            return "Temperatura alta. Estresse térmico possível. Reforçar hidratação.";
        }
        return "Temperatura fora do ideal para pastoreio.";
    }
}
