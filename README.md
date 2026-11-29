# TF-POO-Grupo1 – Sistema de Gestão de Eventos e Ingressos

João Pedro Everling Gonçalves (26108132) /João Guilherme Grais Dias (26111282)  /Leonardo Lahn Fernandes (26111277)

Sistema em **Java** com interface **Vaadin** para cadastrar eventos, vender ingressos em quatro modalidades e consultar ocupação e arrecadação. Os dados ficam em memória e a carga inicial vem dos CSV da pasta `dados/`.

## Como executar

Requisitos: Java 21 ou superior.

```
./mvnw spring-boot:run
```

Depois abra http://localhost:8080. Os dados são carregados sozinhos ao iniciar (5 eventos, 14 vendas, 290 ingressos).

## Visão geral

| Pacote | Conteúdo | Parte |
|---|---|---|
| `modelo` | `Evento`, `ModalidadeEvento`, `Venda`, `Ingresso` (abstrata) e as subclasses `Inteira`, `MeiaEntrada`, `VIP`, `Promocional` | A |
| `servico` | `ConsultasGerenciais` (Stream API) | A |
| `servico` | `GerenciadorEventos` (carga, regras de venda, disponibilidade) | B |
| `dados` | `LeitorDadosCsv` (fornecido pelo nosso professor) | B |
| `ui` | Telas Vaadin e `CargaInicial` | C |

A interface só chama o `GerenciadorEventos` e a `ConsultasGerenciais`: nenhuma regra de negócio fica na tela.

## Parte A – Modelo, polimorfismo e consultas

**Polimorfismo.** `Ingresso` é abstrata e declara `calcularPreco(...)` e `permiteEntradaAntecipada()`. Cada subclasse implementa a sua versão:

| Modalidade | Preço (P = preço-base, d = desconto do evento) | Entrada antecipada |
|---|---|---|
| `Inteira` | P | não |
| `MeiaEntrada` | 0,5 × P | não |
| `VIP` | 1,5 × P | **sim** |
| `Promocional` | P × (1 − d/100) | não |

A `Venda` soma os preços chamando `calcularPreco` em cada ingresso, sem `if` nem `instanceof` por tipo.

**Decisões**

1. **`BigDecimal` com `HALF_UP` e 2 casas.** O `double` guarda decimais de forma aproximada (`0.1 + 0.2` dá `0.30000000000000004`), o que geraria erro de centavos nas somas. A regra de arredondamento está em `Ingresso.ESCALA` e `Ingresso.ARREDONDAMENTO`.
2. **Passado = data + horário de início.** `Evento.isPassado()` compara o início do evento com o momento atual. Por isso, os CSV podem parecer passados ou futuros conforme o dia da execução.
3. **Objetos imutáveis e validados.** Atributos `final`, sem setters, e exceção `IllegalArgumentException` com mensagem clara (CPF com 11 dígitos, nome obrigatório, justificativa na meia-entrada, CPF não repetido na mesma venda). O CPF é `String` para manter zeros à esquerda.
4. **`Venda` recebe a `ModalidadeEvento`.** A `Promocional` precisa do desconto do evento para calcular o preço.

**Consultas com Stream** (`ConsultasGerenciais`): eventos futuros ordenados (`filter` + `sorted`), arrecadação por modalidade (`flatMap` + `groupingBy`), participantes com entrada antecipada por evento, percentual de ocupação e ranking por ingressos vendidos.

## Parte B – Carga, regras de venda e disponibilidade

**Carga inicial.** Lemos os CSV na ordem eventos → modalidades → vendas → ingressos, porque cada etapa depende da anterior: uma `Venda` precisa do `Evento` e da `ModalidadeEvento`, e o ingresso entra na venda do seu `venda_id`. Dado inconsistente (evento ou venda inexistente, modalidade desconhecida) interrompe a carga com mensagem clara.

