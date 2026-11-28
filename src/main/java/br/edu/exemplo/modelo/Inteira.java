package br.edu.exemplo.modelo;

import java.math.BigDecimal;


// Ingresso INTEIRO: paga 100% do preço-base. Não tem benefício de entrada antecipada.

public class Inteira extends Ingresso 
{
    public Inteira(String id, String participanteNome, String participanteCpf) 
    {
        super(id, participanteNome, participanteCpf, null);
    }

    // Se eu errar o nome ou os parâmetros, o compilador reclama.
    @Override
    public BigDecimal calcularPreco(Evento evento, ModalidadeEvento modalidadeEvento) 
    {
        exigirDados(evento, modalidadeEvento);
        return arredondar(evento.getPrecoBase());              // P x 1,00
    }

    @Override
    public boolean permiteEntradaAntecipada() {
        return false;
    }

    @Override
    public String getNomeModalidade() {
        return "Inteira";
    }
}
