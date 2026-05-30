package edu.udb.banco.dao;

import edu.udb.banco.model.CuentaBancaria;
import org.hibernate.Session;
import java.util.List;

public class CuentaBancariaDAO extends BaseDAO<CuentaBancaria> {

    public CuentaBancariaDAO() {
        super(CuentaBancaria.class);
    }

    /** Obtiene todas las cuentas de un cliente por su DUI */
    public List<CuentaBancaria> buscarPorDui(String dui) {
        Session session = getSession();
        try {
            return session.createQuery(
                "FROM CuentaBancaria c WHERE c.cliente.dui = :dui", CuentaBancaria.class)
                .setParameter("dui", dui)
                .list();
        } finally {
            session.close();
        }
    }

    /** Cuenta cuántas cuentas tiene un cliente (máximo 3) */
    public long contarCuentasPorCliente(int idCliente) {
        Session session = getSession();
        try {
            return session.createQuery(
                "SELECT COUNT(c) FROM CuentaBancaria c WHERE c.cliente.idUsuario = :id", Long.class)
                .setParameter("id", idCliente)
                .uniqueResult();
        } finally {
            session.close();
        }
    }

    /** Busca una cuenta por su número */
    public CuentaBancaria buscarPorNumero(String numeroCuenta) {
        Session session = getSession();
        try {
            return session.get(CuentaBancaria.class, numeroCuenta);
        } finally {
            session.close();
        }
    }
}
