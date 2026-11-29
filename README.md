# TF-POO-Grupo1
João Pedro Everling Gonçalves / João Guilherme Grais Dias / Leonardo Lahn Fernandes

## Parte A – Modelo de domínio, polimorfismo e consultas com Stream

Nesta parte implementamos o núcleo do sistema: o modelo de domínio (pacote
`br.edu.exemplo.modelo`) e as consultas gerenciais com Stream API (pacote
`br.edu.exemplo.servico`). As demais partes do trabalho (carga dos CSV, regras de
venda e interface Vaadin) usam as classes descritas aqui.

### Classes implementadas

| Classe | Responsabilidade |
|---|---|
| `Evento` | Dados do evento (id, título, descrição, data, horário, local, capacidade, preço-base) e o método `isPassado()`. |
| `ModalidadeEvento` | Configuração promocional de um evento: desconto percentual (0 a 100) e limite de ingressos promocionais. |
| `Ingresso` (abstrata) | Dados comuns a todo ingresso e os métodos abstratos `calcularPreco(...)` e `permiteEntradaAntecipada()`. |
| `Inteira`, `MeiaEntrada`, `VIP`, `Promocional` | Subclasses de `Ingresso`, cada uma com o seu preço e o seu benefício. |
| `Venda` | Agrupa os ingressos de uma compra e calcula o valor total. |
| `ConsultasGerenciais` | Consultas com Stream: eventos futuros e passados, arrecadação, ocupação, ranking e entrada antecipada. |

### Decisões de modelagem

**1. Uso de `BigDecimal` para valores monetários.**
Usamos `BigDecimal` em vez de `double` porque o `double` guarda valores decimais
de forma aproximada (por exemplo, `0.1 + 0.2` resulta em `0.30000000000000004`).
Em somas de vários ingressos isso geraria erros de centavos. O `BigDecimal` é
exato e nos permite definir a regra de arredondamento. Criamos os valores a
partir de `String` e fazemos as contas com `add`, `multiply` e `divide`, nunca
com os operadores aritméticos.

**2. Arredondamento `HALF_UP` com 2 casas decimais.**
Definimos uma regra única para o sistema inteiro, nas constantes
`Ingresso.ESCALA` (2) e `Ingresso.ARREDONDAMENTO` (`RoundingMode.HALF_UP`).
Com `HALF_UP`, o valor exatamente no meio sobe (5,125 vira 5,13). Todas as
subclasses e a `Venda` usam essas constantes, de modo que ninguém arredonda de
forma diferente. Na `Promocional`, multiplicamos primeiro e dividimos por 100 só
no final, para arredondar uma única vez e não acumular erro de centavos.

**3. Corte do "passado" por data + horário.**
O método `Evento.isPassado()` compara a **data e o horário de início** com o
momento atual. Assim, um evento que acontece hoje às 20h ainda é considerado
futuro às 15h e passa a ser passado depois das 20h. Escolhemos esse critério
porque é o que melhor representa o momento em que a venda deve ser encerrada.
Também existe a versão `isPassado(LocalDateTime referencia)`, que recebe o
"agora" como parâmetro e permite testar qualquer data sem depender do relógio.
Como o resultado depende da data em que o sistema é executado, eventos dos
arquivos CSV podem aparecer como passados ou futuros conforme o dia da execução.

**4. Polimorfismo em `calcularPreco` e `permiteEntradaAntecipada`.**
`Ingresso` é uma classe abstrata: declara os dois métodos sem implementá-los, e
cada subclasse fornece a sua versão:

| Modalidade | Preço (P = preço-base, d = desconto promocional do evento) | Entrada antecipada |
|------------|------------------------------------------------------------|--------------------|
| `Inteira`  | P                                                          | não                |
| `MeiaEntrada` | 0,5 × P                                                 | não                |
| `VIP`      | 1,5 × P                                                    | sim                |
| `Promocional` | P × (1 − d/100)                                         | não                |
|------------|------------------------------------------------------------|--------------------|
Quem usa um ingresso (a `Venda`, as consultas) chama apenas
`ingresso.calcularPreco(evento, modalidade)` e o Java executa automaticamente a
versão da subclasse correta. Não existe nenhum `instanceof` nem `if` por tipo
para decidir preço em todo o sistema. Por isso `Venda.calcularValorTotal()` é uma
soma simples sobre uma lista que mistura os quatro tipos de ingresso.

### Validações no modelo

- `Evento`: id, título, local, data e horário obrigatórios; capacidade maior que
  zero; preço-base maior ou igual a zero.
