package br.edu.exemplo.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.router.Route;

import br.edu.exemplo.modelo.Evento;
import br.edu.exemplo.modelo.ModalidadeEvento;
import br.edu.exemplo.servico.GerenciadorEventos;

@Route(value = "novo-evento", layout = MainLayout.class)
public class NovoEventoView extends VerticalLayout {
    private final GerenciadorEventos g = GerenciadorEventos.getInstance();

    public NovoEventoView() {
        TextField id = new TextField("ID (ex: E006)");
        TextField titulo = new TextField("Título");
        TextField descricao = new TextField("Descrição");
        DatePicker data = new DatePicker("Data");
        TimePicker horario = new TimePicker("Horário de início");
        TextField local = new TextField("Local");
        IntegerField capacidade = new IntegerField("Capacidade");
        BigDecimalField preco = new BigDecimalField("Preço base (R$)");
        IntegerField desconto = new IntegerField("Desconto promocional (%)");
        desconto.setValue(0);
        IntegerField limite = new IntegerField("Limite de ingressos promocionais");
        limite.setValue(0);

        Button salvar = new Button("Salvar evento");
        salvar.addClickListener(click -> {
            try {
                if (data.getValue() == null || horario.getValue() == null || capacidade.getValue() == null
                        || preco.getValue() == null || desconto.getValue() == null || limite.getValue() == null) {
                    throw new IllegalArgumentException("Preencha todos os campos");
                }
                Evento evento = new Evento(id.getValue(), titulo.getValue(), descricao.getValue(),
                        data.getValue(), local.getValue(), capacidade.getValue(),
                        preco.getValue(), horario.getValue());
                ModalidadeEvento modalidade = new ModalidadeEvento(id.getValue(),
                        desconto.getValue(), limite.getValue());
                g.cadastrarEvento(evento);
                g.cadastrarModalidade(modalidade);
                Notification.show("Evento cadastrado: " + id.getValue());
            } catch (RuntimeException ex) {
                String msg = ex.getMessage() != null ? ex.getMessage() : ex.toString();
                Notification.show("Erro: " + msg, 6000, Notification.Position.MIDDLE);
            }
        });

        add(new H2("Novo evento"), id, titulo, descricao, data, horario, local,
                capacidade, preco, desconto, limite, salvar);
    }
}
