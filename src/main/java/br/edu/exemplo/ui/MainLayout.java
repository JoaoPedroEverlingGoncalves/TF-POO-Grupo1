package br.edu.exemplo.ui;

import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLayout;
import com.vaadin.flow.router.RouterLink;

public class MainLayout extends VerticalLayout implements RouterLayout {
    public MainLayout() {
        add(new HorizontalLayout(
                new RouterLink("Eventos", EventosView.class),
                new RouterLink("Novo evento", NovoEventoView.class),
                new RouterLink("Registrar venda", RegistrarVendaView.class),
                new RouterLink("Vendas", VendasView.class),
                new RouterLink("Consultas", ConsultasView.class)));
    }
}
