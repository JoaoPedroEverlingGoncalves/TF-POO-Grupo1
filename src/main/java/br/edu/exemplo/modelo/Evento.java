package br.edu.exemplo.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;


//  Representa um evento
//  Regras do enunciado que a classe garante:
//   - o evento tem id, título, descrição, data, horário, local, capacidade e preço-base;
//   - o evento não pode ser editado depois de criado -> todos os atributos são final
//     e só existem getters (não existem setters).
//   - dados absurdos (capacidade <= 0, preço negativo...) são recusados já no construtor,
//     ou seja, é impossível existir um Evento inválido na memória.
 
public class Evento 
{

    // "final" = o valor é definido uma vez, no construtor, e nunca mais muda.
    private final String id;
    private final String titulo;
    private final String descricao;
    private final LocalDate data;
    private final String local;
    private final int capacidade;
    private final BigDecimal precoBase;   // BigDecimal e não double, porque double erra em dinheiro (0.1 + 0.2 != 0.3)
    private final LocalTime horarioInicio;

    public Evento(String id, String titulo, String descricao, LocalDate data,
                  String local, int capacidade, BigDecimal precoBase,
                  LocalTime horarioInicio) 
        {

        // Validações: se algo estiver errado, a classe lança exceção e o objeto NÃO é criado
        if (id == null || id.isBlank()) 
        { // .isBlanck recusa texto não informado, vazio ou só com espaços
            throw new IllegalArgumentException("O id do evento é obrigatório.");
        }
        if (titulo == null || titulo.isBlank()) 
        { 
            throw new IllegalArgumentException("O título do evento é obrigatório.");
        }
        if (data == null) 
        {
            throw new IllegalArgumentException("A data do evento é obrigatória.");
        }
        if (horarioInicio == null) 
        {
            throw new IllegalArgumentException("O horário de início do evento é obrigatório.");
        }
        if (local == null || local.isBlank()) 
        {
            throw new IllegalArgumentException("O local do evento é obrigatório.");
        }
        if (capacidade <= 0) 
        {                                   
            throw new IllegalArgumentException("A capacidade deve ser maior que zero.");
        }
        if (precoBase == null || precoBase.signum() < 0) 
        { // signum() < 0 significa "negativo"
            throw new IllegalArgumentException("O preço-base não pode ser negativo.");
        }

        // trim() tira espaços sobrando no começo/fim
        this.id = id.trim();
        this.titulo = titulo.trim();
        this.descricao = (descricao == null) ? "" : descricao.trim();
        this.data = data;
        this.local = local.trim();
        this.capacidade = capacidade;
        this.precoBase = precoBase;
        this.horarioInicio = horarioInicio;
    }

    // Escolhemos comparar DATA + HORÁRIO DE INÍCIO com o momento atual.
    // Assim, um evento que acontece hoje às 20h ainda aceita vendas às 15h,
    // mas deixa de aceitar depois das 20h.

    // Junta data + horário num único instante (ex.: 2026-12-05T14:00).
    public LocalDateTime getInicio() {
        return LocalDateTime.of(data, horarioInicio);
    }

    // true se o evento já começou/aconteceu, considerando o momento atual.
    public boolean isPassado() {
        return isPassado(LocalDateTime.now());
    }

    // true se o evento começou antes de "referencia" (permite testar com qualquer data, sem depender do relógio).
    public boolean isPassado(LocalDateTime referencia) {
        return getInicio().isBefore(referencia);
    }

    // getters
    public String getId()                { return id; }
    public String getTitulo()            { return titulo; }
    public String getDescricao()         { return descricao; }
    public LocalDate getData()           { return data; }
    public String getLocal()             { return local; }
    public int getCapacidade()           { return capacidade; }
    public BigDecimal getPrecoBase()     { return precoBase; }
    public LocalTime getHorarioInicio()  { return horarioInicio; }

    @Override
    public String toString() {
        return "Evento [id=" + id + ", titulo=" + titulo + ", data=" + data
                + " " + horarioInicio + ", local=" + local
                + ", capacidade=" + capacidade + ", precoBase=" + precoBase + "]";
    }
}
