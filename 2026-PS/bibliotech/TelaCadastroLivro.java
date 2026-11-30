import javax.swing.*;
import java.awt.*;

public class TelaCadastroLivro extends JDialog {

    private final LivroDAO dao;
    private final Runnable aoSalvar;

    private final JTextField campoTitulo = new JTextField(22);
    private final JTextField campoAutor = new JTextField(22);
    private final JTextField campoAno = new JTextField(6);

    public TelaCadastroLivro(JFrame pai, LivroDAO dao, Runnable aoSalvar) {
        super(pai, "Novo Livro", true);
        this.dao = dao;
        this.aoSalvar = aoSalvar;

        setSize(380, 220);
        setLocationRelativeTo(pai);
        setLayout(new GridBagLayout());

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; add(new JLabel("Título:"), c);
        c.gridx = 1; add(campoTitulo, c);

        c.gridx = 0; c.gridy = 1; add(new JLabel("Autor:"), c);
        c.gridx = 1; add(campoAutor, c);

        c.gridx = 0; c.gridy = 2; add(new JLabel("Ano:"), c);
        c.gridx = 1; add(campoAno, c);

        JButton botaoSalvar = new JButton("Salvar");
        c.gridx = 1; c.gridy = 3; add(botaoSalvar, c);

        botaoSalvar.addActionListener(e -> salvar());
    }

    private void salvar() {
        try {
            String titulo = campoTitulo.getText().trim();
            String autor = campoAutor.getText().trim();
            int ano = Integer.parseInt(campoAno.getText().trim());

            ValidadorLivro.validar(titulo, autor, ano);

            if (dao.adicionarLivro(titulo, autor, ano)) {
                if (aoSalvar != null) aoSalvar.run();
                dispose();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "O ano deve ser um número inteiro.");
        } catch (LivroInvalidoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, "Erro ao conectar ao banco de dados.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
