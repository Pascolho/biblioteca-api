package br.com.biblioteca.controller;

import br.com.biblioteca.exception.LivroNaoEncontradoException;
import br.com.biblioteca.model.Livro;
import br.com.biblioteca.service.LivroService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LivroController.class)
class LivroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LivroService service;

    private Livro criarLivro() {
        Livro livro = new Livro("Dom Casmurro", "Machado de Assis", "Romance", 1899, new BigDecimal("39.90"));
        livro.setId(1L);
        return livro;
    }

    @Test
    void deveListarLivros() throws Exception {
        when(service.listar()).thenReturn(List.of(criarLivro()));

        mockMvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Dom Casmurro"));
    }

    @Test
    void deveBuscarLivroPorId() throws Exception {
        when(service.buscarPorId(1L)).thenReturn(criarLivro());

        mockMvc.perform(get("/livros/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.autor").value("Machado de Assis"));
    }

    @Test
    void deveCadastrarLivro() throws Exception {
        when(service.cadastrar(any(Livro.class))).thenReturn(criarLivro());

        String json = """
                {"titulo":"Dom Casmurro","autor":"Machado de Assis","genero":"Romance",
                 "anoPublicacao":1899,"preco":39.90}
                """;

        mockMvc.perform(post("/livros").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void deveExcluirLivro() throws Exception {
        mockMvc.perform(delete("/livros/1"))
                .andExpect(status().isNoContent());

        verify(service).excluir(1L);
    }

    @Test
    void deveRetornar404AoBuscarLivroInexistente() throws Exception {
        when(service.buscarPorId(99L)).thenThrow(new LivroNaoEncontradoException(99L));

        mockMvc.perform(get("/livros/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Livro não encontrado com o id 99"));
    }

    @Test
    void deveRetornar400AoCadastrarLivroInvalido() throws Exception {
        mockMvc.perform(post("/livros").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
}
