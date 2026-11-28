package br.edu.exemplo.servico;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
//primeira alteração feita (JPEG)
import br.edu.exemplo.dados.Evento;
import br.edu.exemplo.dados.Venda;
//
public class GerenciadorEventos {
    private static GerenciadorEventos instance = null;

    private List<Venda> vendas = new ArrayList<>();
    private List<Evento> eventos = new ArrayList<>();
  
    public static GerenciadorEventos getInstance() {
      if (instance == null) {
          instance = new GerenciadorEventos();
      }
      return instance;
    }

    private GerenciadorEventos() {
      this.vendas = new ArrayList<>();
      this.eventos = new ArrayList<>();
    }

    // ---------- Eventos ----------


    public void cadastrarEvento(Evento evento) {
        // se já existe id --> erro
        eventos.add(evento);
    }

    public Evento buscarEvento(String id) {
        Optional<Evento> evento = eventos.stream()
                .filter(e -> e.getId().equals(id))
                .findFirst();
        return evento.orElse(null);
    }

    public List<Evento> getEventos() {
        return eventos;
    }

    // ---------- Vendas ----------

    public void cadastrarVenda(Venda venda) {
        vendas.add(venda);
    }

    public List<Venda> getVendas() {
        return vendas;
    }

    //registrarVenda (JPEG)
    public void registrarVenda(Venda venda){
        validarVenda(venda);
        vendas.add(venda); 
    }
    private void validarVenda(Venda venda){
    //A venda existe ?
        if(venda ==null){
            throw new IllegalArgumentException("A venda não existe");
        }
    //Tem pelo menos um ingresso? 
        if(venda.getIngressos().isEmpty()){
            throw new IllegalArgumentException("A venda deve ter pelo menos um ingresso");
        }
    //O ID da venda já está sendo usado?
        boolean idExiste = vendas.stream()
                .anyMatch(v->v.getId().equals(venda.getId()));
        if (idExiste){
            throw new IllegalArgumentException("O id da venda: " + venda.getId() + " já está sendo usado");
        }
    //O evento da venda existe no gerenciador e não é passado
        if(venda.getEvento()==null){ 
            throw new IllegalArgumentException("A venda precisa ter ligação com algum evento");
        }
        Evento evento = buscarEvento(venda.getEvento().getId());
        if(evento==null){
            throw new IllegalArgumentException("O evento da venda não existe");
        }
        boolean passado = evento.isPassado();
        if(passado){
            throw IllegalArgumentException("O evento já passou, não é possível vender um ingresso");
    }
    // private int contarIngressosVendidos(String eventoId){

    // }
  
    }
}
