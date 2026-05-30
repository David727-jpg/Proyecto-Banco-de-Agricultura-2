package edu.udb.banco.bean;

import edu.udb.banco.model.CuentaBancaria;
import edu.udb.banco.model.Usuario;
import edu.udb.banco.service.TransaccionService;
import edu.udb.banco.service.UsuarioService;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import java.math.BigDecimal;
import java.util.List;

@ManagedBean(name = "operacionBean")
@ViewScoped
public class OperacionBean {

    private String duiCliente;
    private String errorDui;
    private Usuario clienteSeleccionado;
    private List<CuentaBancaria> cuentasCliente;

    private String numeroCuentaSeleccionada;
    private String tipoOperacion = "DEPOSITO";
    private BigDecimal monto;
    private String cuentaDestino;

    @ManagedProperty(value = "#{sessionBean}")
    private SessionBean sessionBean;

    private final UsuarioService    usuarioService    = new UsuarioService();
    private final TransaccionService transaccionService = new TransaccionService();

    /** Paso 1 — busca el cliente por DUI */
    public void buscarCliente() {
        errorDui = null;
        clienteSeleccionado = null;

        if (duiCliente == null || duiCliente.trim().isEmpty()) {
            errorDui = "Ingresa un DUI válido.";
            return;
        }

        clienteSeleccionado = usuarioService.buscarPorDui(duiCliente.trim());
        if (clienteSeleccionado == null) {
            errorDui = "El DUI ingresado no corresponde a ningún cliente registrado.";
            return;
        }

        cuentasCliente = usuarioService.obtenerCuentasCliente(duiCliente.trim());
        if (cuentasCliente.isEmpty()) {
            errorDui = "Este cliente no tiene cuentas bancarias registradas.";
            clienteSeleccionado = null;
        }
    }

    /** Paso 2 — ejecuta la operación seleccionada */
    public void ejecutarOperacion() {
        Usuario ejecutor = sessionBean.getUsuarioActual();
        try {
            switch (tipoOperacion) {
                case "DEPOSITO":
                    transaccionService.depositar(numeroCuentaSeleccionada, monto, ejecutor);
                    break;
                case "RETIRO":
                    transaccionService.retirar(numeroCuentaSeleccionada, monto, ejecutor);
                    break;
                case "TRANSFERENCIA":
                    transaccionService.transferir(numeroCuentaSeleccionada, cuentaDestino, monto, ejecutor);
                    break;
            }
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO,
                    tipoOperacion + " de $" + monto + " realizado exitosamente.", null));
            cancelar();
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
        }
    }

    public void cancelar() {
        duiCliente              = null;
        clienteSeleccionado     = null;
        cuentasCliente          = null;
        numeroCuentaSeleccionada = null;
        tipoOperacion           = "DEPOSITO";
        monto                   = null;
        cuentaDestino           = null;
        errorDui                = null;
    }

    // --- Getters y Setters ---
    public String getDuiCliente() { return duiCliente; }
    public void setDuiCliente(String d) { this.duiCliente = d; }

    public String getErrorDui() { return errorDui; }
    public Usuario getClienteSeleccionado() { return clienteSeleccionado; }
    public List<CuentaBancaria> getCuentasCliente() { return cuentasCliente; }

    public String getNumeroCuentaSeleccionada() { return numeroCuentaSeleccionada; }
    public void setNumeroCuentaSeleccionada(String n) { this.numeroCuentaSeleccionada = n; }

    public String getTipoOperacion() { return tipoOperacion; }
    public void setTipoOperacion(String t) { this.tipoOperacion = t; }

    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal m) { this.monto = m; }

    public String getCuentaDestino() { return cuentaDestino; }
    public void setCuentaDestino(String c) { this.cuentaDestino = c; }

    public void setSessionBean(SessionBean s) { this.sessionBean = s; }
}
