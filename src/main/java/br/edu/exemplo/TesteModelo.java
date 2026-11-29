package br.edu.exemplo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import br.edu.exemplo.modelo.Evento;
import br.edu.exemplo.modelo.Inteira;
import br.edu.exemplo.modelo.Ingresso;
import br.edu.exemplo.modelo.MeiaEntrada;
import br.edu.exemplo.modelo.ModalidadeEvento;
import br.edu.exemplo.modelo.Promocional;
import br.edu.exemplo.modelo.VIP;
import br.edu.exemplo.modelo.Venda;
import br.edu.exemplo.servico.ConsultasGerenciais;

public class TesteModelo {

    private static int falhas = 0;

    public static void main(String[] args) {
        // Cenário: dois eventos
        // E1: FUTURO (daqui a 10 dias), preço-base 100,00, promo 20%, capacidade 10
        // E2: PASSADO (há 30 dias),     preço-base  50,00, promo 10%, capacidade  4
        // LocalDate.now() pro teste funcionar em qualquer dia q for rodado.
        Evento e1 = new Evento("E1", "Festival de Jazz", "Musica",
                LocalDate.now().plusDays(10), "Auditorio", 10,
                new BigDecimal("100.00"), LocalTime.of(19, 0));
        Evento e2 = new Evento("E2", "Mostra de Cinema", "Curtas",
                LocalDate.now().minusDays(30), "Sala de Cinema", 4,
                new BigDecimal("50.00"), LocalTime.of(18, 0));

        ModalidadeEvento m1 = new ModalidadeEvento("E1", 20, 5);
        ModalidadeEvento m2 = new ModalidadeEvento("E2", 10, 2);

        System.out.println("=== 1. Preço de cada modalidade (E1: base 100,00; desconto 20%) ===");

        List<Ingresso> mistos = List.of(
                new Inteira("I1", "Ana", "00000000001"),
                new MeiaEntrada("I2", "Bruno", "00000000002", "Estudante"),
                new VIP("I3", "Carla", "00000000003"),
                new Promocional("I4", "Daniel", "00000000004"));
        BigDecimal[] esperados = {
                new BigDecimal("100.00"), new BigDecimal("50.00"),
                new BigDecimal("150.00"), new BigDecimal("80.00") };
        boolean[] antecipadas = { false, false, true, false };
        for (int i = 0; i < mistos.size(); i++) {
            Ingresso ing = mistos.get(i);
            conferir("preço " + ing.getNomeModalidade(), esperados[i], ing.calcularPreco(e1, m1));
            conferir("entrada antecipada " + ing.getNomeModalidade(), antecipadas[i], ing.permiteEntradaAntecipada());
        }

        System.out.println("\n=== 2. Arredondamento HALF_UP (preço-base 10,25, promo 50%) ===");
        Evento eArred = new Evento("E9", "Teste", "", LocalDate.now().plusDays(1), "Local", 10,
                new BigDecimal("10.25"), LocalTime.of(10, 0));
        ModalidadeEvento mArred = new ModalidadeEvento("E9", 50, 5);
        conferir("promocional arredondada", new BigDecimal("5.13"),
                new Promocional("IX", "Eva", "00000000009").calcularPreco(eArred, mArred));

        System.out.println("\n=== 3. Venda com modalidades mistas (E1) ===");
        Venda v1 = new Venda("V1", e1, m1, "Ana Lima", LocalDateTime.now());
        mistos.forEach(v1::adicionarIngresso);                 // adiciona os 4 ingressos
        conferir("valor total da venda V1", new BigDecimal("380.00"), v1.calcularValorTotal());

        // Venda do evento passado 
        Venda v2 = new Venda("V2", e2, m2, "Fabio Pereira", LocalDateTime.now().minusDays(40));
        v2.adicionarIngresso(new VIP("I5", "Gabi", "00000000005"));
        v2.adicionarIngresso(new Inteira("I6", "Hugo", "00000000006"));
        conferir("valor total da venda V2", new BigDecimal("125.00"), v2.calcularValorTotal());

        System.out.println("\n=== 4. Validações (devem lançar exceção) ===");
        esperaExcecao("evento com capacidade 0", () ->
                new Evento("EX", "X", "", LocalDate.now(), "L", 0, BigDecimal.TEN, LocalTime.NOON));
        esperaExcecao("evento com preço negativo", () ->
                new Evento("EX", "X", "", LocalDate.now(), "L", 10, new BigDecimal("-1"), LocalTime.NOON));
        esperaExcecao("desconto 150%", () -> new ModalidadeEvento("E1", 150, 5));
        esperaExcecao("meia-entrada sem justificativa", () ->
                new MeiaEntrada("IX", "Ana", "00000000001", "  "));
        esperaExcecao("CPF com 10 dígitos", () -> new Inteira("IX", "Ana", "1234567890"));
        esperaExcecao("CPF com letras", () -> new Inteira("IX", "Ana", "1234567890A"));
        esperaExcecao("nome vazio", () -> new Inteira("IX", "", "00000000001"));
        esperaExcecao("CPF repetido na mesma venda", () ->
                v1.adicionarIngresso(new Inteira("I7", "Outro", "00000000001")));
        esperaExcecao("modalidade de outro evento", () ->
                new Venda("VX", e1, m2, "Fulano", LocalDateTime.now()));
        conferir("CPF com zeros à esquerda preservado", "00000000001", mistos.get(0).getParticipanteCpf());

        System.out.println("\n=== 5. isPassado() ===");
        conferir("E1 (daqui a 10 dias) é passado?", false, e1.isPassado());
        conferir("E2 (há 30 dias) é passado?", true, e2.isPassado());

        System.out.println("\n=== 6. Consultas com Stream ===");
        List<Evento> eventos = new ArrayList<>(List.of(e1, e2));
        List<Venda> vendas = new ArrayList<>(List.of(v1, v2));
        ConsultasGerenciais consultas = new ConsultasGerenciais(eventos, vendas);

        conferir("eventos futuros", List.of(e1), consultas.listarEventosFuturos());
        conferir("eventos passados", List.of(e2), consultas.eventosPassados());
        conferir("ingressos vendidos E1", 4, consultas.ingressosVendidos("E1"));
        conferir("arrecadação total E1", new BigDecimal("380.00"), consultas.calcularArrecadacaoTotal("E1"));

        System.out.println("   Arrecadação por modalidade (todos os eventos): " + consultas.arrecadacaoPorModalidade());
        conferir("arrecadação Inteira",     new BigDecimal("150.00"), consultas.arrecadacaoPorModalidade().get("Inteira"));
        conferir("arrecadação Meia-entrada", new BigDecimal("50.00"), consultas.arrecadacaoPorModalidade().get("Meia-entrada"));
        conferir("arrecadação Promocional", new BigDecimal("80.00"), consultas.arrecadacaoPorModalidade().get("Promocional"));
        conferir("arrecadação VIP",         new BigDecimal("225.00"), consultas.arrecadacaoPorModalidade().get("VIP"));

        System.out.println("   Entrada antecipada por evento: " + consultas.entradaAntecipadaPorEvento());
        conferir("entrada antecipada E1", 1L, consultas.entradaAntecipadaPorEvento().get("E1"));
        conferir("entrada antecipada E2", 1L, consultas.entradaAntecipadaPorEvento().get("E2"));

        System.out.println("   Ocupação por evento: " + consultas.percentualOcupacaoPorEvento());
        conferir("ocupação E1 (4 de 10)", new BigDecimal("40.00"), consultas.percentualOcupacao(e1));
        conferir("ocupação E2 (2 de 4)",  new BigDecimal("50.00"), consultas.percentualOcupacao(e2));

        conferir("ranking por ingressos vendidos", List.of(e1, e2), consultas.rankingPorIngressosVendidos());

        System.out.println("\n" + (falhas == 0 ? "TUDO OK." : falhas + " TESTE(S) FALHARAM."));
    }

    // Auxiliares de teste 
    // Compara valor esperado x obtido e imprime [OK] ou [FALHOU].
    private static void conferir(String nome, Object esperado, Object obtido) {
        boolean ok;
        if (esperado instanceof BigDecimal a && obtido instanceof BigDecimal b) {
            ok = a.compareTo(b) == 0;                  // compareTo ignora diferença de escala (5.1 == 5.10)
        } else {
            ok = Objects.equals(esperado, obtido);
        }
        if (!ok) {
            falhas++;
        }
        System.out.println((ok ? "[OK]     " : "[FALHOU] ") + nome
                + (ok ? "" : "  esperado=" + esperado + "  obtido=" + obtido));
    }

    // Executa o trecho e confere que ele lançou IllegalArgumentException.
    private static void esperaExcecao(String nome, Runnable acao) {
        try {
            acao.run();
            falhas++;
            System.out.println("[FALHOU] " + nome + "  (nenhuma exceção foi lançada)");
        } catch (IllegalArgumentException e) {
            System.out.println("[OK]     " + nome + "  -> \"" + e.getMessage() + "\"");
        }
    }
}
