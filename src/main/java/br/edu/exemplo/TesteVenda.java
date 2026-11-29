package br.edu.exemplo;

// imports: GerenciadorEventos, Evento, ModalidadeEvento, Venda, Inteira, VIP, Promocional, LocalDateTime
import br.edu.exemplo.servico.GerenciadorEventos;
import br.edu.exemplo.modelo.Evento;
import br.edu.exemplo.modelo.ModalidadeEvento;
import br.edu.exemplo.modelo.Venda;
import br.edu.exemplo.modelo.Inteira;
import br.edu.exemplo.modelo.VIP;
import br.edu.exemplo.modelo.Promocional;
import java.time.LocalDateTime;

public class TesteVenda {
    public static void main(String[] args) throws Exception {
        GerenciadorEventos g = GerenciadorEventos.getInstance();
        g.carregarDadosIniciais();
        // e = evento / 005 ou outro numero é o codigo teste pro evento
        Evento e5 = g.buscarEvento("E005");
        ModalidadeEvento m5 = g.buscarModalidade("E005");

        // venda VALIDA: 1 inteira + 1 VIP
        // v = venda / 900 ou outro numero é o codigo teste pra venda
        // i = ingresso
        Venda ok = new Venda("V900", e5, m5, "Teste", LocalDateTime.now());
        ok.adicionarIngresso(new Inteira("I9001", "Augustini", "11111111111"));
        ok.adicionarIngresso(new VIP("I9002", "Romeu", "22222222222"));
        g.registrarVenda(ok);
        System.out.println("Disponiveis E005: " + g.consultarDisponibilidade("E005") + " (tem que aparecer  43)");

        // cota promocional ESTOURADA: 7 promocionais, só restam 6
        Venda promo = new Venda("V901", e5, m5, "Teste", LocalDateTime.now());
        for (int n = 0; n < 7; n++) {
            // criação de um Promocional por volta, com id, nome e cpf diferentes (CPF de 11
            // dígitos)
            promo.adicionarIngresso(new Promocional("V91" + n, "Promo" + n, String.format("%011d", 100 + n)));
        }
        try {
            g.registrarVenda(promo);
            System.out.println("FALHOU: deveria ter rejeitado");
        } catch (IllegalArgumentException ex) {
            System.out.println("OK, rejeitada: " + ex.getMessage());
        }
        // depois de tudo isso tem que funcionar agora e aparecer 43
        System.out.println("Disponiveis E005: " + g.consultarDisponibilidade("E005") + " (tem que aparecer  43)");
        // evento PASSADO: uma venda de 1 ingresso no E001, tem que dar erro, pq o
        // evento já passou da data marcada
        Evento e1 = g.buscarEvento("E001");
        ModalidadeEvento m1 = g.buscarModalidade("E001");

        Venda passado = new Venda("V902", e1, m1, "Teste2", LocalDateTime.now());
        passado.adicionarIngresso(new Inteira("I9200", "Julieta", "33333333333"));
        try {
            g.registrarVenda(passado);
            System.out.println("FALHOU: deveria ter rejeitado");
        } catch (IllegalArgumentException ex) {
            System.out.println("OK, rejeitada: " + ex.getMessage());
        }

        // no eventos.csv, o E001 está em 14/11/2026, 19:00
        // hoje é 28/11/2026
        // 14/11 vem antes de 28/11, então isPassado() devolve true, e o registrarVenda
        // rejeita a venda, como a regra exige

        Venda repetida = new Venda("V903", e5, m5, "Teste", LocalDateTime.now());
            repetida.adicionarIngresso(new Inteira("I0002", "Fulano", "44444444444"));
        try {
            g.registrarVenda(repetida);
            System.out.println("FALHOU: deveria ter rejeitado");
        } catch (IllegalArgumentException ex) {
            System.out.println("OK, rejeitada: " + ex.getMessage());
        }
    }
}