package edu.udb.banco.bean;

import edu.udb.banco.model.CuentaBancaria;
import edu.udb.banco.model.Usuario;
import edu.udb.banco.service.UsuarioService;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import java.math.BigDecimal;
import java.util.List;

@ManagedBean(name = "cajeroBean")
@ViewScoped
public class CajeroBean {

    // --- Formulario nuevo usuario ---
    private Usuario nuevoUsuario = new Usuario();

    // --- Búsqueda por DUI ---
    private String duiBusqueda;
    private Usuario clienteEncontrado;
    private List<CuentaBancaria> cuentasCliente;
    private String mensajeError;

    // --- Stats del dashboard ---
    private int totalOperaciones = 0;
    private int totalPrestamos   = 0;
    private int totalClientes    = 0;

    @ManagedProperty(value = "#{sessionBean}")
    private SessionBean sessionBean;

    private final UsuarioService usuarioService = new UsuarioService();

    /** Registra un nuevo cliente en el banco */
    public void registrarCliente() {
        try {
            usuarioService.registrarCliente(nuevoUsuario);
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Cliente " + nuevoUsuario.getNombreCompleto() + " registrado exitosamente.", null));
            nuevoUsuario = new Usuario();
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Error al registrar: " + e.getMessage(), null));
        }
    }

    /** Busca un cliente por DUI y carga sus cuentas */
    public void buscarClientePorDui() {
        mensajeError = null;
        clienteEncontrado = null;
        cuentasCliente = null;

        if (duiBusqueda == null || duiBusqueda.trim().isEmpty()) {
            mensajeError = "Ingresa un DUI válido.";
            return;
        }

        clienteEncontrado = usuarioService.buscarPorDui(duiBusqueda.trim());
        if (clienteEncontrado == null) {
            mensajeError = "El número de DUI no se encuentra registrado como cliente.";
            return;
        }

        cuentasCliente = usuarioService.obtenerCuentasCliente(duiBusqueda.trim());
    }

    /** Crea una nueva cuenta bancaria para el cliente encontrado */
    public void crearCuenta() {
        try {
            usuarioService.crearCuenta(clienteEncontrado);
            cuentasCliente = usuarioService.obtenerCuentasCliente(duiBusqueda);
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Cuenta creada exitosamente.", null));
        } catch (Exception e) {
            mensajeError = e.getMessage();
        }
    }

    public void limpiarFormulario() {
        nuevoUsuario = new Usuario();
    }

    /** Calcula si el cliente puede crear más cuentas (máx 3) */
    public boolean isPuedeCrearCuenta() {
        return cuentasCliente != null && cuentasCliente.size() < 3;
    }

    /** Calcula el saldo total de todas las cuentas del cliente */
    public BigDecimal getSaldoTotal() {
        if (cuentasCliente == null) return BigDecimal.ZERO;
        return cuentasCliente.stream()
            .map(CuentaBancaria::getSaldo)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // --- Getters y Setters ---
    public Usuario getNuevoUsuario() { return nuevoUsuario; }
    public void setNuevoUsuario(Usuario u) { this.nuevoUsuario = u; }

    public String getDuiBusqueda() { return duiBusqueda; }
    public void setDuiBusqueda(String d) { this.duiBusqueda = d; }

    public Usuario getClienteEncontrado() { return clienteEncontrado; }
    public List<CuentaBancaria> getCuentasCliente() { return cuentasCliente; }

    public String getMensajeError() { return mensajeError; }

    public int getTotalOperaciones() { return totalOperaciones; }
    public int getTotalPrestamos()   { return totalPrestamos; }
    public int getTotalClientes()    { return totalClientes; }

    public void setSessionBean(SessionBean s) { this.sessionBean = s; }
}
