package br.edu.exemplo.ui;

import java.util.List;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;

import br.edu.exemplo.modelo.Evento;
import br.edu.exemplo.modelo.Ingresso;
import br.edu.exemplo.modelo.Venda;
import br.edu.exemplo.servico.GerenciadorEventos;

@Route(value = "vendas", layout = MainLayout.class)
public class VendasView extends VerticalLayout {
    private final GerenciadorEventos g = GerenciadorEventos.getInstance();

    public VendasView() {
        ComboBox<Evento> evento = new ComboBox<>("Evento");
        evento.setItems(g.getEventos());
        evento.setItemLabelGenerator(e -> e.getId() + " - " + e.getTitulo());

        Grid<Venda> vendas = new Grid<>();
        vendas.addColumn(Venda::getId).setHeader("Venda");
        vendas.addColumn(Venda::getComprador).setHeader("Comprador");
        vendas.addColumn(Venda::getDataHora).setHeader("Data/hora");
        vendas.addColumn(v -> v.getIngressos().size()).setHeader("Ingressos");
        vendas.addColumn(v -> "R$ " + v.calcularValorTotal()).setHeader("Total");
        vendas.getColumns().forEach(c -> c.setAutoWidth(true));
        vendas.setAllRowsVisible(true);

        Grid<Ingresso> ingressos = new Grid<>();
        ingressos.addColumn(Ingresso::getId).setHeader("Ingresso");
        ingressos.addColumn(Ingresso::getNomeModalidade).setHeader("Modalidade");
        ingressos.addColumn(Ingresso::getParticipanteNome).setHeader("Participante");
        ingressos.addColumn(Ingresso::getParticipanteCpf).setHeader("CPF");
        ingressos.getColumns().forEach(c -> c.setAutoWidth(true));
        ingressos.setAllRowsVisible(true);

        evento.addValueChangeListener(e -> {
            List<Venda> doEvento = g.getVendas().stream()
                    .filter(v -> e.getValue() != null
                            && v.getEvento().getId().equals(e.getValue().getId()))
                    .toList();
            vendas.setItems(doEvento);
            ingressos.setItems(List.of());
        });
        vendas.addSelectionListener(s ->
                ingressos.setItems(s.getFirstSelectedItem()
                        .map(Venda::getIngressos).orElse(List.of())));

        add(new H2("Vendas por evento"), evento, vendas,
                new H3("Ingressos da venda selecionada"), ingressos);
    }
}
