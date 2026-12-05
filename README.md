# Sistema de Controle de Cursos

Aplicação de console em Java para cadastrar e consultar alunos, cursos e matrículas, usando JPA (Hibernate) com PostgreSQL.

Tecnologias

Java 17, Maven, JPA/Hibernate e PostgreSQL.

Modelagem

- Aluno: id, nome, email, dataNascimento
- Curso: id, nome, descricao, cargaHoraria
- Matricula: id, aluno, curso, dataMatricula

Aluno e Curso têm relação N:N, resolvida pela entidade Matricula (dois `@ManyToOne`).

Como executar

1. Crie o banco no PostgreSQL (as tabelas são criadas pelo JPA):

   ```sql
   CREATE DATABASE escola_cursos;
   ```

2. Em `src/main/resources/META-INF/persistence.xml`, ajuste o usuário e a senha do seu PostgreSQL.
3. Rode a classe `Main` na IDE ou use:

   ```bash
   mvn compile exec:java
   ```

Funcionalidades

- Cadastrar e listar alunos e cursos
- Realizar matrícula e listar matrículas (com nome do aluno e do curso)
- Buscar aluno por e-mail
- Buscar curso por nome (ou parte dele)
- Bônus: relatório de engajamento por curso;
