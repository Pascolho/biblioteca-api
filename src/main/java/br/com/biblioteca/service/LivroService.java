package br.com.biblioteca.service;

import br.com.biblioteca.exception.LivroDuplicadoException;
import br.com.biblioteca.exception.LivroNaoEncontradoException;
import br.com.biblioteca.model.Livro;
import br.com.biblioteca.repository.LivroRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LivroService {

    private static final Logger logger = LoggerFactory.getLogger(LivroService.class);

    private final LivroRepository repository;

    public LivroService(LivroRepository repository) {
        this.repository = repository;
    }

    public Livro cadastrar(Livro livro) {
        if (repository.existsByTituloAndAutor(livro.getTitulo(), livro.getAutor())) {
            logger.warn("Cadastro recusado: o livro '{}' já existe", livro.getTitulo());
            throw new LivroDuplicadoException(livro.getTitulo(), livro.getAutor());
        }
        Livro salvo = repository.save(livro);
        logger.info("Livro cadastrado com o id {}", salvo.getId());
        return salvo;
    }

    public List<Livro> listar() {
        return repository.findAll();
    }

    public Livro buscarPorId(Long id) {
        return repository.findById(id).orElseThrow(() -> {
            logger.warn("Livro com o id {} não foi encontrado", id);
            return new LivroNaoEncontradoException(id);
        });
    }

    public Livro atualizar(Long id, Livro dados) {
        Livro livro = buscarPorId(id);
        livro.setTitulo(dados.getTitulo());
        livro.setAutor(dados.getAutor());
        livro.setGenero(dados.getGenero());
        livro.setAnoPublicacao(dados.getAnoPublicacao());
        livro.setPreco(dados.getPreco());
        Livro salvo = repository.save(livro);
        logger.info("Livro com o id {} atualizado", id);
        return salvo;
    }

    public void excluir(Long id) {
        if (!repository.existsById(id)) {
            logger.warn("Livro com o id {} não foi encontrado", id);
            throw new LivroNaoEncontradoException(id);
        }
        repository.deleteById(id);
        logger.info("Livro com o id {} excluído", id);
    }
}
