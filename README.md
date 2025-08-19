# 🏗️ Scaffolder Backend — Clean Architecture

Plataforma em **Java 17 + Spring Boot 3** para gerar artefatos (projetos padrão) a partir de **templates FreeMarker**.
---

## 🚀 O que este projeto resolve (e como)

### Problemas comuns em times grandes
- **Projetos inconsistentes**: cada squad inicia do zero, com estruturas e dependências diferentes.
- **Onboarding demorado**: tempo alto para “bootstrapar” um serviço padrão.
- **Governança fraca**: difícil garantir versões/boas práticas (Java, Spring, plugins, observabilidade).
- **Escalabilidade do padrão**: atualizar um “modelo de projeto” em todos os times é trabalhoso.
- **Geração manual de boilerplate**: copiar e colar é propenso a erro.

### Como este projeto resolve
- **Catálogo de templates versionados**: cada template tem `template.yaml` + arquivos `.ftl` (FreeMarker).
- **Geração por API**: `POST /api/scaffold` recebe parâmetros (ex.: `groupId`, `artifactId`, `package`) e devolve **um ZIP pronto**.
- **Página única (index.html)**: interface simples para o dev gerar e baixar o ZIP sem usar Postman/cURL.
- **Clean Architecture no backend**: casos de uso independentes de framework; adapters para Filesystem/FreeMarker.
- **Governança via template**: dependências, plugins e estrutura padronizados no `.ftl` (ex.: Spring Boot 3, Java 17).
- **Escalabilidade**: atualize o template uma vez e todos passam a gerar projetos com o novo padrão.

---

## 🖥️ Página `index.html` (geração e download do ZIP)

A página já está em `src/main/resources/static/index.html`.

![index.html](src/main/resources/static/index.png)

**O que ela faz**
- Envia `POST /api/scaffold` com `templateId` e os valores do formulário.
- Recebe **`application/octet-stream`** e dispara o **download automático** do ZIP.
- Usa o cabeçalho `Content-Disposition` para nomear o arquivo, quando presente.

**Como usar**
1. Rode a aplicação:
   ```bash
   mvn spring-boot:run
   ```
2. Acesse **http://localhost:8080/**.
3. Preencha os campos (ex.: `java-clean`, `com.platinumcoin`, `orders-service`, `com.platinumcoin.orders`) e clique **Gerar ZIP**.

> Se servir o HTML em outro host/porta, use o campo **API base** da própria página ou habilite **CORS** no backend.

---

## 🔌 Endpoints essenciais

- **`GET /api/templates`** — lista os templates disponíveis com seus parâmetros.
- **`POST /api/scaffold`** — recebe:
  ```json
  {
    "templateId": "java-clean",
    "values": {
      "groupId": "com.platinumcoin",
      "artifactId": "orders-service",
      "package": "com.platinumcoin.orders",
      "legacy": false
    }
  }
  ```
  e retorna **ZIP** do projeto gerado.

---

## 📁 Estrutura mínima

```
src/
 └─ main/
    ├─ java/com/platinumcoin/scaffolder/...
    └─ resources/
       ├─ application.yml
       └─ static/index.html
templates/
 └─ java-clean/
    ├─ template.yaml
    ├─ pom.xml.ftl
    ├─ README.md.ftl
    └─ src/
       ├─ main/java/__packagePath__/Application.java.ftl
       └─ main/resources/application.yml.ftl
```
> O backend converte `__packagePath__` → `com/foo/bar` ao gerar os arquivos.

---

## ⚙️ Configuração rápida

`src/main/resources/application.yml`
```yaml
server:
  port: 8080

scaffolder:
  templatesPath: ./templates
```

---

## ▶️ Rodando

```bash
mvn spring-boot:run
# ou
mvn clean package && java -jar target/scaffolder-backend-*.jar
```

- Página: **http://localhost:8080/**
- API: **http://localhost:8080/api/**

---

## 🧪 Criando/alterando templates

Cada template tem:
- **`template.yaml`**: metadados + parâmetros (nome, tipo, obrigatório, default).
- **`.ftl`**: arquivos do projeto (pom, classes, configs etc.).

Exemplo de `template.yaml`:
```yaml
id: java-clean
name: Java Clean (mínimo, sem endpoints)
version: 1.0.0
parameters:
  - name: groupId
    type: string
    required: true
    default: com.example
  - name: artifactId
    type: string
    required: true
    default: demo-service
  - name: package
    type: string
    required: true
    default: com.example.demo
  - name: legacy
    type: boolean
    required: false
    default: false
```

---

## 🧠 Dicas FreeMarker (essenciais)

- **Preservar propriedades Maven** (ex.: `${spring.boot.version}`):
  ```ftl
  <version><#noparse>${spring.boot.version}</#noparse></version>
  ```
- **Booleans**: o renderer usa `boolean_format="c"` (gera `true/false`).  
  Para flags vindas como string/boolean, normalize:
  ```ftl
  <#assign legacyFlag = (legacy??) && ( (legacy?is_boolean && legacy) || (legacy?is_string && legacy?lower_case == 'true') ) >
  <#if legacyFlag>
    <!-- bloco condicional -->
  </#if>
  ```
- **Defaults e null-safety**:
  ```ftl
  <groupId>${groupId!'com.example'}</groupId>
  <artifactId>${artifactId!'demo'}</artifactId>
  ```

---

## 🛠️ Troubleshooting rápido

- **Tela cheia de “PK…”** → é o **ZIP** binário. Use a **página** ou `curl --output`.
- **`InvalidReferenceException` com `${spring.boot.version}`** → faltou `<#noparse>…</#noparse>` no `.ftl`.
- **`Can't convert boolean to string automatically`** → evite `?boolean` em booleans; use a normalização `legacyFlag`.
- **`No static resource .` ao acessar `/`** → garanta `src/main/resources/static/index.html` (há `WebConfig` para `/` → `index.html`).

---

## 🗺️ Roadmap curto

- Validações avançadas (regex/required) antes da renderização.
- Versionamento de templates via Git + cache.
- Catálogo com owners/changelog.
- Templates adicionais (hexagonal + Testcontainers, Node CLI, Angular padrão).  
