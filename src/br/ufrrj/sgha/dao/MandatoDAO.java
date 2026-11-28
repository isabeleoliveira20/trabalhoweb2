package br.ufrrj.sgha.dao;

import java.time.LocalDate;
import java.util.List;

import br.ufrrj.sgha.model.Mandato;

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
}
