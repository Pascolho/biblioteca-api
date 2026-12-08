package br.com.biblioteca.service;

import br.com.biblioteca.exception.LivroDuplicadoException;
import br.com.biblioteca.exception.LivroNaoEncontradoException;
import br.com.biblioteca.model.Livro;
import br.com.biblioteca.repository.LivroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LivroServiceTest {

    @Mock
    private LivroRepository repository;

    @InjectMocks
    private LivroService service;

    private Livro criarLivro(Long id, String titulo) {
        Livro livro = new Livro(titulo, "Machado de Assis", "Romance", 1899, new BigDecimal("39.90"));
        livro.setId(id);
        return livro;
    }

    @Test
    void deveCadastrarLivroValido() {
        Livro novo = criarLivro(null, "Dom Casmurro");
        Livro salvo = criarLivro(1L, "Dom Casmurro");
        when(repository.existsByTituloAndAutor("Dom Casmurro", "Machado de Assis")).thenReturn(false);
        when(repository.save(novo)).thenReturn(salvo);

        Livro resultado = service.cadastrar(novo);

        assertNotNull(resultado.getId());
        assertEquals("Dom Casmurro", resultado.getTitulo());
        verify(repository).save(novo);
    }

    @Test
    void deveListarTodosOsLivros() {
        when(repository.findAll()).thenReturn(List.of(criarLivro(1L, "Dom Casmurro"), criarLivro(2L, "Helena")));

        List<Livro> resultado = service.listar();

        assertEquals(2, resultado.size());
        verify(repository).findAll();
    }

    @Test
    void deveBuscarLivroPorIdExistente() {
        when(repository.findById(1L)).thenReturn(Optional.of(criarLivro(1L, "Dom Casmurro")));

        Livro resultado = service.buscarPorId(1L);

        assertEquals(1L, resultado.getId());
        assertEquals("Dom Casmurro", resultado.getTitulo());
    }

    @Test
    void deveAtualizarLivroExistente() {
        Livro existente = criarLivro(1L, "Dom Casmurro");
        Livro dados = criarLivro(null, "Quincas Borba");
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);

        Livro resultado = service.atualizar(1L, dados);

        assertEquals("Quincas Borba", resultado.getTitulo());
        verify(repository).save(existente);
    }

    @Test
    void deveExcluirLivroExistente() {
        when(repository.existsById(1L)).thenReturn(true);

        service.excluir(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void deveLancarExcecaoAoBuscarLivroInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(LivroNaoEncontradoException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void deveLancarExcecaoAoAtualizarLivroInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(LivroNaoEncontradoException.class,
                () -> service.atualizar(99L, criarLivro(null, "Helena")));
        verify(repository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoAoExcluirLivroInexistente() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(LivroNaoEncontradoException.class, () -> service.excluir(99L));
        verify(repository, never()).deleteById(any());
    }

    @Test
    void deveLancarExcecaoAoCadastrarLivroDuplicado() {
        Livro novo = criarLivro(null, "Dom Casmurro");
        when(repository.existsByTituloAndAutor("Dom Casmurro", "Machado de Assis")).thenReturn(true);

        assertThrows(LivroDuplicadoException.class, () -> service.cadastrar(novo));
        verify(repository, never()).save(any());
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoHaLivrosCadastrados() {
        List<Livro> resultado = service.listar();

        assertTrue(resultado.isEmpty());
    }
}
