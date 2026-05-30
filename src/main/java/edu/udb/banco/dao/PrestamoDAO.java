package edu.udb.banco.dao;

import edu.udb.banco.model.Prestamo;
import org.hibernate.Session;
import java.util.List;

public class PrestamoDAO extends BaseDAO<Prestamo> {

    public PrestamoDAO() {
        super(Prestamo.class);
    }

    /** Lista préstamos pendientes (EN_ESPERA) de una sucursal */
    public List<Prestamo> listarPendientesPorSucursal(int idSucursal) {
        Session session = getSession();
        try {
            return session.createQuery(
                "FROM Prestamo p WHERE p.estado = 'EN_ESPERA' " +
                "AND p.cajero.idUsuario IN " +
                "(SELECT e.usuario.idUsuario FROM Empleado e WHERE e.sucursal.idSucursal = :idSucursal)",
                Prestamo.class)
                .setParameter("idSucursal", idSucursal)
                .list();
        } finally {
            session.close();
        }
    }

    /** Lista todos los préstamos de un cliente */
    public List<Prestamo> listarPorCliente(int idCliente) {
        Session session = getSession();
        try {
            return session.createQuery(
                "FROM Prestamo p WHERE p.cliente.idUsuario = :id", Prestamo.class)
                .setParameter("id", idCliente)
                .list();
        } finally {
            session.close();
        }
    }
}
