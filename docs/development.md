# Guia de Desenvolvimento

Guia prático para configurar o ambiente, rodar o projeto localmente e contribuir com código.
Para as regras de contribuição (padrão de commits, fluxo de PR), veja
[`CONTRIBUTING.md`](../CONTRIBUTING.md). Para a estratégia de testes, veja
[`testing.md`](testing.md).

## Pré-requisitos

| Ferramenta | Versão                | Uso                                          |
| ----------- | ---------------------- | ----------------------------------------------- |
| JDK         | 17+                    | Compilar e rodar o backend                       |
| Node.js     | 20+ (recomendado)      | Rodar o frontend e o wrapper Electron            |
| npm         | incluído no Node.js    | Gerenciar dependências do frontend/desktop       |

O backend usa o Maven Wrapper (`mvnw` / `mvnw.cmd`) incluído no repositório — **não é
necessário instalar o Maven manualmente**.

## Clonando e instalando

```bash
git clone <url-do-repositorio>
cd calculadora-fullstack

# instalar dependências do frontend
cd frontend && npm install && cd ..

# instalar dependências do desktop (opcional, só para empacotar como app nativo)
cd desktop && npm install && cd ..
```

O backend não precisa de um passo de instalação separado — o Maven Wrapper resolve as
dependências na primeira execução.

## Modo desenvolvimento

Rode o backend e o frontend em dois terminais separados.

**Backend** (porta `8080`):

```bash
cd backend

# Linux/macOS
./mvnw spring-boot:run

# Windows
.\mvnw.cmd spring-boot:run
```

**Frontend** (porta `5173`, com hot reload do Vite):

```bash
cd frontend
npm run dev
```

Acesse `http://localhost:5173` — o frontend já está configurado para chamar
`http://localhost:8080` (`frontend/src/services/calculadoraService.js`), e o backend já
libera CORS para essa origem (`@CrossOrigin` em `CalculadoraController`).

## Modo produção / build

**Build do frontend** (gera `frontend/dist`):

```bash
cd frontend
npm run build
npm run preview   # opcional: serve o build localmente
```

**Build do backend** (gera o `.jar` em `backend/target/`):

```bash
cd backend
.\mvnw.cmd -DskipTests package   # Windows
./mvnw -DskipTests package        # Linux/macOS
```

## Empacotando como aplicativo desktop (Electron)

O wrapper em `desktop/` sobe o `.jar` do backend como processo filho e serve o build estático
do frontend — por isso, ambos os builds acima precisam existir antes de rodar o Electron.

```bash
cd desktop
npm run build:all   # builda frontend e backend em sequência
npm start            # abre o app Electron localmente
npm run dist          # gera o instalador (electron-builder), configurado para Windows (NSIS)
```

## Como criar uma nova operação matemática

Passo a passo detalhado (com o "porquê" de cada etapa) em
[`patterns.md`](patterns.md#registry-pattern-backend). Resumo:

1. Crie a classe em `backend/src/main/java/com/calculadora/backend/operacao/<categoria>/`.
2. Implemente `Operacao` (ou `OperacaoAngular`, se o operando for um ângulo).
3. Anote com `@Component` e defina um `getCodigo()` único — o `OperacaoRegistry` rejeita
   códigos duplicados na inicialização.
4. Escreva a classe de teste correspondente em
   `backend/src/test/java/.../operacao/<categoria>/`.
5. Se a operação precisar de um botão na interface, adicione uma entrada em
   `frontend/src/config/teclado.js` (respeitando a posição na grade) e trate a nova `acao` no
   `switch` de `frontend/src/hooks/useCalculadora.js`, chamando
   `aplicarFuncaoCientifica`/`aplicarFuncaoTrigonometrica`/`aplicarFuncaoLogaritmica` de
   `calculadoraService.js` conforme o caso.
6. Adicione o teste de frontend correspondente em `frontend/src/pages/Home.test.jsx`.

Nenhuma dessas etapas exige alterar `CalculadoraController`, `CalculadoraService` ou
`OperacaoRegistry`.

## Rodando os testes

```bash
# Backend
cd backend && ./mvnw test        # ou .\mvnw.cmd test no Windows

# Frontend
cd frontend && npm test
```

Veja [`testing.md`](testing.md) para o detalhamento do que cada suíte cobre.

## Antes de abrir um Pull Request

1. Rode as duas suítes de teste (backend e frontend) e garanta que passam.
2. Rode o linter do frontend: `cd frontend && npm run lint`.
3. Siga o padrão de commits e o fluxo descritos em [`CONTRIBUTING.md`](../CONTRIBUTING.md).
4. Confirme que a documentação em `docs/` e no `README.md` continua refletindo o
   comportamento real, caso sua mudança altere algo descrito ali.
