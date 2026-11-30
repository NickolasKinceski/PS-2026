import java.sql.Connection;
import java.sql.PreparedStatement;

public class TesteEmprestimos {
    private static int passaram = 0;
    private static int falharam = 0;

    private static void verificar(String requisito, boolean condicao) {
        if (condicao) {
            passaram++;
            System.out.println("OK      " + requisito);
        } else {
            falharam++;
            System.out.println("FALHOU  " + requisito);
        }
    }

    public static void main(String[] args) throws Exception {
        LivroDAO livros = new LivroDAO();
        LeitorDAO leitores = new LeitorDAO();
        EmprestimoDAO dao = new EmprestimoDAO();

        String t1 = "Livro Teste 1 Aula 49";
        String t2 = "Livro Teste 2 Aula 49";
        String mat = "TESTE-49";

        for (String t : new String[]{t1, t2}) {
            for (Livro l : livros.buscarLivrosPorTitulo(t)) {
                try (Connection c = Conexao.conectar();
                     PreparedStatement ps = c.prepareStatement("DELETE FROM emprestimos WHERE livro_id = ?")) {
                    ps.setInt(1, l.getId());
                    ps.executeUpdate();
                }
                livros.excluirLivro(l.getId());
            }
        }
        Leitor sobra = leitores.buscarLeitorPorMatricula(mat);
        if (sobra != null) leitores.excluirLeitor(sobra.getId());

        livros.adicionarLivro(t1, "Autor 1", 2020);
        livros.adicionarLivro(t2, "Autor 2", 2021);
        leitores.adicionarLeitor("Leitor 49", mat, 1);

        int id1 = livros.buscarLivrosPorTitulo(t1).get(0).getId();
        int id2 = livros.buscarLivrosPorTitulo(t2).get(0).getId();
        Leitor leitor = leitores.buscarLeitorPorMatricula(mat);

        verificar("RF03 livro recem cadastrado esta disponivel", dao.livroDisponivel(id1));
        verificar("Regra 1: livro inexistente e recusado", "Livro não encontrado.".equals(dao.registrarEmprestimo(-999, mat)));
        verificar("Regra 2: leitor inexistente e recusado", "Leitor não encontrado.".equals(dao.registrarEmprestimo(id1, "NAO-EXISTE")));
        verificar("RF05 emprestimo valido retorna OK", "OK".equals(dao.registrarEmprestimo(id1, mat)));
        verificar("RF03 livro emprestado deixa de estar disponivel", !dao.livroDisponivel(id1));
        verificar("Contador de emprestimos em aberto do leitor sobe", dao.contarEmAbertoPorLeitor(leitor.getId()) == 1);
        verificar("Regra 3: emprestar livro ja emprestado e recusado", "Este livro já está emprestado.".equals(dao.registrarEmprestimo(id1, mat)));
        verificar("Regra 4: leitor no limite e recusado", dao.registrarEmprestimo(id2, mat).startsWith("O leitor atingiu o limite"));
        verificar("Emprestimo em aberto aparece na listagem", !dao.listarEmAberto().isEmpty());
        verificar("RF04 devolucao do livro retorna true", dao.registrarDevolucao(id1));
        verificar("RF04 devolver novamente o mesmo livro retorna false", !dao.registrarDevolucao(id1));
        verificar("RF03 livro devolvido volta a ficar disponivel", dao.livroDisponivel(id1));
        verificar("Contador do leitor volta a zero", dao.contarEmAbertoPorLeitor(leitor.getId()) == 0);
        verificar("Leitor pode pegar outro livro apos devolver", "OK".equals(dao.registrarEmprestimo(id2, mat)));

        dao.registrarDevolucao(id2);
        for (int id : new int[]{id1, id2}) {
            try (Connection c = Conexao.conectar();
                 PreparedStatement ps = c.prepareStatement("DELETE FROM emprestimos WHERE livro_id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            livros.excluirLivro(id);
        }
        leitores.excluirLeitor(leitor.getId());
        verificar("o teste limpou o que criou", livros.buscarLivrosPorTitulo(t1).isEmpty() && leitores.buscarLeitorPorMatricula(mat) == null);

        System.out.println("\n" + passaram + " passaram, " + falharam + " falharam.");
    }
}
