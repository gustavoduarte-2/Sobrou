<p align="center"><img src="sobrou/docs/logo.svg" width="96" alt="Logo do Sobrou"></p>
<h1 align="center">Sobrou</h1>
<p align="center">Controle financeiro que responde a uma pergunta: <b>quanto dá para gastar hoje?</b></p>

![Tela inicial do Sobrou](sobrou/docs/inicio.png)

## O que ele faz

- **Pode gastar hoje:** separa as contas que ainda vão vencer e o que você quer guardar, e divide o resto pelos dias que faltam no mês.
- **Posso comprar?:** digite um preço e veja se cabe no dia, se aperta o mês ou se não cabe, antes de gastar.
- **Lançar em uma frase:** "gastei 25 no mercado ontem" vira um lançamento preenchido, que você confere antes de salvar. São regras escritas em Java, sem serviço de inteligência artificial e sem chave de API.
- **Contas fixas:** com vencimento, aviso de atraso e pagamento em um clique.
- **Limites por categoria**, várias contas (banco, carteira), extrato com busca e edição, e exportação em CSV.

| Conferir a frase | Contas fixas |
|---|---|
| ![Conferência do lançamento](sobrou/docs/frase.png) | ![Contas fixas](sobrou/docs/contas-fixas.png) |

![Extrato](sobrou/docs/extrato.png)

<sub>As imagens são prévias geradas a partir das telas do app com dados de exemplo; no navegador pode haver pequenas diferenças de fonte e espaçamento.</sub>

## A conta do dia

```
livre      = saldo − contas fixas em aberto − meta de guardar
cota       = (livre + gastos de hoje) ÷ dias que faltam no mês, contando hoje
resta hoje = cota − gastos de hoje
```

Somar os gastos de hoje antes de dividir faz a cota ficar parada durante o dia: cada compra sai só do que resta hoje.
Pagar uma conta fixa não mexe na cota, porque o dinheiro dela já estava separado.

## Tecnologias

| Parte | Usado |
|---|---|
| Back-end | Java 17, Spring Boot 4, SQL com `JdbcClient`, migrações com Flyway |
| Banco | H2 em arquivo (padrão) ou PostgreSQL |
| Tela | React 19, TypeScript, Vite, CSS próprio, gráficos em SVG, ícones Phosphor |
| Testes | JUnit (cálculo, leitura de frases e API) e Vitest |

## Como rodar

Precisa de **Java 17 ou mais novo** e **Node.js 22 ou mais novo**.

**Windows:** abra a pasta `sobrou`, dê um duplo clique em `iniciar.bat` e abra <http://localhost:8080>.

**Linux ou macOS:**

```bash
cd sobrou
cd frontend && npm install && npm run build
cd ../backend && sh mvnw spring-boot:run
```

Na primeira vez aparecem dados de exemplo. O botão **Começar com os meus** apaga tudo.

**Para programar na tela**, deixe o Java rodando e, em outro terminal, `cd sobrou/frontend && npm run dev`.

**Com PostgreSQL:**

```bash
cd sobrou
docker compose up -d
cd backend && sh mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

## Testes

```bash
cd sobrou/backend && sh mvnw test
cd ../frontend && npm test
```

## API

| Método | Caminho | Para quê |
|---|---|---|
| GET | `/api/resumo` | números da tela inicial |
| GET | `/api/simular?valor=` | "posso comprar?" |
| POST | `/api/lancamentos/interpretar` | lê uma frase e devolve um rascunho |
| GET, POST, PUT, DELETE | `/api/lancamentos` | extrato |
| GET | `/api/lancamentos.csv` | exportação |
| GET, POST, DELETE | `/api/fixas`, `POST /api/fixas/{id}/pagar` | contas fixas |
| GET, POST, PUT | `/api/contas` | contas |

Toda chamada que altera dados precisa do cabeçalho `X-Sobrou`.

## Limites desta versão

- Não tem login: é para uma pessoa, no próprio computador, e o servidor só aceita conexões locais. Não publique na internet assim.
- Uma moeda só (real).
- Próximos passos: login com Spring Security, transferência entre contas e instalação como app no celular.

