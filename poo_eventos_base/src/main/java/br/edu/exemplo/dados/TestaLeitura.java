package br.edu.exemplo.dados;


import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import br.edu.exemplo.dados.LeitorDadosCsv.EventoCsv;
import br.edu.exemplo.dados.LeitorDadosCsv.IngressoCsv;
import br.edu.exemplo.dados.LeitorDadosCsv.ModalidadeEventoCsv;
import br.edu.exemplo.dados.LeitorDadosCsv.VendaCsv;

public class TestaLeitura {
    public static void main(String[] args) {
        System.out.println("Iniciando a leitura dos arquivos CSV...");

        try {
            Path caminhoEventos = Path.of("dados/eventos.csv");
            Path caminhoModalidades = Path.of("dados/modalidades_evento.csv");
            Path caminhoVendas = Path.of("dados/vendas.csv");
            Path caminhoIngressos = Path.of("dados/ingressos.csv");

            List<EventoCsv> eventos = LeitorDadosCsv.lerEventos(caminhoEventos);
            List<ModalidadeEventoCsv> modalidades = LeitorDadosCsv.lerModalidades(caminhoModalidades);
            List<VendaCsv> vendas = LeitorDadosCsv.lerVendas(caminhoVendas);
            List<IngressoCsv> ingressos = LeitorDadosCsv.lerIngressos(caminhoIngressos);

            System.out.println("\nEventos encontrados: " + eventos.size());
            System.out.println("Modalidades de evento encontradas: " + modalidades.size());
            System.out.println("Vendas registradas: " + vendas.size());
            System.out.println("Ingressos emitidos: " + ingressos.size());


            System.out.println("\nEventos: \n" + eventos);
            System.out.println("\nModalidades de evento: \n" + modalidades);

        } catch (IOException e) {
            System.err.println("Ocorreu um erro de I/O ao ler os arquivos CSV: " + e.getMessage());
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            System.err.println("Erro na estrutura dos dados (colunas incorretas): " + e.getMessage());
        }
    }
}