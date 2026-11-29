package br.edu;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.theme.aura.Aura;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import br.edu.exemplo.servico.GerenciadorEventos;

@SpringBootApplication
@StyleSheet(Aura.STYLESHEET)
@StyleSheet("styles.css") // Your custom styles
@Push
public class Application implements AppShellConfigurator {

   public static void main(String[] args) throws Exception {
        GerenciadorEventos g = GerenciadorEventos.getInstance();
            if (g.getEventos().isEmpty()) {
             g.carregarDadosIniciais();
    }
        System.out.println("Carga: " + g.getEventos().size() + " eventos, " + g.getVendas().size() + " vendas");
        SpringApplication.run(Application.class, args);
   }
}
