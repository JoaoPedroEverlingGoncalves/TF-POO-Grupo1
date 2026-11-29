package br.edu.exemplo.ui;

import java.util.List;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;

import br.edu.exemplo.modelo.Evento;
import br.edu.exemplo.servico.GerenciadorEventos;

@Route(value = "", layout = MainLayout.class)
public class EventosView extends VerticalLayout {
    private final GerenciadorEventos gerenciador = GerenciadorEventos.getInstance();

    public EventosView() {
        add(new H2("Eventos futuros"), criarGrid(gerenciador.listarEventosFuturos()));
        add(new H2("Eventos realizados"), criarGrid(gerenciador.listarEventosRealizados()));
    }

    private Grid<Evento> criarGrid(List<Evento> eventos) {
        Grid<Evento> grid = new Grid<>();
        grid.addColumn(Evento::getId).setHeader("ID");
        grid.addColumn(Evento::getTitulo).setHeader("Título");
        grid.addColumn(Evento::getData).setHeader("Data");
        grid.addColumn(Evento::getLocal).setHeader("Local");
        grid.addColumn(e -> gerenciador.consultarDisponibilidade(e.getId())).setHeader("Vagas");
        grid.addColumn(e -> gerenciador.consultarPercentualOcupacaoEvento(e.getId()) + "%").setHeader("Ocupação");
        grid.addColumn(e -> "R$ " + gerenciador.calcularArrecadacaoTotal(e.getId())).setHeader("Arrecadação");
        grid.getColumns().forEach(c -> c.setAutoWidth(true));
        grid.setAllRowsVisible(true);
        grid.setItems(eventos);
        return grid;
    }
}
