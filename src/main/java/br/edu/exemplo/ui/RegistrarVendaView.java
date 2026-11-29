package br.edu.exemplo.ui;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;

import br.edu.exemplo.modelo.Evento;
import br.edu.exemplo.modelo.Inteira;
import br.edu.exemplo.modelo.Ingresso;
import br.edu.exemplo.modelo.MeiaEntrada;
import br.edu.exemplo.modelo.Promocional;
import br.edu.exemplo.modelo.VIP;
import br.edu.exemplo.modelo.Venda;
import br.edu.exemplo.servico.GerenciadorEventos;

@Route(value = "registrar-venda", layout = MainLayout.class)
public class RegistrarVendaView extends VerticalLayout {
    private final GerenciadorEventos g = GerenciadorEventos.getInstance();
    private final List<Ingresso> ingressos = new ArrayList<>();
    private final Grid<Ingresso> grid = new Grid<>();

    public RegistrarVendaView() {
        ComboBox<Evento> evento = new ComboBox<>("Evento");
        evento.setItems(g.getEventos());
        evento.setItemLabelGenerator(e -> e.getId() + " - " + e.getTitulo());
        TextField comprador = new TextField("Comprador");

        ComboBox<String> modalidade = new ComboBox<>("Modalidade");
        modalidade.setItems("INTEIRA", "MEIA_ENTRADA", "VIP", "PROMOCIONAL");
        TextField nome = new TextField("Nome do participante");
        TextField cpf = new TextField("CPF (11 dígitos)");
        TextField justificativa = new TextField("Justificativa (só meia)");

        Button adicionar = new Button("Adicionar ingresso");
        adicionar.addClickListener(click -> {
            try {
                ingressos.add(criarIngresso(modalidade.getValue(), nome.getValue(),
                        cpf.getValue(), justificativa.getValue()));
                grid.setItems(new ArrayList<>(ingressos));
                nome.clear();
                cpf.clear();
                justificativa.clear();
            } catch (RuntimeException ex) {
                erro(ex);
            }
        });

        grid.addColumn(Ingresso::getNomeModalidade).setHeader("Modalidade");
        grid.addColumn(Ingresso::getParticipanteNome).setHeader("Nome");
        grid.addColumn(Ingresso::getParticipanteCpf).setHeader("CPF");
        grid.setAllRowsVisible(true);

        Button confirmar = new Button("Confirmar venda");
        confirmar.addClickListener(click -> {
            try {
                Evento ev = evento.getValue();
                if (ev == null) {
                    throw new IllegalArgumentException("Escolha o evento");
                }
                String idVenda = "VUI-" + UUID.randomUUID().toString().substring(0, 8);
                Venda venda = new Venda(idVenda, ev, g.buscarModalidade(ev.getId()),
                        comprador.getValue(), LocalDateTime.now());
                for (Ingresso i : ingressos) {
                    venda.adicionarIngresso(i);
                }
                g.registrarVenda(venda);
                Notification.show("Venda registrada! Total: R$ " + venda.calcularValorTotal());
                ingressos.clear();
                grid.setItems(new ArrayList<>(ingressos));
                comprador.clear();
            } catch (RuntimeException ex) {
                erro(ex);
            }
        });

        add(new H2("Registrar venda"), evento, comprador, modalidade, nome, cpf,
                justificativa, adicionar, grid, confirmar);
    }

    private Ingresso criarIngresso(String mod, String nome, String cpf, String just) {
        if (mod == null) {
            throw new IllegalArgumentException("Escolha a modalidade");
        }
        String id = "ING-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return switch (mod) {
            case "INTEIRA" -> new Inteira(id, nome, cpf);
            case "MEIA_ENTRADA" -> new MeiaEntrada(id, nome, cpf, just);
            case "VIP" -> new VIP(id, nome, cpf);
            default -> new Promocional(id, nome, cpf);
        };
    }

    private void erro(RuntimeException ex) {
        String msg = ex.getMessage() != null ? ex.getMessage() : ex.toString();
        Notification.show("Erro: " + msg, 6000, Notification.Position.MIDDLE);
    }
}
