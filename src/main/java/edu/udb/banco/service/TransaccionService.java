package edu.udb.banco.service;

import edu.udb.banco.dao.CuentaBancariaDAO;
import edu.udb.banco.dao.BaseDAO;
import edu.udb.banco.model.CuentaBancaria;
import edu.udb.banco.model.Transaccion;
import edu.udb.banco.model.Usuario;
import edu.udb.banco.config.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class TransaccionService {

    private final CuentaBancariaDAO cuentaDAO = new CuentaBancariaDAO();

    /** Deposita dinero en una cuenta */
    public void depositar(String numeroCuenta, BigDecimal monto, Usuario ejecutor) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();

            CuentaBancaria cuenta = session.get(CuentaBancaria.class, numeroCuenta);
            if (cuenta == null) throw new IllegalArgumentException("Cuenta no encontrada");

            cuenta.setSaldo(cuenta.getSaldo().add(monto));
            session.update(cuenta);

            Transaccion t = new Transaccion();
            t.setMonto(monto);
            t.setTipo("DEPOSITO");
            t.setCuentaDestino(numeroCuenta);
            t.setUsuarioEjecutor(ejecutor);
            t.setFechaTransaccion(new Date());
            session.save(t);

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    /** Retira dinero de una cuenta */
    public void retirar(String numeroCuenta, BigDecimal monto, Usuario ejecutor) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();

            CuentaBancaria cuenta = session.get(CuentaBancaria.class, numeroCuenta);
            if (cuenta == null) throw new IllegalArgumentException("Cuenta no encontrada");
            if (cuenta.getSaldo().compareTo(monto) < 0)
                throw new IllegalArgumentException("Saldo insuficiente");

            cuenta.setSaldo(cuenta.getSaldo().subtract(monto));
            session.update(cuenta);

            Transaccion t = new Transaccion();
            t.setMonto(monto);
            t.setTipo("RETIRO");
            t.setCuentaOrigen(numeroCuenta);
            t.setUsuarioEjecutor(ejecutor);
            t.setFechaTransaccion(new Date());
            session.save(t);

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    /** Transfiere entre dos cuentas del mismo banco */
    public void transferir(String cuentaOrigen, String cuentaDestino, BigDecimal monto, Usuario ejecutor) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();

            CuentaBancaria origen = session.get(CuentaBancaria.class, cuentaOrigen);
            CuentaBancaria destino = session.get(CuentaBancaria.class, cuentaDestino);

            if (origen == null || destino == null)
                throw new IllegalArgumentException("Una de las cuentas no existe");
            if (origen.getSaldo().compareTo(monto) < 0)
                throw new IllegalArgumentException("Saldo insuficiente");

            origen.setSaldo(origen.getSaldo().subtract(monto));
            destino.setSaldo(destino.getSaldo().add(monto));
            session.update(origen);
            session.update(destino);

            Transaccion t = new Transaccion();
            t.setMonto(monto);
            t.setTipo("TRANSFERENCIA");
            t.setCuentaOrigen(cuentaOrigen);
            t.setCuentaDestino(cuentaDestino);
            t.setUsuarioEjecutor(ejecutor);
            t.setFechaTransaccion(new Date());
            session.save(t);

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    /**
     * Operación del dependiente: deposita o retira con comisión del 5%.
     */
    public void operacionDependiente(String numeroCuenta, BigDecimal monto,
                                      String tipo, Usuario dependiente) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();

            CuentaBancaria cuenta = session.get(CuentaBancaria.class, numeroCuenta);
            if (cuenta == null) throw new IllegalArgumentException("Cuenta no encontrada");

            BigDecimal comision = monto.multiply(new BigDecimal("0.05"));

            if ("DEPOSITO".equals(tipo)) {
                cuenta.setSaldo(cuenta.getSaldo().add(monto));
            } else {
                if (cuenta.getSaldo().compareTo(monto) < 0)
                    throw new IllegalArgumentException("Saldo insuficiente");
                cuenta.setSaldo(cuenta.getSaldo().subtract(monto));
            }
            session.update(cuenta);

            Transaccion t = new Transaccion();
            t.setMonto(monto);
            t.setTipo(tipo);
            t.setCuentaOrigen(tipo.equals("RETIRO") ? numeroCuenta : null);
            t.setCuentaDestino(tipo.equals("DEPOSITO") ? numeroCuenta : null);
            t.setUsuarioEjecutor(dependiente);
            t.setComisionDependiente(comision);
            t.setFechaTransaccion(new Date());
            session.save(t);

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    public List<CuentaBancaria> buscarCuentasPorDui(String dui) {
        return cuentaDAO.buscarPorDui(dui);
    }
}
