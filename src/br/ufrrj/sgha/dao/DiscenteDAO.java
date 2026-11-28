package br.ufrrj.sgha.dao;

import java.util.Optional;

import jakarta.persistence.NoResultException;

import br.ufrrj.sgha.model.Discente;

public class DiscenteDAO extends DAOGenerico<Discente> {

    public DiscenteDAO() {
        super(Discente.class);
    }

    public Optional<Discente> buscarPorMatricula(String matricula) {
        try {
            return Optional.of(emAberto(em -> em.createQuery(
                    "SELECT discente FROM Discente discente WHERE discente.matricula = :matricula",
                    Discente.class)
                    .setParameter("matricula", matricula)
                    .getSingleResult()));
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }
}
