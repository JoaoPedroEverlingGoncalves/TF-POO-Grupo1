package br.edu.exemplo.servico;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import java.util.HashSet;
import java.util.Set;
import java.util.HashMap;
import java.nio.file.Path;

import br.edu.exemplo.dados.LeitorDadosCsv;
import br.edu.exemplo.dados.LeitorDadosCsv.EventoCsv;
import br.edu.exemplo.dados.LeitorDadosCsv.IngressoCsv;
import br.edu.exemplo.dados.LeitorDadosCsv.ModalidadeEventoCsv;
import br.edu.exemplo.dados.LeitorDadosCsv.VendaCsv;

import br.edu.exemplo.modelo.Evento;
import br.edu.exemplo.modelo.Ingresso;
import br.edu.exemplo.modelo.Inteira;
import br.edu.exemplo.modelo.MeiaEntrada;
import br.edu.exemplo.modelo.ModalidadeEvento;
import br.edu.exemplo.modelo.Promocional;
import br.edu.exemplo.modelo.VIP;
import br.edu.exemplo.modelo.Venda;


public class GerenciadorEventos {
    private static GerenciadorEventos instance = null;

    private List<Venda> vendas = new ArrayList<>();
    private List<Evento> eventos = new ArrayList<>();
    // lista de modalidade dos eventos
    // configuração promocional de cada evento (desconto e cota de ingressos promocionais)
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

    // ----------- Modalidades ---------
    public void cadastrarModalidade(ModalidadeEvento modalidade) {
        modalidades.add(modalidade);
    }

    public ModalidadeEvento buscarModalidade(String eventoId) {
        Optional<ModalidadeEvento> modalidade = modalidades.stream()
                .filter(m -> m.getEventoId().equals(eventoId))
                .findFirst();
        return modalidade.orElse(null);
    }
    // ---------- Eventos ----------