- `ModalidadeEvento`: desconto entre 0 e 100; limite promocional não negativo.
- `Ingresso`: nome obrigatório e CPF com exatamente 11 dígitos numéricos. O CPF é
  armazenado como `String` para preservar zeros à esquerda; não validamos os
  dígitos verificadores, pois o enunciado não exige.
- `MeiaEntrada`: exige justificativa e lança exceção se ela for vazia.
- `Venda`: não aceita o mesmo CPF duas vezes na mesma venda (o mesmo CPF pode
  aparecer em vendas diferentes).

Todas as validações lançam `IllegalArgumentException` com mensagem clara,
impedindo que um objeto inválido seja criado. Os atributos são `final` e as
classes não têm setters, portanto os objetos são imutáveis.
As regras que dependem de outras vendas (capacidade do evento, cota
promocional e venda para evento passado) não ficam no modelo: são validadas
no `registrarVenda` do `GerenciadorEventos`.

### Diferenças em relação ao diagrama de classes

- O construtor de `Venda` recebe também a `ModalidadeEvento` do evento, pois a
  `Promocional` precisa do desconto para calcular o preço. Assim,
  `calcularValorTotal()` continua sem parâmetros, como no diagrama.
- Acrescentamos `Ingresso.getNomeModalidade()` (abstrato), usado para agrupar
  a arrecadação por modalidade sem recorrer a `instanceof` ou `getClass()`.
- Acrescentamos alguns getters e auxiliares: `Evento.getInicio()`,
  `Ingresso.getParticipanteNome()`, `Ingresso.getJustificativa()`,
  `Venda.getEvento()`, `Venda.getModalidadeEvento()` e `Venda.precoDe(...)`.
- As consultas ficam em `ConsultasGerenciais`, que recebe as listas de eventos e
  vendas. Os métodos `listarEventosFuturos()` e `calcularArrecadacaoTotal(...)`,
  que o diagrama coloca no `GerenciadorEventos`, estão implementados nessa classe
  e o `GerenciadorEventos` os repassa (ver Parte B).

### Consultas com Stream API

A classe `ConsultasGerenciais` implementa:

1. `listarEventosFuturos()` – `filter` + `sorted` por data e horário.
2. `arrecadacaoPorModalidade()` – `flatMap` + `groupingBy`, somando os preços de
   cada grupo com `reducing`.
3. `entradaAntecipadaPorEvento()` – conta, por evento, os ingressos cujo
   `permiteEntradaAntecipada()` é verdadeiro (consulta obrigatória na demonstração).
4. `percentualOcupacao(...)` e `rankingPorIngressosVendidos()` – ocupação em
   percentual e ranking de eventos por ingressos vendidos.

Também implementamos `eventosPassados()`, `ingressosVendidos(...)` e
`calcularArrecadacaoTotal(...)`.

### Testes

O arquivo `TesteModelo.java` cria eventos, ingressos e vendas manualmente, sem
depender dos CSV, e confere: o preço e o benefício de cada modalidade, o
arredondamento `HALF_UP`, o total de uma venda com modalidades mistas, as
validações (que devem lançar exceção), o `isPassado()` e todas as consultas.
Cada verificação imprime `[OK]` ou `[FALHOU]`, e o programa termina com
`TUDO OK.` quando tudo passa.

---

## Parte A – Modelo de domínio, polimorfismo e consultas com Stream

Nesta parte implementamos o núcleo do sistema: o modelo de domínio (pacote
`br.edu.exemplo.modelo`) e as consultas gerenciais com Stream API (pacote
`br.edu.exemplo.servico`). As demais partes do trabalho (carga dos CSV, regras de
venda e interface Vaadin) usam as classes descritas aqui.

### Classes implementadas

| Classe | Responsabilidade |
|---|---|
| `Evento` | Dados do evento (id, título, descrição, data, horário, local, capacidade, preço-base) e o método `isPassado()`. |
| `ModalidadeEvento` | Configuração promocional de um evento: desconto percentual (0 a 100) e limite de ingressos promocionais. |
| `Ingresso` (abstrata) | Dados comuns a todo ingresso e os métodos abstratos `calcularPreco(...)` e `permiteEntradaAntecipada()`. |
| `Inteira`, `MeiaEntrada`, `VIP`, `Promocional` | Subclasses de `Ingresso`, cada uma com o seu preço e o seu benefício. |
| `Venda` | Agrupa os ingressos de uma compra e calcula o valor total. |
| `ConsultasGerenciais` | Consultas com Stream: eventos futuros e passados, arrecadação, ocupação, ranking e entrada antecipada. |

### Decisões de modelagem

