import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class TesteRelatorios {

    private static int passaram = 0;
    private static int falharam = 0;

    private static void verificar(String requisito, boolean condicao) {
        if (condicao) {
            passaram = passaram + 1;
            System.out.println("OK      " + requisito);
        } else {
            falharam = falharam + 1;
            System.out.println("FALHOU  " + requisito);
        }
    }

    private static void sql(String comando, int id) throws SQLException {
        try (Connection conexao = Conexao.conectar();
             PreparedStatement c = conexao.prepareStatement(comando)) {
            c.setInt(1, id);
            c.executeUpdate();
        }
    }

    private static Object[] linha(List<Object[]> linhas, int coluna, Object valor) {
        for (Object[] l : linhas) {
            if (String.valueOf(l[coluna]).equals(String.valueOf(valor))) {
                return l;
            }
        }
        return null;
    }

    public static void main(String[] args) throws Exception {
        LivroDAO livros = new LivroDAO();
        LeitorDAO leitores = new LeitorDAO();
        EmprestimoDAO emprestimos = new EmprestimoDAO();
        RelatorioDAO dao = new RelatorioDAO();

        String titulo = "Livro de teste da Aula 50";
        String matricula = "TESTE-50";

        limpar(livros, leitores, titulo, matricula);
        livros.adicionarLivro(titulo, "Turma de PS", 2026);
        leitores.adicionarLeitor("Leitor de Teste", matricula, 2);
        int livroId = livros.buscarLivrosPorTitulo(titulo).get(0).getId();

        Object[] l = linha(dao.acervoComSituacao(), 0, livroId);
        verificar("RF03 livro sem emprestimo aparece como disponivel",
            l != null && "disponível".equals(l[4]));
        verificar("o acervo do relatorio tem todos os livros do cadastro",
            dao.acervoComSituacao().size() == livros.listarLivros().size());

        emprestimos.registrarEmprestimo(livroId, matricula);

        l = linha(dao.acervoComSituacao(), 0, livroId);
        verificar("RF03 livro emprestado aparece como emprestado",
            l != null && "emprestado".equals(l[4]));
        verificar("HU03 emprestimo aparece nos emprestados agora",
            linha(dao.emprestimosEmAberto(), 0, titulo) != null);
        verificar("HU05 emprestimo dentro do prazo nao aparece nos atrasados",
            linha(dao.emprestimosAtrasados(), 0, titulo) == null);

        sql("UPDATE emprestimos SET data_prevista = DATE_SUB(CURDATE(), INTERVAL 3 DAY) " +
            "WHERE livro_id = ?", livroId);

        l = linha(dao.emprestimosAtrasados(), 0, titulo);
        verificar("HU05 emprestimo com prazo vencido aparece nos atrasados", l != null);
        verificar("HU05 o relatorio conta 3 dias de atraso",
            l != null && "3".equals(String.valueOf(l[4])));

        emprestimos.registrarDevolucao(livroId);

        verificar("HU05 livro devolvido sai dos atrasados",
            linha(dao.emprestimosAtrasados(), 0, titulo) == null);

        // Nível B: verificações do relatório por leitor
        l = linha(dao.emprestimosPorLeitor(), 1, matricula);
        verificar("Nivel B: leitor aparece no relatorio com 1 emprestimo e 0 em maos",
            l != null && "1".equals(String.valueOf(l[2])) && "0".equals(String.valueOf(l[3])));
        verificar("Nivel B: relatorio por leitor inclui todos os leitores cadastrados",
            dao.emprestimosPorLeitor().size() == leitores.listarLeitores().size());

        limpar(livros, leitores, titulo, matricula);
        verificar("o teste limpou o que criou",
            livros.buscarLivrosPorTitulo(titulo).isEmpty()
            && leitores.buscarLeitorPorMatricula(matricula) == null);

        System.out.println();
        System.out.println(passaram + " passaram, " + falharam + " falharam.");
    }

    private static void limpar(LivroDAO livros, LeitorDAO leitores,
            String titulo, String matricula) throws SQLException {
        for (Livro livro : livros.buscarLivrosPorTitulo(titulo)) {
            sql("DELETE FROM emprestimos WHERE livro_id = ?", livro.getId());
            livros.excluirLivro(livro.getId());
        }
        Leitor leitor = leitores.buscarLeitorPorMatricula(matricula);
        if (leitor != null) {
            leitores.excluirLeitor(leitor.getId());
        }
    }
}