    public void cadastrarEvento(Evento evento) {
        // se já existe id --> erro
        if (buscarEvento(evento.getId()) != null) {
            throw new IllegalArgumentException("Esse id de evento já existe");
        }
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
    // guarda a venda SEM validar (usado pela carga inicial, que tem vendas de eventos já passados)
    public void cadastrarVenda(Venda venda) {
        vendas.add(venda);
    }

    public List<Venda> getVendas() {
        return vendas;
    }

    // registrarVenda 
    // valida a venda inteira e só depois guarda 
    public void registrarVenda(Venda venda) {
        validarVenda(venda);
        vendas.add(venda);
    }

    private void validarVenda(Venda venda) {
        // A venda existe ?
        if (venda == null) {
            throw new IllegalArgumentException("A venda não existe");
        }
        // Tem pelo menos um ingresso?
        if (venda.getIngressos().isEmpty()) {
            throw new IllegalArgumentException("A venda deve ter pelo menos um ingresso");
        }
        // O ID da venda já está sendo usado?
        boolean idExiste = vendas.stream()
                .anyMatch(v -> v.getId().equals(venda.getId()));
        if (idExiste) {
            throw new IllegalArgumentException("O id da venda: " + venda.getId() + " já está sendo usado");
        }
        // O evento da venda existe no gerenciador e não é passado
        if (venda.getEvento() == null) {
            throw new IllegalArgumentException("A venda precisa ter ligação com algum evento");
        }
        Evento evento = buscarEvento(venda.getEvento().getId());
        if (evento == null) {
            throw new IllegalArgumentException("O evento da venda não existe");
        }
        boolean passado = evento.isPassado();
        if (passado) {
            throw new IllegalArgumentException("O evento já passou, não é possível vender um ingresso");
        }
        // O CPF é repetido dentro da mesma venda?
        Set<String> cpfVistos = new HashSet<>();
        // set não aceita repetidos
        for (Ingresso ingresso : venda.getIngressos()) {
            boolean cpfNovo = cpfVistos.add(ingresso.getParticipanteCpf());
            if (!cpfNovo) { // se o cpf não for novo, da erro
                throw new IllegalArgumentException("CPF repetido na mesma venda: " + ingresso.getParticipanteCpf());
            }
        }
        // O id de algum ingresso já está sendo usado (em outras vendas ou nesta)?
        Set<String> idsUsados = new HashSet<>();
            vendas.stream()
                .flatMap(v -> v.getIngressos().stream())
                .forEach(i -> idsUsados.add(i.getId()));
        for (Ingresso ingresso : venda.getIngressos()) {
            boolean idNovo = idsUsados.add(ingresso.getId());
            if (!idNovo) { // se o id não for novo, dá erro
                throw new IllegalArgumentException("O id do ingresso " + ingresso.getId() + " já está sendo usado");
            }
        }
        // A capacidade do evento permite a venda?
        int vendidos = contarIngressosVendidos(evento.getId());
        int novos = venda.getIngressos().size();
        if (vendidos + novos > evento.getCapacidade()) {
            throw new IllegalArgumentException("A capacidade do evento já atingiu seu limite");
        }
        // o calculo "vendidos + novos <= capacidade" tem que ser true pra poder seguir
        // o código
        // obs: lembrar que venda é um objeto, vendas é uma lista de vendas
        // e ingressos é uma lista em getIngressos

        // O limite de cotas promocionais foi atingido?
        // qual a modalidade do evento? Cada evento tem sua propria modalidade e
        // promoções
        ModalidadeEvento modalidade = buscarModalidade(evento.getId());
        long novosPromocionais = venda.getIngressos().stream()
                .filter(i -> i instanceof Promocional)
                // filtra os ingressos que são promocionaiis
                .count();
        // devolve o numero de ingressos promocionais novos
        if (novosPromocionais > 0) {
            if (modalidade == null) {
                throw new IllegalArgumentException("Esse evento não possui modalidade");
            }
            long promocionaisVendidos = contarPromocionaisVendidos(evento.getId());
            if (promocionaisVendidos + novosPromocionais > modalidade.getLimitePromocional()) {
                throw new IllegalArgumentException("Não há vagas promocionais restantes");
            }
            // a lógica do calculo é a mesma que da condição anterior,
            // a soma dos novos promocionais e os promocionais ja vendidos
             // não pode ser maior que o limite (cota) promocional do evento
        }
    }

    private int contarIngressosVendidos(String eventoId) {
        return vendas.stream()
                .filter(v -> v.getEvento().getId().equals(eventoId))
                // pega todas as vendas de ingressos do evento fornecido
                .mapToInt(v -> v.getIngressos().size())
                // pega o tamanho da lista de ingressos, pra ver quantos ingressos tem
                .sum();
        // soma os os ingressos vendidos
    }

    private long contarPromocionaisVendidos(String eventoId) {
        return vendas.stream()
                .filter(v -> v.getEvento().getId().equals(eventoId))
                // pega as vendas do evento dado
                .flatMap(v -> v.getIngressos().stream())
                // transformar cada venda na sua respectiva lista de ingressos pra poder filtrar
                // por promocionais
                .filter(i -> i instanceof Promocional)
                .count();
        // devolve a quantidade de ingressos promocionais que já estão vendidos
    }
    // --------- Disponibilidade --------

    // disponibilidade = capacidade - vendidos , logica pro código

    public int consultarDisponibilidade(String eventoId) {
        Evento evento = buscarEvento(eventoId);
        // verificar se o evento existe
        if (evento == null) {
            throw new IllegalArgumentException("O Evento não foi encontrado");
        }

        int vendidos = contarIngressosVendidos(eventoId);
        int capacidadeIngressos = evento.getCapacidade();

        return capacidadeIngressos - vendidos;
    }

    public int consultarDisponibilidadePromocional(String eventoId) {
        ModalidadeEvento modalidade = buscarModalidade(eventoId);
         // verificar se a modalidade existe (sem modalidade não há cota promocional, devolve 0)
        if (modalidade == null) {
            return 0;
        }
        int vendidos = (int) contarPromocionaisVendidos(eventoId);
        int limitePromocionais = modalidade.getLimitePromocional();

        return limitePromocionais - vendidos;

    }

    // -------- Dados iniciais fornecidos -----
    public void carregarDadosIniciais() throws IOException {
        //IOException:
        //caso um arquivo falhe por motivos além da capacidade do programa, temos a exceção verificada(checked)
        //o compilador nos obriga a decidicir o que fazer com ela
        //eventos
        for (EventoCsv e : LeitorDadosCsv.lerEventos(Path.of("dados/eventos.csv"))) {
            cadastrarEvento(new Evento(e.id(),e.titulo(),e.descricao(),e.data(),e.local(),e.capacidade(), e.precoBase(), e.horarioInicio())); 
        }
        //modalidades
        for (ModalidadeEventoCsv m : LeitorDadosCsv.lerModalidades(Path.of("dados/modalidades_evento.csv"))) {
            cadastrarModalidade(new ModalidadeEvento(m.eventoId(),m.descontoPromocionalPercentual(),m.limitePromocional()));
        }
        //vendas
        Map<String, Venda> vendasPorId = new HashMap<>();  //organizamos vendas (valor) por id (chave)
        for (VendaCsv v : LeitorDadosCsv.lerVendas(Path.of("dados/vendas.csv"))){
            Evento evento = buscarEvento(v.eventoId());
            ModalidadeEvento modalidade = buscarModalidade(v.eventoId());   
            if(evento == null || modalidade == null){
                throw new IllegalStateException("O objeto venda: " + v  + " e o evento: " + v.eventoId() + " estão inválidos" ); 
            }
            vendasPorId.put(v.id(),new Venda(v.id(), evento, modalidade, v.comprador(), v.dataHora()));
        }
        //ingressos 
        //vão pra venda que pertencem 
        for(IngressoCsv i : LeitorDadosCsv.lerIngressos(Path.of("dados/ingressos.csv"))){
            Venda venda  = vendasPorId.get(i.vendaId());  //conferir pra ver se a venda seleciona está presente 
            if(venda == null){
                throw new IllegalArgumentException("Ingresso " + i.id() + " pertence a uma venda inexistente: " + i.vendaId()); 
            }
            Ingresso ingresso; // declarada dentro do for, cada linha do CSV cria um novo ingresso
            //conferir o tipo de modalidade 
            if(i.modalidade().equals("INTEIRA")){ 
                  ingresso = new Inteira(i.id(),i.participanteNome(),i.participanteCpf());
            }else if(i.modalidade().equals("MEIA_ENTRADA")){
                 ingresso = new MeiaEntrada(i.id(),i.participanteNome(),i.participanteCpf(),i.justificativa());
            }else if(i.modalidade().equals("VIP")){
                 ingresso = new VIP(i.id(),i.participanteNome(),i.participanteCpf()); 
            }else if(i.modalidade().equals("PROMOCIONAL")){
                 ingresso = new Promocional(i.id(),i.participanteNome(),i.participanteCpf());
            }else{
                throw new IllegalArgumentException("Modalidade desconhecidade " + i.modalidade());
            } //adiciona o ingresso a venda correspondente
            venda.adicionarIngresso(ingresso);     
        }
        
        vendasPorId.values().forEach(this::cadastrarVenda); 
        //cadastra cada venda (o valor do map) no Gerenciador, sem validar
        //usamos cadastrarVenda e não registrarVenda porque há vendas de eventos já passados na carga (cadastra venda tem verificação)
        
    }
    //----- Consultas repassando para ConsultasGerenciais----
    //eventos marcados e que ainda não foram realizados:
    public List<Evento> listarEventosFuturos(){
        return new ConsultasGerenciais(eventos,vendas).listarEventosFuturos(); 
    }
    //BigDecimal: representa números decimais com precisão arbitrária e controle explícito de arredondamento
    //arrecadação total do evento (soma do valor de todas as suas vendas)
    public BigDecimal calcularArrecadacaoTotal(String eventoId){
        return new ConsultasGerenciais(eventos, vendas).calcularArrecadacaoTotal(eventoId);
    }
    //eventos já realizados:
    public List<Evento> listarEventosRealizados(){
        return new ConsultasGerenciais(eventos,vendas).eventosPassados(); 
    }
    //ocupação atual do evento (percentual = vendidos x 100 / capacidade):
    public BigDecimal  consultarPercentualOcupacaoEvento(String eventoId){
        Evento evento = buscarEvento(eventoId); 
        if(evento== null){
            throw new IllegalArgumentException("O evento fornecido não existe"); 
        }
        return new ConsultasGerenciais(eventos, vendas).percentualOcupacao(evento); 
    }

}


