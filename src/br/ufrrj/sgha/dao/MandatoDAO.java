package br.ufrrj.sgha.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import br.ufrrj.sgha.model.Mandato;
import jakarta.persistence.NoResultException;

public class MandatoDAO extends DAOGenerico<Mandato> {

    public MandatoDAO() {
        super(Mandato.class);
    }

    public List<Mandato> listarVigentesEm(LocalDate data) {
        return emAberto(em -> em.createQuery(
                "SELECT mandato FROM Mandato mandato "
                        + "WHERE mandato.ativo = true AND mandato.dataInicio <= :data "
                        + "AND (mandato.dataFim IS NULL OR mandato.dataFim >= :data) "
                        + "ORDER BY mandato.servidor.nomeCompleto",
                Mandato.class)
                .setParameter("data", data)
                .getResultList());
    }

    public Optional<Mandato> buscarVigentePorId(Long id, LocalDate data) {
        try {
            return Optional.of(emAberto(em -> em.createQuery(
                    "SELECT mandato FROM Mandato mandato "
                            + "JOIN FETCH mandato.servidor servidor "
                            + "WHERE mandato.id = :id AND mandato.ativo = true "
                            + "AND mandato.dataInicio <= :data "
                            + "AND (mandato.dataFim IS NULL OR mandato.dataFim >= :data)",
                    Mandato.class)
                    .setParameter("id", id)
                    .setParameter("data", data)
                    .getSingleResult()));
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }
}
