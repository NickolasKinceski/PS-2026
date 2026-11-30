import java.time.Year;

public class ValidadorLivro {
    public static void validar(String titulo, String autor, int ano) throws LivroInvalidoException {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new LivroInvalidoException("O título é obrigatório.");
        }
        if (autor == null || autor.trim().isEmpty()) {
            throw new LivroInvalidoException("O autor é obrigatório.");
        }
        int anoAtual = Year.now().getValue();
        if (ano < 1450 || ano > anoAtual) {
            throw new LivroInvalidoException("O ano deve ficar entre 1450 e " + anoAtual + ".");
        }
    }
}
