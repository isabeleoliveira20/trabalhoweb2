# sgha-web2

## Persistência JPA / MySQL

O modelo JPA está configurado pela unidade `sghaPU` em `src/META-INF/persistence.xml`.
Crie o banco e as tabelas executando `database/sgha.sql` no MySQL ou MariaDB; o arquivo
também cadastra cinco contas locais de demonstração, uma por perfil. As senhas de exemplo
estão em texto plano conforme o escopo acadêmico e devem ser substituídas fora de testes.

Por padrão, a aplicação conecta em `jdbc:mysql://localhost:3306/sgha` como `root`, sem senha.
No Tomcat, os valores podem ser substituídos pelas variáveis de ambiente `SGHA_DB_URL`,
`SGHA_DB_USER` e `SGHA_DB_PASSWORD`. O Hibernate valida o esquema (`hbm2ddl.auto=validate`)
e não cria nem altera tabelas automaticamente.

Os DAOs ficam em `br.ufrrj.sgha.dao`; `JPAUtil` mantém a `EntityManagerFactory` compartilhada.
As entidades de parecer e histórico são imutáveis no Hibernate, e a exclusão física de uma
solicitação é validada pelo DAO para permitir somente o estado `CRIADA`.