**1. Uso de `BigDecimal` para valores monetários.**
Usamos `BigDecimal` em vez de `double` porque o `double` guarda valores decimais
de forma aproximada (por exemplo, `0.1 + 0.2` resulta em `0.30000000000000004`).
Em somas de vários ingressos isso geraria erros de centavos. O `BigDecimal` é
exato e nos permite definir a regra de arredondamento. Criamos os valores a
partir de `String` e fazemos as contas com `add`, `multiply` e `divide`, nunca
com os operadores aritméticos.

**2. Arredondamento `HALF_UP` com 2 casas decimais.**
Definimos uma regra única para o sistema inteiro, nas constantes
`Ingresso.ESCALA` (2) e `Ingresso.ARREDONDAMENTO` (`RoundingMode.HALF_UP`).
Com `HALF_UP`, o valor exatamente no meio sobe (5,125 vira 5,13). Todas as
subclasses e a `Venda` usam essas constantes, de modo que ninguém arredonda de
forma diferente. Na `Promocional`, multiplicamos primeiro e dividimos por 100 só
no final, para arredondar uma única vez e não acumular erro de centavos.

**3. Corte do "passado" por data + horário.**
O método `Evento.isPassado()` compara a **data e o horário de início** com o
momento atual. Assim, um evento que acontece hoje às 20h ainda é considerado
futuro às 15h e passa a ser passado depois das 20h. Escolhemos esse critério
porque é o que melhor representa o momento em que a venda deve ser encerrada.
Também existe a versão `isPassado(LocalDateTime referencia)`, que recebe o
"agora" como parâmetro e permite testar qualquer data sem depender do relógio.
Como o resultado depende da data em que o sistema é executado, eventos dos
arquivos CSV podem aparecer como passados ou futuros conforme o dia da execução.

**4. Polimorfismo em `calcularPreco` e `permiteEntradaAntecipada`.**
`Ingresso` é uma classe abstrata: declara os dois métodos sem implementá-los, e
cada subclasse fornece a sua versão:

| Modalidade | Preço (P = preço-base, d = desconto promocional do evento) | Entrada antecipada |
|---|---|---|
| `Inteira` | P | não |
| `MeiaEntrada` | 0,5 × P | não |
| `VIP` | 1,5 × P | **sim** |
| `Promocional` | P × (1 − d/100) | não |

Quem usa um ingresso (a `Venda`, as consultas) chama apenas
`ingresso.calcularPreco(evento, modalidade)` e o Java executa automaticamente a
versão da subclasse correta. Não existe nenhum `instanceof` nem `if` por tipo
para decidir preço em todo o sistema. Por isso `Venda.calcularValorTotal()` é uma
soma simples sobre uma lista que mistura os quatro tipos de ingresso.

### Validações no modelo

- `Evento`: id, título, local, data e horário obrigatórios; capacidade maior que
  zero; preço-base maior ou igual a zero.
- `ModalidadeEvento`: desconto entre 0 e 100; limite promocional não negativo.
- `Ingresso`: nome obrigatório e CPF com exatamente 11 dígitos numéricos. O CPF é
  armazenado como `String` para preservar zeros à esquerda; não validamos os
  dígitos verificadores, pois o enunciado não exige.
- `MeiaEntrada`: exige justificativa e lança exceção se ela for vazia.
- `Venda`: não aceita o mesmo CPF duas vezes na mesma venda (o mesmo CPF pode
  aparecer em vendas diferentes).

Todas as validações lançam `IllegalArgumentException` com mensagem clara,
impedindo que um objeto inválido seja criado. Os atributos são `final` e as
classes não têm setters, portanto os objetos são imutáveis.
As regras que dependem de outras vendas (capacidade do evento, cota
promocional e venda para evento passado) não ficam no modelo: são validadas
no `registrarVenda` do `GerenciadorEventos`.

### Diferenças em relação ao diagrama de classes

- O construtor de `Venda` recebe também a `ModalidadeEvento` do evento, pois a
  `Promocional` precisa do desconto para calcular o preço. Assim,
  `calcularValorTotal()` continua sem parâmetros, como no diagrama.
- Acrescentamos `Ingresso.getNomeModalidade()` (abstrato), usado para agrupar
  a arrecadação por modalidade sem recorrer a `instanceof` ou `getClass()`.
- Acrescentamos alguns getters e auxiliares: `Evento.getInicio()`,
  `Ingresso.getParticipanteNome()`, `Ingresso.getJustificativa()`,
  `Venda.getEvento()`, `Venda.getModalidadeEvento()` e `Venda.precoDe(...)`.
