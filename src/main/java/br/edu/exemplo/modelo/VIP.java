package br.edu.exemplo.modelo;

import java.math.BigDecimal;

// VIP: paga 150% do preço-base e tem direito à ENTRADA ANTECIPADA (até 60 minutos antes do início do evento).
public class VIP extends Ingresso {

    private static final BigDecimal FATOR = new BigDecimal("1.5");

    public VIP(String id, String participanteNome, String participanteCpf) {
        super(id, participanteNome, participanteCpf, null);
    }

    @Override
    public BigDecimal calcularPreco(Evento evento, ModalidadeEvento modalidadeEvento) {
        exigirDados(evento, modalidadeEvento);
        return arredondar(evento.getPrecoBase().multiply(FATOR));   // P x 1,5
    }

    @Override
    public boolean permiteEntradaAntecipada() {
        return true;
    }

    @Override
    public String getNomeModalidade() {
        return "VIP";
    }
}