**`cadastrarVenda` na carga, `registrarVenda` na tela.** Os CSV têm vendas de eventos já realizados, que o `registrarVenda` rejeitaria. Na carga usamos `cadastrarVenda` (só guarda); na interface usamos `registrarVenda` (valida).

**Venda “tudo ou nada”.** `registrarVenda` chama `validarVenda` antes de guardar. Se qualquer regra falha, a exceção sai antes do `add` e nenhum ingresso entra.

| Regra | Mensagem |
|---|---|
| Venda existe e tem ao menos um ingresso | "A venda deve ter pelo menos um ingresso" |
| Id da venda não repetido | "O id da venda ... já está sendo usado" |
| Evento existe | "O evento da venda não existe" |
| Evento não é passado | "O evento já passou, não é possível vender um ingresso" |
| CPF não repetido na venda | "CPF repetido na mesma venda" |
| O id de cada ingresso não foi usado | "O id do ingresso ... já está sendo usado" |
| Capacidade | "A capacidade do evento já atingiu seu limite" |
| Cota promocional | "Não há vagas promocionais restantes" |

```
vendidos + novos <= capacidade
promocionais vendidos + novos promocionais <= limite promocional
```

**Disponibilidade:** `capacidade - vendidos` (geral) e `limite promocional - promocionais vendidos` (promocional; 0 se o evento não tem cota).

**Singleton.** `GerenciadorEventos` tem uma única instância, então telas, testes e consultas veem os mesmos dados. Por isso a carga roda uma vez só.

**`instanceof Promocional`.** Usado apenas para contar a cota promocional, nunca para calcular preço. Alternativa: um `isPromocional()` em `Ingresso`.

**Consultas.** O gerenciador cria a `ConsultasGerenciais` com as suas listas e repassa a chamada, dando um ponto único de entrada para a interface sem repetir lógica.

## Parte C – Interface Vaadin

| Tela | O que faz |
|---|---|
| Eventos | Lista eventos futuros e realizados, com vagas, ocupação e arrecadação |
| Registrar venda | Comprador + vários ingressos de modalidades diferentes; mostra a mensagem da regra violada |
| Novo evento | Cadastra o evento e a sua configuração promocional (desconto e cota) |
| Vendas | Lista as vendas e os ingressos de cada uma, com o total |
| Consultas | Consultas gerenciais, incluindo a entrada antecipada |

**Decisões**

1. **Carga única em `CargaInicial`** (um `CommandLineRunner`), executada ao iniciar. Chamá-la em mais de um lugar derruba a inicialização por id de evento repetido.
2. **A tela de venda lista todos os eventos**, inclusive os realizados, para dar para demonstrar a rejeição por “evento já passou”.
3. **Novo evento cria também a `ModalidadeEvento`.** Sem ela o evento não aceitaria ingressos promocionais.
4. **Erros do serviço viram notificação** na tela (`ex.getMessage()`).

## Testes

Na raiz do repositório:

```
./mvnw -q compile
java -cp target/classes br.edu.exemplo.TesteModelo
java -cp target/classes br.edu.exemplo.TesteCarga
java -cp target/classes br.edu.exemplo.TesteVenda
```

- `TesteModelo`: preços, arredondamento, validações e consultas, com `[OK]` ou `[FALHOU]`.
- `TesteCarga`: 5 eventos, 14 vendas, 290 ingressos (a contagem das linhas dos CSV).
- `TesteVenda`: venda válida no E005, cota promocional estourada (a disponibilidade não muda) e evento passado.

## Roteiro da demonstração

1. Abrir Eventos e mostrar a carga (futuros e realizados).
2. Venda válida em evento futuro com Inteira, Meia (com justificativa), VIP e Promocional.
3. Venda inválida: evento passado.
4. Venda inválida: promocionais acima da cota.
5. Consultas gerenciais, com a entrada antecipada.

**Cuidado, tem que ter atenção à data:** depois de 12/12/2026 nenhum evento dos CSV aceita venda. Nesse caso, tem que cadastrar antes um evento com data futura em “Novo evento”.
