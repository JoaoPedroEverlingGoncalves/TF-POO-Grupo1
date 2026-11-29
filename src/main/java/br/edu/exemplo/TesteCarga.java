package br.edu.exemplo;

import br.edu.exemplo.servico.GerenciadorEventos; 

public class TesteCarga {
    public static void main(String[] args) throws Exception{
        //só tem um gerenciador, por isso tem que pegar a instância única 
        GerenciadorEventos g = GerenciadorEventos.getInstance();
        g.carregarDadosIniciais(); 
        //quantidade de ingressos em vendas 
        int ingressos = g.getVendas().stream()
                .mapToInt(v->v.getIngressos().size())
                .sum();
       //contar a quantidade de eventos, vendas e ingressos
        System.out.println("Eventos: " + g.getEventos().size()+ " (tem que ter 5");       
        System.out.println("Vendas: " + g.getVendas().size() + " (tem que ter 14)");
        System.out.println("Ingressos: " + ingressos + " (tem que ter 290)");       

    }
    
}
