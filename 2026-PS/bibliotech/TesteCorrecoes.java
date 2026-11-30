public class TesteCorrecoes {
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

    public static void main(String[] args) {
        LivroDAO dao = new LivroDAO();
        String titulo = "Livro Teste Aula 47";
        for (Livro l : dao.buscarLivrosPorTitulo(titulo)) {
            dao.excluirLivro(l.getId());
        }

        verificar("P3 cadastro valido e salvo", dao.adicionarLivro(titulo, "Autor Teste", 2024));
        var lista = dao.buscarLivrosPorTitulo(titulo);
        verificar("P3 livro cadastrado aparece na busca por titulo", !lista.isEmpty());

        if (!lista.isEmpty()) {
            Livro doBanco = dao.buscarLivroPorId(lista.get(0).getId());
            verificar("P1 livro da busca por id nasce disponivel", doBanco != null && doBanco.estaDisponivel());
            dao.excluirLivro(lista.get(0).getId());
        }
        verificar("P3 o teste limpou o que criou", dao.buscarLivrosPorTitulo(titulo).isEmpty());
        verificar("P5 escrita em registro inexistente retorna false", !dao.excluirLivro(-999));

        System.out.println("\n" + passaram + " passaram, " + falharam + " falharam.");
    }
}
