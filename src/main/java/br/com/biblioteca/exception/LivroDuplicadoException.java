package br.com.biblioteca.exception;

public class LivroDuplicadoException extends RuntimeException {

    public LivroDuplicadoException(String titulo, String autor) {
        super("Já existe um livro com o título '" + titulo + "' do autor '" + autor + "'");
    }
}
