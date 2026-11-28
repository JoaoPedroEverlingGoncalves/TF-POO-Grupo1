package br.edu.exemplo.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

public abstract class Ingresso 
{

    // Regra de arredondamento: 2 casas decimais, HALF_UP
    // (0,5 sobe: 10,125 -> 10,13). Todas as classes usam estas constantes,
    // para que ninguém arredonde de um jeito diferente do outro
    public static final int ESCALA = 2;
    public static final RoundingMode ARREDONDAMENTO = RoundingMode.HALF_UP;

    // Usei protected pois estava no uml modelo
    protected final String id;
    protected final String participanteNome;
    protected final String participanteCpf;   
    protected final String justificativa;     

    protected Ingresso(String id, String participanteNome, String participanteCpf, String justificativa) {

        if (id == null || id.isBlank()) 
        {
            throw new IllegalArgumentException("O id do ingresso é obrigatório.");
        }
        if (participanteNome == null || participanteNome.isBlank()) 
        {
            throw new IllegalArgumentException("O nome do participante é obrigatório.");
        }
        if (participanteCpf == null) 
        {
            throw new IllegalArgumentException("O CPF do participante é obrigatório.");
        }

        String cpf = participanteCpf.trim();
        // Expressão regular: \\d{11} = exatamente 11 dígitos de 0 a 9, nada além disso.
        // Como o CPF é String, zeros à esquerda são preservados. O enunciado dispensa
        // o cálculo dos dígitos verificadores, então só conferimos o formato.
        if (!cpf.matches("\\d{11}")) 
        {
            throw new IllegalArgumentException(
                    "O CPF deve ter exatamente 11 dígitos numéricos (recebido: \"" + participanteCpf + "\").");
        }

        this.id = id.trim();
        this.participanteNome = participanteNome.trim();
        this.participanteCpf = cpf;
        this.justificativa = (justificativa == null) ? "" : justificativa.trim();
    }


    public abstract BigDecimal calcularPreco(Evento evento, ModalidadeEvento modalidadeEvento);

    // true se o portador pode entrar até 60 min antes do início (benefício exclusivo do VIP). 
    public abstract boolean permiteEntradaAntecipada();

    public abstract String getNomeModalidade();

    // Arredonda para 2 casas com HALF_UP. As subclasses chamam isto no final do cálculo.
    protected static BigDecimal arredondar(BigDecimal valor) 
    {
        return valor.setScale(ESCALA, ARREDONDAMENTO);
    }

    // Evita NullPointerException com mensagem clara se alguém passar evento/modalidade nulos.
    protected static void exigirDados(Evento evento, ModalidadeEvento modalidadeEvento)
    {
        if (evento == null) 
        {
            throw new IllegalArgumentException("O evento é obrigatório para calcular o preço.");
        }
        if (modalidadeEvento == null) 
        {
            throw new IllegalArgumentException("A configuração de modalidades do evento é obrigatória.");
        }
        if (!evento.getId().equals(modalidadeEvento.getEventoId())) {
            throw new IllegalArgumentException("A modalidade informada não pertence a este evento.");
        }
    }

    // getters
    public String getId()              { return id; }
    public String getParticipanteNome() { return participanteNome; }
    public String getParticipanteCpf() { return participanteCpf; }
    public String getJustificativa()   { return justificativa; }

    @Override
    public String toString() {
        return getNomeModalidade() + " [id=" + id + ", participante=" + participanteNome
                + ", cpf=" + participanteCpf + "]";
    }
}
