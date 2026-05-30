package edu.udb.banco.dao;

import edu.udb.banco.config.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;

/**
 * DAO genérico con operaciones CRUD básicas.
 * Todos los DAOs específicos extienden esta clase.
 */
public abstract class BaseDAO<T> {

    private final Class<T> clazz;

    public BaseDAO(Class<T> clazz) {
        this.clazz = clazz;
    }

    protected Session getSession() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    public void guardar(T objeto) {
        Session session = getSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.save(objeto);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    public void actualizar(T objeto) {
        Session session = getSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.update(objeto);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    public void eliminar(T objeto) {
        Session session = getSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.delete(objeto);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    public T buscarPorId(int id) {
        Session session = getSession();
        try {
            return session.get(clazz, id);
        } finally {
            session.close();
        }
    }

    @SuppressWarnings("unchecked")
    public List<T> listarTodos() {
        Session session = getSession();
        try {
            return session.createQuery("FROM " + clazz.getSimpleName(), clazz).list();
        } finally {
            session.close();
        }
    }
}
