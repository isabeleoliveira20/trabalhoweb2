# SGHA Web 2

Aplicação web Java para submissão e análise de solicitações de homologação de horas.
O projeto é compilado pelo Gradle como WAR e usa Jakarta Servlet 6, Hibernate/JPA e MySQL.

## Estrutura e build

- `src/br/ufrrj/sgha`: código Java (modelo, DAOs e Servlets).
- `src/META-INF/persistence.xml`: unidade JPA e configuração do Hibernate.
- `src/main/webapp`: recursos web da aplicação.
- `database/sgha.sql`: cria o banco/tabelas e inclui contas de demonstração.
- `build.gradle`: dependências e empacotamento WAR.

Use Java 17 ou superior e Gradle:

```shell
gradle clean test war
```

O artefato `build/libs/sgha-web2-1.0.0.war` pode ser implantado no Tomcat 10.1
(ou contêiner compatível com Jakarta Servlet 6).

## Banco de dados

O MySQL precisa estar rodando e o banco `sgha` precisa existir. Para criar o banco,
as tabelas e as contas de demonstração, execute `database/sgha.sql` uma vez.
Ao iniciar a aplicação, `hibernate.hbm2ddl.auto=update` cria/atualiza as tabelas
para as entidades mapeadas. A aplicação não cria o próprio banco MySQL.

Por padrão, a conexão é `jdbc:mysql://localhost:3306/sgha`, usuário `root`, sem senha.
No Tomcat, é possível configurar `SGHA_DB_URL`, `SGHA_DB_USER` e `SGHA_DB_PASSWORD`.
Comprovantes são guardados fora do WAR em `~/sgha-uploads`; configure `SGHA_UPLOAD_DIR`
para selecionar outro diretório gravável.

O script SQL cadastra cinco contas locais de demonstração, uma por perfil, com a senha
`sgha123`. As senhas estão em texto plano somente para o escopo acadêmico; não as use
em produção.

## Fluxos disponíveis

- Identificação do discente por matrícula, com cadastro no primeiro acesso.
- Login interno de servidor somente quando houver mandato ativo e vigente.
- Envio multipart de comprovantes PDF/PNG/JPEG de até 10 MB, criando uma solicitação
  `ENVIADA` com histórico persistido.
- Listagem das solicitações do discente e da fila/perfil interno.
- Transições do discente para cancelar, aceitar parecer ou abrir recurso; emissão de
  parecer pela comissão/coordenador. As transições e o histórico são gravados numa
  transação JPA.
