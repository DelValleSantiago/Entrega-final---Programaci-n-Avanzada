package org.example.dao;

// Fábrica abstracta de DAOs: los controladores solo conocen esta clase y las interfaces,
// nunca las implementaciones concretas. Para cambiar de H2 a MySQL alcanza con
// crear otra fábrica y configurarla en el Main.
public abstract class DAOFactory {

    private static DAOFactory instancia;

    public static void configurar(DAOFactory fabrica) {
        instancia = fabrica;
    }

    public static DAOFactory getInstancia() {
        if (instancia == null) {
            throw new IllegalStateException("No se configuró la fábrica de DAOs.");
        }
        return instancia;
    }

    public abstract MascotaDAO crearMascotaDAO();

    public abstract AdoptanteDAO crearAdoptanteDAO();

    public abstract EmpleadoDAO crearEmpleadoDAO();

    public abstract AdopcionDAO crearAdopcionDAO();

    public abstract ReporteDAO crearReporteDAO();

    public abstract BackupDAO crearBackupDAO();
}
