# BiblioTech

Sistema de emprestimo de livros para a biblioteca do campus.

## 1. O projeto

(escreva aqui, com suaspalavras: quem é o cliente, qual problema o sistema resolve e para quem)

    1. Quem é o cliente?
    R: Alunos, professores e funcionários do Campus.

    2. Qual problema o sistema resolve?
    R: O problema da falta de controle da saída e entrada dos livros, além da disponibilidade.

    3. Para quem?
    R: Para os alunos, professores e funcionários do Campus.

## 2. Historias de usuario

| # | Historia de usuario |
|---|---|
| HU01 | Como leitor, quero consultar a disponibilidade de um livro, para saber se posso pega-lo emprestado sem ir ate o balcao. |
| HU02 | Como leitor, quero devolver um livro, para nao ficar com pendencia na biblioteca. |
| HU03 | Como bibliotecaria, quero registrar um emprestimo, para saber quem esta com cada exemplar. |
| HU04 | Como bibliotecaria, quero cadastrar um livro novo, para que ele possa ser encontrado no sistema. |
| HU05 | Como bibliotecaria, quero ver os emprestimos atrasados, para cobrar a devolucao. |

## 3. Requesitos

### Requesitos funcionais

| # | Requisito funcional | Veio da |
|---|---|---|
| RF01 | O sistema deve permitir que a bibliotecaria cadastre um livro no acervo. | HU04 |
| RF02 | O sistema deve permitir que a bibliotecaria cadastre um leitor. | regra de acesso: so quem tem cadastro leva livro |
| RF03 | O sistema deve permitir que o leitor consulte a disponibilidade de um livro. | HU01 |
| RF04 | O sistema deve permitir que a bibliotecaria registre a devolucao de um livro. | HU02 |
| RF05 | O sistema deve permitir que a bibliotecaria registre o emprestimo de um livro. | HU03 |
| RF06 | (o seu: escreva aqui) | (de onde veio) |
​
### Requisitos nao funcionais
​
| # | Requisito funcional | Veio da |
|---|---|---|
| RF01 | O sistema deve permitir que a bibliotecaria cadastre um livro no acervo. | HU04 |
| RF02 | O sistema deve permitir que a bibliotecaria cadastre um leitor. | regra de acesso: so quem tem cadastro leva livro |
| RF03 | O sistema deve permitir que o leitor consulte a disponibilidade de um livro. | HU01 |
| RF04 | O sistema deve permitir que a bibliotecaria registre a devolucao de um livro. | HU02 |
| RF05 | O sistema deve permitir que a bibliotecaria registre o emprestimo de um livro. | HU03 |
| RF06 | (o seu: escreva aqui) | (de onde veio) |
​
### Requisitos nao funcionais
​
| # | Requisito funcional | Veio da |
|---|---|---|
| RF01 | O sistema deve permitir que a bibliotecaria cadastre um livro no acervo. | HU04 |
| RF02 | O sistema deve permitir que a bibliotecaria cadastre um leitor. | regra de acesso: so quem tem cadastro leva livro |
| RF03 | O sistema deve permitir que o leitor consulte a disponibilidade de um livro. | HU01 |
| RF04 | O sistema deve permitir que a bibliotecaria registre a devolucao de um livro. | HU02 |
| RF05 | O sistema deve permitir que a bibliotecaria registre o emprestimo de um livro. | HU03 |
| RF06 | (o seu: escreva aqui) | (de onde veio) |

### Requisitos nao funcionais

| # | Requisito nao funcional |
|---|---|
| RNF01 | A consulta de disponibilidade deve responder em menos de 3 segundos. |
| RNF02 | Somente usuarios identificados como bibliotecarios podem alterar o acervo. |

## 4. Diagramas (feitos em APS)
​
### Casos de uso
​
![Diagrama de casos de uso do BiblioTech](docs/casos-de-uso.svg)
​
### Classes
​
![Diagrama de classes do BiblioTech](docs/classes.svg)
## O BiblioTech completo (Aula 50)

As secoes anteriores descrevem a primeira versao do sistema (Aula 41), que trabalhava so na memoria. Esta secao descreve o sistema como ele e hoje, com banco de dados MariaDB e interface Swing.

### Como executar

No Codespace, dentro da pasta `bibliotech`:

    sudo service mariadb start
    sudo mariadb < banco.sql
    export DB_USER=bibliotech
    read -rs -p "Senha do banco: " DB_PASSWORD; echo; export DB_PASSWORD
    javac -cp ".:lib/*" *.java
    java -cp ".:lib/*" TelaPrincipal

A `TelaPrincipal` abre na area de trabalho do Codespace (porta 6080) e tem um botao para cada janela: Livros, Leitores, Emprestimos e Relatorios.

### Requisitos, onde estao e como verifico

| # | O que o sistema faz | Onde esta | Como verifico |
|---|---|---|---|
| RF01 | cadastrar um livro | `LivroDAO`, `TelaCadastroLivro` | `TesteCorrecoes` |
| RF02 | cadastrar um leitor | `LeitorDAO`, `TelaLeitores` | `TesteLeitores` |
| RF03 | consultar a disponibilidade de um livro | `EmprestimoDAO.livroDisponivel()`; relatorio Acervo e situacao | `TesteEmprestimos`, `TesteRelatorios` |
| RF04 | registrar a devolucao | `EmprestimoDAO.registrarDevolucao()`, `TelaEmprestimos` | `TesteEmprestimos` |
| RF05 | registrar o emprestimo | `EmprestimoDAO.registrarEmprestimo()`, `TelaEmprestimos` | `TesteEmprestimos` |
| HU05 | ver os emprestimos atrasados | `RelatorioDAO.emprestimosAtrasados()`, `TelaRelatorios` | `TesteRelatorios` |

Os quatro relatorios disponiveis na `TelaRelatorios`: Acervo e situacao, Emprestados agora, Atrasados e Por leitor (Nivel B). O botao Exportar CSV (Nivel A) salva o relatorio atual em um arquivo `.csv` na pasta `bibliotech/` separado por ponto e virgula (ignorado pelo Git).

Para rodar todos os testes:

    java -cp ".:lib/*" TesteCorrecoes
    java -cp ".:lib/*" TesteLeitores
    java -cp ".:lib/*" TesteEmprestimos
    java -cp ".:lib/*" TesteRelatorios
    java TesteRequisitos

### O que o BiblioTech ainda nao faz

- RNF02: nao ha login. Qualquer pessoa que abre o sistema pode cadastrar, emprestar e devolver.
- Dois balcoes ao mesmo tempo: o emprestimo pergunta e depois grava, sem transacao.
- Renovar emprestimo e cobrar multa.
- A `TelaBiblioteca` da Aula 40 continua no projeto como registro da primeira versao; ela nao usa o banco.
