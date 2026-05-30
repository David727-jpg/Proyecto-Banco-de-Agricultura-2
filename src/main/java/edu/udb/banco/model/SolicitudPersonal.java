package edu.udb.banco.model;

import javax.persistence.*;

@Entity
@Table(name = "solicitudes_personal")
public class SolicitudPersonal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_solicitud")
    private int idSolicitud;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_gerente_sucursal", nullable = false)
    private Usuario gerenteSucursal;

    @Column(name = "nombre_candidato", length = 100, nullable = false)
    private String nombreCandidato;

    @Column(name = "dui_candidato", length = 10, nullable = false)
    private String duiCandidato;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_rol_propuesto", nullable = false)
    private Rol rolPropuesto;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_sucursal_destino", nullable = false)
    private Sucursal sucursalDestino;

    // "EN_ESPERA", "APROBADO", "RECHAZADO"
    @Column(name = "estado", length = 20, nullable = false)
    private String estado = "EN_ESPERA";

    public SolicitudPersonal() {}

    public int getIdSolicitud() { return idSolicitud; }
    public void setIdSolicitud(int idSolicitud) { this.idSolicitud = idSolicitud; }

    public Usuario getGerenteSucursal() { return gerenteSucursal; }
    public void setGerenteSucursal(Usuario gerenteSucursal) { this.gerenteSucursal = gerenteSucursal; }

    public String getNombreCandidato() { return nombreCandidato; }
    public void setNombreCandidato(String nombreCandidato) { this.nombreCandidato = nombreCandidato; }

    public String getDuiCandidato() { return duiCandidato; }
    public void setDuiCandidato(String duiCandidato) { this.duiCandidato = duiCandidato; }

    public Rol getRolPropuesto() { return rolPropuesto; }
    public void setRolPropuesto(Rol rolPropuesto) { this.rolPropuesto = rolPropuesto; }

    public Sucursal getSucursalDestino() { return sucursalDestino; }
    public void setSucursalDestino(Sucursal sucursalDestino) { this.sucursalDestino = sucursalDestino; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
