package edu.udb.banco.dao;

import edu.udb.banco.model.Usuario;
import org.hibernate.Session;
import java.util.List;

public class UsuarioDAO extends BaseDAO<Usuario> {

    public UsuarioDAO() {
        super(Usuario.class);
    }

    /** Busca usuario por email y contraseña (login) */
    public Usuario login(String email, String password) {
        Session session = getSession();
        try {
            return session.createQuery(
                "FROM Usuario u WHERE u.email = :email AND u.password = :password",
                Usuario.class)
                .setParameter("email", email)
                .setParameter("password", password)
                .uniqueResult();
        } finally {
            session.close();
        }
    }

    /** Busca usuario por DUI */
    public Usuario buscarPorDui(String dui) {
        Session session = getSession();
        try {
            return session.createQuery(
                "FROM Usuario u WHERE u.dui = :dui", Usuario.class)
                .setParameter("dui", dui)
                .uniqueResult();
        } finally {
            session.close();
        }
    }

    /** Lista todos los usuarios con un rol específico */
    public List<Usuario> listarPorRol(String nombreRol) {
        Session session = getSession();
        try {
            return session.createQuery(
                "FROM Usuario u WHERE u.rol.nombreRol = :rol", Usuario.class)
                .setParameter("rol", nombreRol)
                .list();
        } finally {
            session.close();
        }
    }
}
