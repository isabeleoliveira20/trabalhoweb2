package br.ufrrj.sgha.dao;

import java.time.LocalDate;
import java.util.Optional;

import jakarta.persistence.NoResultException;

import br.ufrrj.sgha.model.UsuarioServidor;

public class UsuarioServidorDAO extends DAOGenerico<UsuarioServidor> {

    public UsuarioServidorDAO() {
        super(UsuarioServidor.class);
    }

    public Optional<UsuarioServidor> buscarPorLogin(String login) {
        try {
            return Optional.of(emAberto(em -> em.createQuery(
                    "SELECT servidor FROM UsuarioServidor servidor WHERE servidor.login = :login",
                    UsuarioServidor.class)
                    .setParameter("login", login)
                    .getSingleResult()));
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    /** Retorna o usuário somente se houver vínculo ativo e vigente na data consultada. */
    public Optional<UsuarioServidor> buscarComMandatoVigente(String login, LocalDate data) {
        try {
            return Optional.of(emAberto(em -> em.createQuery(
                    "SELECT DISTINCT servidor FROM UsuarioServidor servidor "
                            + "JOIN FETCH servidor.mandatos mandato "
                            + "WHERE servidor.login = :login AND mandato.ativo = true "
                            + "AND mandato.dataInicio <= :data "
                            + "AND (mandato.dataFim IS NULL OR mandato.dataFim >= :data)",
                    UsuarioServidor.class)
                    .setParameter("login", login)
                    .setParameter("data", data)
                    .getSingleResult()));
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }
}
