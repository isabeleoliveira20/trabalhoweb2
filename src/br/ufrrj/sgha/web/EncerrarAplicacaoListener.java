package br.ufrrj.sgha.web;

import br.ufrrj.sgha.persistencia.JPAUtil;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class EncerrarAplicacaoListener implements ServletContextListener {

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        JPAUtil.encerrar();
    }
}
