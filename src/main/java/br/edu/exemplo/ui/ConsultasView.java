package br.edu.exemplo.ui;

import java.util.Map;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;

import br.edu.exemplo.modelo.Evento;
import br.edu.exemplo.servico.ConsultasGerenciais;
import br.edu.exemplo.servico.GerenciadorEventos;

@Route(value = "consultas", layout = MainLayout.class)
public class ConsultasView extends VerticalLayout {

    public ConsultasView() {
        GerenciadorEventos g = GerenciadorEventos.getInstance();
        ConsultasGerenciais c = new ConsultasGerenciais(g.getEventos(), g.getVendas());

        Grid<Evento> ranking = new Grid<>();
        ranking.addColumn(Evento::getId).setHeader("ID");
        ranking.addColumn(Evento::getTitulo).setHeader("Título");
        ranking.addColumn(e -> c.ingressosVendidos(e.getId())).setHeader("Ingressos vendidos");
        ranking.getColumns().forEach(col -> col.setAutoWidth(true));
        ranking.setAllRowsVisible(true);
        ranking.setItems(c.rankingPorIngressosVendidos());

        add(new H2("Consultas gerenciais"),
                new H3("Arrecadação por modalidade"),
                grid(c.arrecadacaoPorModalidade(), "Modalidade", "Arrecadação (R$)"),
                new H3("Participantes com entrada antecipada, por evento"),
                grid(c.entradaAntecipadaPorEvento(), "Evento", "Quantidade"),
                new H3("Ranking de eventos por ingressos vendidos"),
                ranking,
                new H3("Percentual de ocupação por evento"),
                grid(c.percentualOcupacaoPorEvento(), "Evento", "Ocupação (%)"));
    }

    private <V> Grid<Map.Entry<String, V>> grid(Map<String, V> mapa, String chave, String valor) {
        Grid<Map.Entry<String, V>> grid = new Grid<>();
        grid.addColumn(Map.Entry::getKey).setHeader(chave);
        grid.addColumn(e -> String.valueOf(e.getValue())).setHeader(valor);
        grid.getColumns().forEach(col -> col.setAutoWidth(true));
        grid.setAllRowsVisible(true);
        grid.setItems(mapa.entrySet());
        return grid;
    }
}
