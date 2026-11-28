package br.edu.exemplo.modelo;

import java.math.BigDecimal;

// MEIA-ENTRADA: paga 50% do preço-base e EXIGE justificativa
public class MeiaEntrada extends Ingresso {

    private static final BigDecimal FATOR = new BigDecimal("0.5");

    public MeiaEntrada(String id, String participanteNome, String participanteCpf, String justificativa) 
    {
        // super(...) precisa ser a primeira linha do construtor, então não dá para
        // escrever um "if" antes dele. Passei a justificativa por um método
        // estático que lança a exceção se ela estiver vazia.
        super(id, participanteNome, participanteCpf, exigirJustificativa(justificativa));
    }

    private static String exigirJustificativa(String justificativa) 
    {
        if (justificativa == null || justificativa.isBlank()) 
        {
            throw new IllegalArgumentException(
                    "A meia-entrada exige justificativa (ex.: estudante, idoso).");
        }
        return justificativa;
    }

    @Override
    public BigDecimal calcularPreco(Evento evento, ModalidadeEvento modalidadeEvento) 
    {
        exigirDados(evento, modalidadeEvento);
        return arredondar(evento.getPrecoBase().multiply(FATOR));   // P x 0,5
    }

    @Override
    public boolean permiteEntradaAntecipada() 
    {
        return false;
    }

    @Override
    public String getNomeModalidade() 
    {
        return "Meia-entrada";
    }
}
