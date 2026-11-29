package br.edu.exemplo.ui;

import java.io.IOException;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import br.edu.exemplo.servico.GerenciadorEventos;

@Component
public class CargaInicial implements CommandLineRunner {
    @Override
    public void run(String... args) throws IOException {
        GerenciadorEventos.getInstance().carregarDadosIniciais();
    }
}
