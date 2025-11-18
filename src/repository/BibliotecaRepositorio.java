package repository;

import model.Recurso;
import model.Usuario;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Simula a persistência em memória para Recurso e Usuário.
 */
public class BibliotecaRepositorio {
    // Agregação: Listas internas (objetos existem fora da Biblioteca)
    private final List<Recurso> acervo = new ArrayList<>();
    private final List<Usuario> usuarios = new ArrayList<>();

    // ... Métodos para gerenciar o acervo e usuários (CRUD básico)
    public void adicionarRecurso(Recurso r) {
        if (acervo.stream().anyMatch(re -> re.getId().equals(r.getId()))) {
            throw new IllegalArgumentException("Recurso com este ID já existe.");
        }
        acervo.add(r);
    }

    public Optional<Recurso> buscarRecurso(String id) {
        return acervo.stream().filter(r -> r.getId().equals(id)).findFirst();
    }

    public List<Recurso> listarAcervo() {
        return new ArrayList<>(acervo); // Encapsulamento: retorna cópia
    }

    public void adicionarUsuario(Usuario u) {
        usuarios.add(u);
    }

    public Optional<Usuario> buscarUsuario(String id) {
        return usuarios.stream().filter(u -> u.getId().equals(id)).findFirst();
    }

    public List<Usuario> listarUsuarios() {
        return new ArrayList<>(usuarios);
    }
}