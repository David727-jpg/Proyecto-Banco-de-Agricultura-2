package edu.udb.banco.bean;

import edu.udb.banco.model.CuentaBancaria;
import edu.udb.banco.model.Transaccion;
import edu.udb.banco.service.UsuarioService;
import edu.udb.banco.config.HibernateUtil;
import org.hibernate.Session;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import java.util.ArrayList;
import java.util.List;

@ManagedBean(name = "clienteBean")
@ViewScoped
public class ClienteBean {

    @ManagedProperty(value = "#{sessionBean}")
    private SessionBean sessionBean;

    private final UsuarioService usuarioService = new UsuarioService();

    private List<CuentaBancaria> misCuentas;
    private List<Transaccion>    movimientosRecientes;

    /** Carga las cuentas del cliente logueado */
    public List<CuentaBancaria> getMisCuentas() {
        if (misCuentas == null) {
            misCuentas = usuarioService.obtenerCuentasCliente(
                sessionBean.getUsuarioActual().getDui());
        }
        return misCuentas;
    }

    public List<Transaccion> getMovimientosRecientes() {
        if (movimientosRecientes == null) {
            movimientosRecientes = cargarMovimientos();
        }
        return movimientosRecientes;
    }

    private List<Transaccion> cargarMovimientos() {
        List<CuentaBancaria> cuentas = getMisCuentas();
        if (cuentas == null || cuentas.isEmpty()) return new ArrayList<>();

        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            // Obtener numeros de cuenta del cliente
            List<String> numeros = new ArrayList<>();
            for (CuentaBancaria c : cuentas) numeros.add(c.getNumeroCuenta());

            return session.createQuery(
                "FROM Transaccion t WHERE t.cuentaOrigen IN :nums OR t.cuentaDestino IN :nums " +
                "ORDER BY t.fechaTransaccion DESC", Transaccion.class)
                .setParameter("nums", numeros)
                .setMaxResults(20)
                .list();
        } finally {
            session.close();
        }
    }

    /** Crea una cuenta nueva para el cliente */
    public void crearCuenta() {
        try {
            usuarioService.crearCuenta(sessionBean.getUsuarioActual());
            misCuentas = null; // fuerza recarga
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Cuenta creada exitosamente.", null));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
        }
    }

    public boolean isPuedeCrearCuenta() {
        return getMisCuentas().size() < 3;
    }

    public void setSessionBean(SessionBean s) { this.sessionBean = s; }
}
