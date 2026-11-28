package br.edu.exemplo.servico;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
//importações feitas por (JPEG):
import java.util.HashSet; 
import java.util.Set; 
//primeira alteração feita (JPEG) / segunda alteração feita (LEO LHANS)
import br.edu.exemplo.modelo.Evento;
import br.edu.exemplo.modelo.Ingresso;
import br.edu.exemplo.modelo.ModalidadeEvento;
import br.edu.exemplo.modelo.Promocional;
import br.edu.exemplo.modelo.Venda;
//
public class GerenciadorEventos {
    private static GerenciadorEventos instance = null;

    private List<Venda> vendas = new ArrayList<>();
    private List<Evento> eventos = new ArrayList<>();
//lista de modalidade dos eventos(JPEG) (eles tem a promoção)
    private List<ModalidadeEvento> modalidades = new ArrayList<>(); 
// 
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
    //----------- Modalidades (JPEG) ---------
    public void cadastrarModalidade(ModalidadeEvento modalidade){
        modalidades.add(modalidade);
    }
    
    public ModalidadeEvento buscarModalidade(String eventoId){
        Optional<ModalidadeEvento> modalidade = modalidades.stream() 
                .filter(m -> m.getEventoId().equals(eventoId))
                .findFirst();
        return modalidade.orElse(null); 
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
            throw new IllegalArgumentException("O evento já passou, não é possível vender um ingresso");
    }
    //O CPF é repetido dentro da mesma venda?
        Set<String> cpfVistos = new HashSet<>(); 
        //set não aceita repetidos
        for(Ingresso ingresso : venda.getIngressos()){
            boolean cpfNovo = cpfVistos.add(ingresso.getParticipanteCpf());
            if(!cpfNovo){ //se o cpf não for novo, da erro
                throw new IllegalArgumentException("CPF repetido na mesma venda: " + ingresso.getParticipanteCpf());
            }
        }
    //A capacidade do evento permite a venda?
        int vendidos = contarIngressosVendidos(venda.getEvento().getId());
        int novos = venda.getIngressos().size();
        if(vendidos + novos > venda.getEvento().getCapacidade()){
            throw new IllegalArgumentException("A capacidade do evento já atingiu seu limite"); 
        }
        //o calculo "vendidos + novos <= capacidade" tem que ser true pra poder seguir o código
        //obs: lembrar que venda é um objeto, vendas é uma lista de vendas 
        // e ingressos é uma lista em getIngressos
        
    // O limite de cotas promocionais foi atingido? 
        //qual a modalidade do evento? Cada evento tem sua propria modalidade e promoções
        ModalidadeEvento modalidade = buscarModalidade(venda.getEvento().getId());
        long novosPromocionais = venda.getIngressos().stream()
                .filter(i->i instanceof Promocional)
                //filtra os ingressos que são promocionaiis
                .count();  
                //devolve o numero de ingressos promocionais novos
        if(novosPromocionais>0){
            if(modalidade == null){
                throw new IllegalArgumentException("Esse evento não possui modalidade");
            }
            long promocionaisVendidos = contarPromocionaisVendidos(venda.getEvento().getId());
            if(promocionaisVendidos + novosPromocionais > modalidade.getLimitePromocional()){
                throw new IllegalArgumentException("Não há vagas promocionais restantes");
            }
            //a lógica do calculo é a mesma que da condição anterior,
            //a soma dos novos promocionais e os promocionais ja vendidos 
            //não podem ser maior que o total de ingressos promocionais disponíveis
          }
        }

    
    private int contarIngressosVendidos(String eventoId){
        return vendas.stream()
               .filter(v->v.getEvento().getId().equals(eventoId))
               //pega todas as vendas de ingressos do evento fornecido
               .mapToInt(v->v.getIngressos().size())
               //pega o tamanho da lista de ingressos, pra ver quantos ingressos tem 
               .sum(); 
               //soma os os ingressos vendidos 
    }
    private long contarPromocionaisVendidos(String eventoId){
        return vendas.stream()
               .filter(v->v.getEvento().getId().equals(eventoId))
               //pega as vendas do evento dado 
               .flatMap(v->v.getIngressos().stream())
             // transformar cada venda na sua respectiva lista de ingressos pra poder filtrar por promocionais
               .filter(i->i instanceof Promocional)
               .count();
            //devolve a quantidade de ingressos promocionais que já estão vendidos
    }
        //--------- Disponibilidade --------  
        
        //disponibilidade = capacidade - vendidos , logica pro código

        public int consultarDisponibilidade(String eventoId){
            Evento evento = buscarEvento(eventoId);
            //verificar se o evento existe
            if(evento==null){
                throw new IllegalArgumentException("O Evento não foi encontrado");
            }

            int vendidos = contarIngressosVendidos(eventoId); 
            int capacidadeIngressos = evento.getCapacidade();

            return capacidadeIngressos - vendidos; 
        }
        public int consultarDisponibilidadePromocional(String eventoId){
            ModalidadeEvento modalidade = buscarModalidade(eventoId);
            //vevrificar se a modalidade existe
            if(modalidade==null){
                return 0; 
            }
            int vendidos = (int) contarPromocionaisVendidos(eventoId);   
            int limitePromocionais = modalidade.getLimitePromocional();

            return limitePromocionais-vendidos; 
             
        }

    
}
