# Padrões de projeto com Spring: clientes, contas e transferências

API feita a partir do [lab-padroes-projeto-spring](https://github.com/digitalinnovationone/lab-padroes-projeto-spring), da DIO, para o desafio "Design Patterns com Java: Dos Clássicos (GoF) ao Spring Framework".

O projeto da aula cadastra clientes e busca o endereço pelo CEP no [ViaCEP](https://viacep.com.br). Esta versão continua dali: o cliente pode abrir uma conta, transferir por Pix ou TED e consultar o extrato.

## O que mudou em relação à aula

- **Transferência por Pix ou TED**, com tarifa por tipo e validação de contas, limite e saldo.
- **Extrato da conta**, preenchido automaticamente a cada transferência.
- **Ajustes no cadastro de clientes:**
  - o `PUT /clientes/{id}` criava outro cliente quando o corpo vinha sem `id`; agora atualiza o que já existe;
  - o CEP digitado sem hífen não era encontrado no banco, e o ViaCEP era consultado de novo toda vez;
  - o `POST /clientes` com o `id` de outro cliente sobrescrevia o cadastro dele;
  - cliente inexistente e CEP inválido agora retornam 404 e 422, com uma mensagem.

## Padrões usados

| Padrão | Onde está | Para que serve aqui |
| --- | --- | --- |
| Singleton | classes com `@Service` e `@Component` | reaproveitar o mesmo objeto em todas as requisições |
| Strategy | `TarifaStrategy`, `TarifaPix`, `TarifaTed` | calcular a tarifa de cada tipo de transferência |
| Facade | `TransferenciaServiceImpl` | juntar tarifa, validação, saldo e extrato em uma chamada |
| Chain of Responsibility | pacote `service/validacao` | conferir uma regra por vez antes de mover o dinheiro |
| Observer | `TransferenciaRealizadaEvent`, `ExtratoListener` | registrar o extrato quando a transferência acontece |

**Singleton.** Os serviços não guardam dados de uma requisição para outra, então uma instância basta. Quem cuida disso é o Spring, que cria uma por contêiner. No Singleton clássico, da aula em Java puro, a própria classe controla a sua única instância.

**Strategy.** Pix e TED só diferem no cálculo da tarifa. Com uma classe para cada um, incluir outro tipo pede um valor novo em `TipoTransferencia` e uma nova implementação de `TarifaStrategy`, sem mexer no serviço de transferência.

**Facade.** O controller chama só o método `transferir`. Ele não precisa saber que existem tarifa, validadores e extrato, nem em que ordem são usados.

**Chain of Responsibility.** As regras ficariam em uma sequência de `if` dentro do serviço. Separadas, cada uma tem a sua classe, e a ordem é definida em `ValidacaoConfig`: contas, limite e saldo. A primeira que falhar interrompe a transferência.

**Observer.** O serviço de transferência publica um evento e não conhece o extrato. O evento é tratado na mesma transação: se o extrato falhar, a transferência é desfeita.

## Como rodar

Precisa de Java 11 ou mais novo (testado com o 17) e de internet, para baixar as dependências e consultar o ViaCEP.

```bash
./mvnw spring-boot:run
```

No Windows, use `mvnw.cmd spring-boot:run`. A API sobe em `http://localhost:8080` e o Swagger fica em `http://localhost:8080/swagger-ui.html`. Se a porta estiver ocupada, defina outra na variável de ambiente `SERVER_PORT`.

Para rodar os testes, que não acessam o ViaCEP:

```bash
./mvnw test
```

## Exemplo

Cadastrar dois clientes e abrir uma conta para cada um:

```bash
curl -X POST localhost:8080/clientes -H 'Content-Type: application/json' \
  -d '{"nome": "Ana", "endereco": {"cep": "01001000"}}'
curl -X POST localhost:8080/clientes -H 'Content-Type: application/json' \
  -d '{"nome": "Bruno", "endereco": {"cep": "20040002"}}'

curl -X POST localhost:8080/contas -H 'Content-Type: application/json' \
  -d '{"clienteId": 1, "saldoInicial": 1000}'
curl -X POST localhost:8080/contas -H 'Content-Type: application/json' \
  -d '{"clienteId": 2}'
```

Fazer uma TED de R$ 300,00:

```bash
curl -X POST localhost:8080/transferencias -H 'Content-Type: application/json' \
  -d '{"origemId": 1, "destinoId": 2, "tipo": "TED", "valor": 300}'
```

```json
{"tipo":"TED","valor":300,"tarifa":3.00,"saldoOrigem":697.00}
```

Tentar um Pix maior que o saldo restante (retorna 422):

```bash
curl -X POST localhost:8080/transferencias -H 'Content-Type: application/json' \
  -d '{"origemId": 1, "destinoId": 2, "tipo": "PIX", "valor": 900}'
```

```json
{"erro":"Saldo insuficiente"}
```

Ver o extrato:

```bash
curl localhost:8080/contas/1/extrato
```

```json
[
  {"descricao":"Saldo inicial","valor":1000.00,"data":"2026-12-27T16:26:03.8059"},
  {"descricao":"Envio de TED para a conta 2","valor":-300.00,"data":"2026-12-27T16:26:03.929785"},
  {"descricao":"Tarifa TED","valor":-3.00,"data":"2026-12-27T16:26:03.930745"}
]
```

## Limitações

- O banco é o H2 em memória: os dados somem quando a aplicação para.
- Não há login. Qualquer pessoa com acesso à API consulta e movimenta qualquer conta.
- As tarifas e o limite de R$ 5.000,00 são fictícios. A TED cobra 1%, com mínimo de R$ 2,00 e máximo de R$ 10,00.

## Créditos

Projeto base de [falvojr](https://github.com/falvojr), publicado pela [DIO](https://github.com/digitalinnovationone).