- As consultas ficam em `ConsultasGerenciais`, que recebe as listas de eventos e
  vendas. Os métodos `listarEventosFuturos()` e `calcularArrecadacaoTotal(...)`,
  que o diagrama coloca no `GerenciadorEventos`, estão implementados nessa classe
  e o `GerenciadorEventos` os repassa (ver Parte B).

### Consultas com Stream API

A classe `ConsultasGerenciais` implementa:

1. `listarEventosFuturos()` – `filter` + `sorted` por data e horário.
2. `arrecadacaoPorModalidade()` – `flatMap` + `groupingBy`, somando os preços de
   cada grupo com `reducing`.
3. `entradaAntecipadaPorEvento()` – conta, por evento, os ingressos cujo
   `permiteEntradaAntecipada()` é verdadeiro (consulta obrigatória na demonstração).
4. `percentualOcupacao(...)` e `rankingPorIngressosVendidos()` – ocupação em
   percentual e ranking de eventos por ingressos vendidos.

Também implementamos `eventosPassados()`, `ingressosVendidos(...)` e
`calcularArrecadacaoTotal(...)`.

### Testes

O arquivo `TesteModelo.java` cria eventos, ingressos e vendas manualmente, sem
depender dos CSV, e confere: o preço e o benefício de cada modalidade, o
arredondamento `HALF_UP`, o total de uma venda com modalidades mistas, as
validações (que devem lançar exceção), o `isPassado()` e todas as consultas.
Cada verificação imprime `[OK]` ou `[FALHOU]`, e o programa termina com
`TUDO OK.` quando tudo passa.

---

## Parte B – Carga dos CSV, regras de venda e disponibilidade

Nesta parte implementamos o serviço do sistema: a classe `GerenciadorEventos`
(pacote `br.edu.exemplo.servico`), que carrega os dados dos arquivos CSV,
valida e registra vendas, calcula a disponibilidade de ingressos e repassa as
consultas gerenciais. Ela usa o modelo da Parte A e o `LeitorDadosCsv` fornecido
pelo professor, e é usada pela interface Vaadin (Parte C).

### Classes implementadas

| Classe | Responsabilidade |
|---|---|
| `GerenciadorEventos` | Guarda as listas de eventos, modalidades e vendas; faz a carga inicial; valida e registra vendas; calcula disponibilidade; repassa as consultas para a `ConsultasGerenciais`. |
| `LeitorDadosCsv` (fornecida pelo professor) | Lê os quatro arquivos CSV e devolve registros simples (`EventoCsv`, `ModalidadeEventoCsv`, `VendaCsv`, `IngressoCsv`). |
| `TesteCarga` | Confere a carga: 5 eventos, 14 vendas e 290 ingressos. |
| `TesteVenda` | Confere o `registrarVenda`: venda válida, cota promocional estourada e evento passado. |

### Decisões

**1. Ordem da carga.**
A carga lê os arquivos na ordem eventos -> modalidades -> vendas -> ingressos,
porque cada etapa depende da anterior: para criar uma `Venda` precisamos do
`Evento` e da `ModalidadeEvento` dele já carregados, e cada ingresso é
adicionado à venda a que pertence (identificada por `venda_id`). Se um registro
aponta para algo que não existe (evento ou venda inexistente, modalidade
desconhecida), a carga lança uma exceção com mensagem clara, em vez de seguir
com dados incompletos. Para escolher a subclasse de cada ingresso, a carga
confere o texto da coluna `modalidade` (`INTEIRA`, `MEIA_ENTRADA`, `VIP` ou
`PROMOCIONAL`).

**2. `cadastrarVenda` na carga e `registrarVenda` na tela.**
Na carga usamos `cadastrarVenda`, que apenas guarda a venda, e não
`registrarVenda`. Os CSV trazem vendas de eventos que já aconteceram (como o
E004, de 12/09/2026), e o `registrarVenda` as rejeitaria pela regra do evento
passado. Essas vendas são histórico, e o enunciado pede que a carga permita
demonstrar eventos futuros e passados. A interface, por outro lado, usa
`registrarVenda`, para validar as vendas novas.

**3. Validação  no `registrarVenda`.**
O `registrarVenda` chama `validarVenda`, que confere todas as regras antes de
guardar qualquer coisa; só se nenhuma regra falhar a venda é adicionada à lista.
Quando uma regra falha, a exceção interrompe o método antes do `add`, então
nenhum ingresso entra pela metade. Verificamos isso no `TesteVenda`: a
disponibilidade do E005 era 43, uma venda com 7 ingressos promocionais foi
rejeitada pela cota e a disponibilidade continuou 43.

