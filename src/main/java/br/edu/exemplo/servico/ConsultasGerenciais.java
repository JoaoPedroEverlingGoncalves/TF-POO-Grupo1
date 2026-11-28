package br.edu.exemplo.servico;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import br.edu.exemplo.modelo.Evento;
import br.edu.exemplo.modelo.Ingresso;
import br.edu.exemplo.modelo.Venda;

public class ConsultasGerenciais {

    private final List<Evento> eventos;
    private final List<Venda> vendas;

    public ConsultasGerenciais(List<Evento> eventos, List<Venda> vendas) {
        if (eventos == null || vendas == null) {
            throw new IllegalArgumentException("As listas de eventos e vendas são obrigatórias.");
        }
        this.eventos = eventos;
        this.vendas = vendas;
    }

    // CONSULTA 1 - Eventos futuros ordenados por data (filter + sorted)

    public List<Evento> listarEventosFuturos() {
        return eventos.stream()
                .filter(e -> !e.isPassado())                 
                .sorted(Comparator.comparing(Evento::getInicio)) 
                .toList();
    }

    public List<Evento> eventosPassados() {
        return eventos.stream()
                .filter(Evento::isPassado)                   
                .sorted(Comparator.comparing(Evento::getInicio).reversed())
                .toList();
    }

    // Auxiliares de contagem e arrecadação por evento

    //Todos os ingressos de um evento, de todas as vendas, num único fluxo.
    private Stream<Ingresso> ingressosDoEvento(String eventoId) {
        return vendas.stream()
                .filter(v -> v.getEvento().getId().equals(eventoId))
                .flatMap(v -> v.getIngressos().stream()); // cada venda vira seus N ingressos, flatMap achata tudo
    }

    // Quantidade de ingressos vendidos de um evento (soma dos tamanhos das listas de cada venda).
    public int ingressosVendidos(String eventoId) {
        return vendas.stream()
                .filter(v -> v.getEvento().getId().equals(eventoId))
                .mapToInt(v -> v.getIngressos().size())
                .sum();
    }

    // Arrecadação total de um evento = soma do valor total de cada venda dele. 
    public BigDecimal calcularArrecadacaoTotal(String eventoId) {
        return vendas.stream()
                .filter(v -> v.getEvento().getId().equals(eventoId))
                .map(Venda::calcularValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(Ingresso.ESCALA, Ingresso.ARREDONDAMENTO);
    }

    // CONSULTA 2 - Arrecadação agrupada por modalidade

    // Arrecadação por modalidade considerando TODOS os eventos. 
    public Map<String, BigDecimal> arrecadacaoPorModalidade() {
        return arrecadacaoPorModalidade(v -> true);          
    }

    // Arrecadação por modalidade de UM evento.
    public Map<String, BigDecimal> arrecadacaoPorModalidade(String eventoId) {
        return arrecadacaoPorModalidade(v -> v.getEvento().getId().equals(eventoId));
    }

    // Método privado que faz o trabalho recebe o filtro como parâmetro.
    // Assim os dois métodos públicos acima reaproveitam a mesma lógica.
    private Map<String, BigDecimal> arrecadacaoPorModalidade(Predicate<Venda> filtro) {
        return vendas.stream()
                .filter(filtro)
                .flatMap(v -> v.getIngressos().stream()
                        .map(i -> Map.entry(i.getNomeModalidade(), v.precoDe(i))))
                // groupingBy agrupa os pares pela chave (nome da modalidade)
                // TreeMap::new mantém as modalidades em ordem alfabética
                // reducing(...) soma os preços de cada grupo, começando do zero
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, Map.Entry::getValue, BigDecimal::add)));
    }

    // CONSULTA 3 - Participantes com entrada antecipada por evento 
    public Map<String, Long> entradaAntecipadaPorEvento() {
        return eventos.stream()
                .collect(Collectors.toMap(
                        Evento::getId,                                   // chave: id do evento
                        e -> ingressosDoEvento(e.getId())
                                .filter(Ingresso::permiteEntradaAntecipada) // só quem tem o benefício (VIP)
                                .count(),                                // valor: quantos
                        (a, b) -> a,                                     // se houver id repetido, mantém o primeiro
                        LinkedHashMap::new));                            // LinkedHashMap mantém a ordem dos eventos
    }

    // CONSULTAS 4 e 5 - Ocupação % e ranking por ingressos vendidos

    // Percentual de ocupação = vendidos x 100 / capacidade, com 2 casas decimais
    public BigDecimal percentualOcupacao(Evento evento) {
        return BigDecimal.valueOf(ingressosVendidos(evento.getId()))
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(evento.getCapacidade()), Ingresso.ESCALA, Ingresso.ARREDONDAMENTO);
    }

    // Percentual de ocupação de todos os eventos (chave = id do evento). 
    public Map<String, BigDecimal> percentualOcupacaoPorEvento() {
        return eventos.stream()
                .collect(Collectors.toMap(
                        Evento::getId,
                        this::percentualOcupacao,
                        (a, b) -> a,
                        LinkedHashMap::new));
    }

    // Ranking: eventos do que mais vendeu ingressos para o que menos vendeu. 
    public List<Evento> rankingPorIngressosVendidos() {
        return eventos.stream()
                // comparingInt extrai um int de cada evento para comparar e reversed() = ordem decrescente.
                .sorted(Comparator.comparingInt((Evento e) -> ingressosVendidos(e.getId())).reversed())
                .toList();
    }
}
