package br.edu.exemplo.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public class Venda 
{
    private final String id;
    private final Evento evento;
    private final ModalidadeEvento modalidadeEvento;
    private final String comprador;
    private final LocalDateTime dataHora;

    // Lista de tipo Ingresso (a classe abstrata): guarda Inteira, Meia, VIP e Promocional
    // misturadas. Isso é uma "coleção heterogênea" e é o que torna o polimorfismo útil.
    private final List<Ingresso> ingressos = new ArrayList<>();

    public Venda(String id, Evento evento, ModalidadeEvento modalidadeEvento,
                 String comprador, LocalDateTime dataHora) 
    {
        if (id == null || id.isBlank()) 
        {
            throw new IllegalArgumentException("O id da venda é obrigatório.");
        }
        if (evento == null) 
        {
            throw new IllegalArgumentException("A venda precisa de um evento.");
        }
        if (modalidadeEvento == null) 
        {
            throw new IllegalArgumentException("A venda precisa da configuração de modalidades do evento.");
        }
        // Garante que a configuração é mesmo DESTE evento
        if (!evento.getId().equals(modalidadeEvento.getEventoId())) 
        {
            throw new IllegalArgumentException("A modalidade informada não pertence ao evento da venda.");
        }
        if (comprador == null || comprador.isBlank())
        {
            throw new IllegalArgumentException("O nome do comprador é obrigatório.");
        }
        if (dataHora == null) 
        {
            throw new IllegalArgumentException("A data/hora da venda é obrigatória.");
        }

        this.id = id.trim().toUpperCase();   
        this.evento = evento;
        this.modalidadeEvento = modalidadeEvento;
        this.comprador = comprador.trim();
        this.dataHora = dataHora;
    }
    
    // o mesmo CPF pode aparecer em vendas diferentes, mas NÃO pode se
    // repetir entre os ingressos de uma mesma venda.
    
    // Capacidade, cota promocional e evento passado NÃO são conferidos aqui: dependem de
    // outras vendas e ficam no GerenciadorEventos.registrarVenda (que valida a venda inteira).
    public void adicionarIngresso(Ingresso ingresso) 
    {
        if (ingresso == null) 
        {
            throw new IllegalArgumentException("O ingresso não pode ser nulo.");
        }
        // anyMatch (Stream): true se ALGUM ingresso já tem esse CPF.
        boolean cpfRepetido = ingressos.stream()
                .anyMatch(i -> i.getParticipanteCpf().equals(ingresso.getParticipanteCpf()));
        if (cpfRepetido) {
            throw new IllegalArgumentException(
                    "O CPF " + ingresso.getParticipanteCpf() + " já consta nesta venda.");
        }
        ingressos.add(ingresso);
    }

    // Preço de UM ingresso desta venda.
    public BigDecimal precoDe(Ingresso ingresso) {
        return ingresso.calcularPreco(evento, modalidadeEvento);
    }

    public BigDecimal calcularValorTotal() {
        return ingressos.stream()
                .map(this::precoDe)                       // cada Ingresso vira o seu preço
                .reduce(BigDecimal.ZERO, BigDecimal::add) // soma todos
                .setScale(Ingresso.ESCALA, Ingresso.ARREDONDAMENTO);  // garante 2 casas mesmo se a lista for vazia
    }

    // getters
    public String getId()                       { return id; }
    public Evento getEvento()                   { return evento; }
    public ModalidadeEvento getModalidadeEvento() { return modalidadeEvento; }
    public String getComprador()                { return comprador; }
    public LocalDateTime getDataHora()          { return dataHora; }

    // Devolve uma visão SOMENTE LEITURA da lista.
    public List<Ingresso> getIngressos() {
        return Collections.unmodifiableList(ingressos);
    }

    @Override
    public String toString() {
        return "Venda [id=" + id + ", comprador=" + comprador + ", dataHora=" + dataHora
                + ", evento=" + evento.getId() + ", ingressos=" + ingressos.size() + "]";
    }
}
