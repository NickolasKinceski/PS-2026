CREATE DATABASE IF NOT EXISTS bibliotech
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE bibliotech;

CREATE TABLE IF NOT EXISTS livros (
    id INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(200) NOT NULL,
    autor VARCHAR(150) NOT NULL,
    ano INT NOT NULL
);

CREATE TABLE IF NOT EXISTS leitores (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    matricula VARCHAR(20) NOT NULL UNIQUE,
    limite_emprestimos INT NOT NULL DEFAULT 3
);

CREATE TABLE IF NOT EXISTS emprestimos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    livro_id INT NOT NULL,
    leitor_id INT NOT NULL,
    data_retirada DATE NOT NULL,
    data_prevista DATE NOT NULL,
    data_devolucao DATE NULL,
    CONSTRAINT fk_emprestimo_livro FOREIGN KEY (livro_id) REFERENCES livros(id),
    CONSTRAINT fk_emprestimo_leitor FOREIGN KEY (leitor_id) REFERENCES leitores(id)
);