**4. Singleton no `GerenciadorEventos`.**
A classe é um Singleton (`getInstance()` e construtor privado): existe uma única
instância, que guarda as listas de eventos, modalidades e vendas. Assim, a
interface, os testes e as consultas enxergam os mesmos dados. Como a instância é
única, `carregarDadosIniciais()` deve ser chamado uma só vez; uma segunda
chamada falha por id de evento repetido.

**5. `instanceof Promocional` na contagem da cota.**
Usamos `instanceof Promocional` apenas para contar os ingressos promocionais (a
cota), em `validarVenda` e em `contarPromocionaisVendidos`. Nunca o usamos para
decidir preço, que continua polimórfico (`calcularPreco`). Fizemos assim porque
a classe `Ingresso` não tem um método que informe se o ingresso é promocional.
Uma alternativa seria acrescentar `isPromocional()` em `Ingresso`, evitando o
`instanceof`.

**6. Consultas repassadas para a `ConsultasGerenciais`.**
Os métodos `listarEventosFuturos`, `listarEventosRealizados`,
`calcularArrecadacaoTotal` e `consultarPercentualOcupacaoEvento` criam uma
`ConsultasGerenciais` com as listas do gerenciador e repassam a chamada. Assim a
interface tem um único ponto de entrada (o gerenciador, como no diagrama) e a
lógica das consultas, que já existe na Parte A, não é repetida.

### Regras validadas em `registrarVenda`

A venda só é guardada se **todas** as regras passam; se qualquer uma falhar, é
lançada `IllegalArgumentException` e nada é registrado.

| Regra | Mensagem |
|---|---|
| A venda existe | "A venda não existe" |
| Tem pelo menos um ingresso | "A venda deve ter pelo menos um ingresso" |
| O id da venda ainda não foi usado | "O id da venda: ... já está sendo usado" |
| A venda está ligada a um evento | "A venda precisa ter ligação com algum evento" |
| O evento existe no gerenciador | "O evento da venda não existe" |
| O evento não é passado | "O evento já passou, não é possível vender um ingresso" |
| CPF não repetido na mesma venda | "CPF repetido na mesma venda: ..." |
| Capacidade do evento | "A capacidade do evento já atingiu seu limite" |
| O evento tem modalidade (se há ingresso promocional) | "Esse evento não possui modalidade" |
| Cota promocional | "Não há vagas promocionais restantes" |

As duas regras de quantidade são:

vendidoss + novos <= capacidade

promocionais vendidos + novos promocionais <= limite promocional 

### Disponibilidade

A disponibilidade geral e a promocional de um evento são:

disponibilidade = capacidade - vendidos

disponibilidade promocional = limite promocional - promocional vendido

Se o evento não tem modalidade configurada, não existe cota promocional e
`consultarDisponibilidadePromocional` devolve 0.

### Diferenças em relação ao diagrama de classes

- O `GerenciadorEventos` é um Singleton (`getInstance()`).
- `carregarDadosIniciais()` declara `throws IOException`, pois a leitura de
  arquivos pode falhar.
- Acrescentamos: `cadastrarEvento`, `buscarEvento`, `cadastrarModalidade`,
  `buscarModalidade`, `cadastrarVenda`, `consultarDisponibilidadePromocional`,
  `listarEventosRealizados` e `consultarPercentualOcupacaoEvento`.
- `listarEventosFuturos()` e `calcularArrecadacaoTotal(...)` ficam no
  `GerenciadorEventos`, como no diagrama, mas repassam a chamada para a
  `ConsultasGerenciais`.

### Testes

Os testes ficam em `src/main/java/br/edu/exemplo` e são executados, na raiz do
repositório (os arquivos CSV são lidos a partir da pasta `dados/`), com:

```bash 
./mvnw -q compile
java -cp target/classes br.edu.exemplo.TesteCarga
java -cp target/classes br.edu.exemplo.TesteVenda
```

1. `TesteCarga`: confere se a carga gera 5 eventos, 14 vendas e 290 ingressos,
  que é a contagem das linhas de dados dos arquivos CSV.
2. `TesteVenda`: três casos. (1) venda válida no E005 (com 15 ingressos vendidos
  e capacidade 60, restam 43 depois de 2 novos); (2) venda com 7 promocionais,
  rejeitada pela cota, e a disponibilidade continua 43; (3) venda no E001,
  rejeitada por evento passado.

**Observação para a demonstração:** como o `isPassado()` depende da data
de execução, depois de 12/12/2026 nenhum evento dos CSV aceita novas vendas.
Nesse caso, é preciso cadastrar um evento com data futura (e a sua modalidade)
antes de demonstrar a venda válida.