package br.edu.exemplo.modelo;

import java.math.BigDecimal;

//  PROMOCIONAL: preço-base com desconto percentual definido POR EVENTO.
//  preço = P x (1 - d/100)      onde P = preço-base e d = desconto (%)

public class Promocional extends Ingresso 
{

    private static final BigDecimal CEM = new BigDecimal("100");

    public Promocional(String id, String participanteNome, String participanteCpf) 
    {
        super(id, participanteNome, participanteCpf, null);
    }

    @Override
    public BigDecimal calcularPreco(Evento evento, ModalidadeEvento modalidadeEvento) 
    {
        exigirDados(evento, modalidadeEvento);

        // Percentual que o cliente PAGA: se o desconto é 20%, ele paga 80% (= 100 - 20).
        BigDecimal percentualPago =
                BigDecimal.valueOf(100 - modalidadeEvento.getDescontoPromocionalPercentual());

        // Multiplica primeiro e divide por 100 só no final, arredondando UMA vez.
        // (Arredondar em etapas intermediárias acumularia erros de centavos.)
        return evento.getPrecoBase()
                .multiply(percentualPago)
                .divide(CEM, ESCALA, ARREDONDAMENTO);
    }

    @Override
    public boolean permiteEntradaAntecipada() 
    {
        return false;
    }

    @Override
    public String getNomeModalidade() 
    {
        return "Promocional";
    }
}
