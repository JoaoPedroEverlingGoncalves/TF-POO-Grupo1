package br.edu.exemplo.modelo;

// Guarda a configuração da modalidade PROMOCIONAL de UM evento.
// As quatro modalidades (inteira, meia, VIP, promocional) existem em todos os eventos.
// O que muda de evento para evento é só:
//  - o percentual de desconto da promocional (ex.: 20 = 20% de desconto);
//  - o limite de ingressos promocionais que podem ser vendidos (a "cota").
// Esses dois números vêm do arquivo modalidades_evento.csv.
// A ligação com o evento é feita pelo eventoId (é o mesmo id do Evento).
public class ModalidadeEvento 
{

    private final String eventoId;
    private final int descontoPromocionalPercentual;
    private final int limitePromocional;

    public ModalidadeEvento(String eventoId, int descontoPromocionalPercentual, int limitePromocional) 
    {

        if (eventoId == null || eventoId.isBlank()) 
        {
            throw new IllegalArgumentException("O id do evento é obrigatório.");
        }
        // desconto precisa estar entre 0 e 100 (%)
        if (descontoPromocionalPercentual < 0 || descontoPromocionalPercentual > 100) 
        {
            throw new IllegalArgumentException("O desconto promocional deve estar entre 0 e 100.");
        }
        // limite 0 é permitido: significa "este evento não vende promocionais"
        if (limitePromocional < 0) 
        {
            throw new IllegalArgumentException("O limite promocional não pode ser negativo.");
        }

        this.eventoId = eventoId.trim();
        this.descontoPromocionalPercentual = descontoPromocionalPercentual;
        this.limitePromocional = limitePromocional;
    }

    public String getEventoId()                     { return eventoId; }
    public int getDescontoPromocionalPercentual()   { return descontoPromocionalPercentual; }
    public int getLimitePromocional()               { return limitePromocional; }

    @Override
    public String toString() 
    {
        return "ModalidadeEvento [eventoId=" + eventoId
                + ", desconto=" + descontoPromocionalPercentual + "%"
                + ", limitePromocional=" + limitePromocional + "]";
    }
}
