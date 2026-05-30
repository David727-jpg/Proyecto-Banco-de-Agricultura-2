package edu.udb.banco.service;

import edu.udb.banco.dao.CuentaBancariaDAO;
import edu.udb.banco.dao.UsuarioDAO;
import edu.udb.banco.model.CuentaBancaria;
import edu.udb.banco.model.Rol;
import edu.udb.banco.model.Usuario;
import edu.udb.banco.config.HibernateUtil;
import org.hibernate.Session;
import java.util.Date;
import java.util.List;
import java.util.Random;

public class UsuarioService {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final CuentaBancariaDAO cuentaDAO = new CuentaBancariaDAO();

    /** Login del sistema */
    public Usuario login(String email, String password) {
        return usuarioDAO.login(email, password);
    }

    /** Registra un nuevo cliente */
    public void registrarCliente(Usuario usuario) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            // Rol ID 1 = Cliente (debe estar en la BD)
            Rol rolCliente = session.get(Rol.class, 1);
            usuario.setRol(rolCliente);
            session.close();
        } catch (Exception e) {
            session.close();
        }
        usuarioDAO.guardar(usuario);
    }

    /**
     * Crea una nueva cuenta bancaria para un cliente.
     * Valida que no tenga más de 3 cuentas.
     */
    public CuentaBancaria crearCuenta(Usuario cliente) {
        long totalCuentas = cuentaDAO.contarCuentasPorCliente(cliente.getIdUsuario());
        if (totalCuentas >= 3) {
            throw new IllegalStateException("El cliente ya tiene el máximo de 3 cuentas permitidas.");
        }

        CuentaBancaria cuenta = new CuentaBancaria();
        cuenta.setNumeroCuenta(generarNumeroCuenta());
        cuenta.setCliente(cliente);
        cuenta.setFechaApertura(new Date());
        cuentaDAO.guardar(cuenta);
        return cuenta;
    }

    /** Genera un número de cuenta único aleatorio */
    private String generarNumeroCuenta() {
        Random random = new Random();
        String numero;
        do {
            numero = String.valueOf(100000000L + (long)(random.nextDouble() * 900000000L));
        } while (cuentaDAO.buscarPorNumero(numero) != null);
        return numero;
    }

    public Usuario buscarPorDui(String dui) {
        return usuarioDAO.buscarPorDui(dui);
    }

    public List<CuentaBancaria> obtenerCuentasCliente(String dui) {
        return cuentaDAO.buscarPorDui(dui);
    }
}
