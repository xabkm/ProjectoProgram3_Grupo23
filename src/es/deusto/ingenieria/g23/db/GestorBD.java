package es.deusto.ingenieria.g23.db;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import es.deusto.ingenieria.g23.domain.Acogida;
import es.deusto.ingenieria.g23.domain.Administrador;
import es.deusto.ingenieria.g23.domain.Animal;
import es.deusto.ingenieria.g23.domain.Apadrinamiento;
import es.deusto.ingenieria.g23.domain.CategoriaProducto;
import es.deusto.ingenieria.g23.domain.CitaAgenda;
import es.deusto.ingenieria.g23.domain.Especie;
import es.deusto.ingenieria.g23.domain.EstadoAnimal;
import es.deusto.ingenieria.g23.domain.EstadoCita;
import es.deusto.ingenieria.g23.domain.EstadoSolicitud;
import es.deusto.ingenieria.g23.domain.Inventario;
import es.deusto.ingenieria.g23.domain.InventarioException;
import es.deusto.ingenieria.g23.domain.MovimientoStock;
import es.deusto.ingenieria.g23.domain.Persona;
import es.deusto.ingenieria.g23.domain.Producto;
import es.deusto.ingenieria.g23.domain.SolicitudAdopcion;
import es.deusto.ingenieria.g23.domain.TipoCita;
import es.deusto.ingenieria.g23.domain.Usuario;

public class GestorBD {
	
	private static final String SQLITE_FILE = "resources/db/refugio.db";
    protected static final String CONNECTION_STRING = "jdbc:sqlite:" + SQLITE_FILE;

    public GestorBD() {
	}
    
    // IAG (GEMINI)
    // Abre la conexión activando el soporte de claves foráneas en SQLite
    private Connection conectar() throws SQLException {
        Connection con = DriverManager.getConnection(CONNECTION_STRING);
        try (Statement stmt = con.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return con;
    }
    
    public void crearTablas() {
    	try {
    		File bdGestor = new File(SQLITE_FILE);
    		
    		File dir = bdGestor.getParentFile();
    		
    		if (dir != null && !dir.exists()) {
    			dir.mkdirs();
    		}
    		
    		if (bdGestor.exists()) {
    			bdGestor.delete();    			
    		}
    		
    	} catch (Exception e) {
    		System.err.format("[DB] Error al preparar el archivo de BBDD: %s\n", e.getMessage());
    	}
    	
    	String sqlAnimal = "CREATE TABLE ANIMAL ("
    			+ "ID_ANIMAL TEXT PRIMARY KEY NOT NULL UNIQUE, "
    			+ "NOMBRE TEXT NOT NULL, "
    			+ "ESPECIE TEXT NOT NULL, "
    			+ "RAZA TEXT NOT NULL, "
    			+ "FECHA_NAC TEXT NOT NULL, "
    			+ "ESTADO TEXT NOT NULL, "
    			+ "DESCRIPCION TEXT, "
    			+ "VACUNADO INTEGER NOT NULL, "
    			+ "ESTERILIZADO INTEGER NOT NULL, "
    			+ "DNI_ADOPTANTE TEXT, "
    			+ "FOREIGN KEY(DNI_ADOPTANTE) REFERENCES PERSONA(DNI) ON DELETE SET NULL)";
    	
    	String sqlPersona = "CREATE TABLE IF NOT EXISTS PERSONA ("
    			+ "DNI TEXT PRIMARY KEY NOT NULL UNIQUE, "
    			+ "NOMBRE TEXT NOT NULL, "
    			+ "APELLIDOS TEXT NOT NULL, "
    			+ "EMAIL TEXT NOT NULL, "
    			+ "TELEFONO TEXT NOT NULL)";
    	
    	String sqlCitas = "CREATE TABLE IF NOT EXISTS CITAS ("
    			+ "ID_CITA TEXT PRIMARY KEY NOT NULL UNIQUE, "
    			+ "FECHA_HORA TEXT NOT NULL,"
    			+ "TIPO_CITA TEXT NOT NULL,"
    			+ "ESTADO TEXT NOT NULL,"
    			+ "ID_ANIMAL TEXT NOT NULL, "
    			+ "DNI_PERSONA TEXT NOT NULL, "
    			+ "FOREIGN KEY(ID_ANIMAL) REFERENCES ANIMAL(ID_ANIMAL) ON DELETE CASCADE, "
    			+ "FOREIGN KEY(DNI_PERSONA) REFERENCES PERSONA(DNI) ON DELETE CASCADE)";
    	
    	String sqlSolicitudAdopcion = "CREATE TABLE IF NOT EXISTS SOLICITUD_ADOPCION ("
    			+ "ID_SOLICITUD TEXT PRIMARY KEY NOT NULL UNIQUE, "
    			+ "ID_ANIMAL TEXT NOT NULL, "
    			+ "DNI_SOLICITANTE TEXT NOT NULL, "
    			+ "FECHA_SOLICITUD TEXT NOT NULL,"
    			+ "ESTADO TEXT NOT NULL,"    			  			
    			+ "FOREIGN KEY(ID_ANIMAL) REFERENCES ANIMAL(ID_ANIMAL) ON DELETE CASCADE, "
    			+ "FOREIGN KEY(DNI_SOLICITANTE) REFERENCES PERSONA(DNI) ON DELETE CASCADE)";

    	String sqlAcogida = "CREATE TABLE IF NOT EXISTS ACOGIDA ("
    			+ "ID_ACOGIDA TEXT PRIMARY KEY NOT NULL UNIQUE, "
    			+ "ID_ANIMAL TEXT NOT NULL, "
    			+ "DNI_PERSONA TEXT NOT NULL, "
    			+ "ESPECIE TEXT NOT NULL, "
    			+ "FECHA_INICIO TEXT NOT NULL, "
    			+ "ESTADO TEXT NOT NULL, "
    			+ "FOREIGN KEY(ID_ANIMAL) REFERENCES ANIMAL(ID_ANIMAL) ON DELETE CASCADE, "
    			+ "FOREIGN KEY(DNI_PERSONA) REFERENCES PERSONA(DNI) ON DELETE CASCADE)";

    	String sqlApadrinamiento = "CREATE TABLE IF NOT EXISTS APADRINAMIENTO ("
    			+ "ID_APADRINAMIENTO TEXT PRIMARY KEY NOT NULL UNIQUE, "
    			+ "ID_ANIMAL TEXT NOT NULL, "
    			+ "DNI_PERSONA TEXT NOT NULL, "
    			+ "CUOTA_MENSUAL REAL NOT NULL, "
    			+ "FECHA_INICIO TEXT NOT NULL, "
    			+ "FOREIGN KEY(ID_ANIMAL) REFERENCES ANIMAL(ID_ANIMAL) ON DELETE CASCADE, "
    			+ "FOREIGN KEY(DNI_PERSONA) REFERENCES PERSONA(DNI) ON DELETE CASCADE)";
    	
    	
    	String sqlProducto = "CREATE TABLE IF NOT EXISTS PRODUCTO ("
				+ "ID_PRODUCTO TEXT PRIMARY KEY NOT NULL UNIQUE, "
				+ "NOMBRE_PRODUCTO TEXT NOT NULL UNIQUE, "
				+ "CATEGORIA TEXT NOT NULL, "
				+ "UNIDAD TEXT NOT NULL,"
				+ "STOCK_ACTUAL INTEGER NOT NULL,"
				+ "STOCK_MIN INTEGER NOT NULL,"
				+ "STOCK_MAX INTEGER NOT NULL,"
				+ "PRECIO_UNITARIO REAL NOT NULL)";
    	
    	String sqlMovimientoStock = "CREATE TABLE IF NOT EXISTS MOVIMIENTO_STOCK ("
    			+ "ID_MOVIMIENTO INTEGER PRIMARY KEY AUTOINCREMENT,"
    			+ "FECHA TEXT NOT NULL,"
    			+ "ID_PRODUCTO TEXT NOT NULL,"
    			+ "NOMBRE_PRODUCTO TEXT NOT NULL,"
    			+ "VARIACION INTEGER NOT NULL,"
    			+ "STOCK_RESULTANTE INTEGER NOT NULL,"
    			+ "MOTIVO TEXT NOT NULL)";
    	
    	try (Connection con = conectar(); Statement stmt = con.createStatement()) {
            stmt.execute(sqlPersona);
            stmt.execute(sqlAnimal);
            stmt.execute(sqlCitas);
            stmt.execute(sqlSolicitudAdopcion);
            stmt.execute(sqlAcogida);
            stmt.execute(sqlApadrinamiento);
            stmt.execute(sqlProducto);
            stmt.execute(sqlMovimientoStock);
            System.out.println("[DB] Tablas creadas correctamente.");
        } catch (SQLException e) {
            System.err.format("[DB] Error al crear las tablas: %s\n", e.getMessage());
        }
    }
    	
    // IAG (GEMINI) Me ha creado solamente el codigo de try connection = con... (Modificacion: he añadido los set(_, get))
    
    // Metodos para Persona
    public boolean insertarPersona(Persona p) {
    	String sql = "INSERT INTO PERSONA (DNI, NOMBRE, APELLIDOS, EMAIL, TELEFONO) VALUES (?, ?, ?, ?, ?)";
    	try (Connection con = conectar(); PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, p.getDni());
            pstmt.setString(2, p.getNombre());
            pstmt.setString(3, p.getApellidos());
            pstmt.setString(4, p.getEmail());
            pstmt.setString(5, p.getTelefono());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.format("[DB] Error al insertar persona: %s\n", e.getMessage());
            return false;
        }
    }
    
    public boolean modificarPersona(Persona p) {
        String sql = "UPDATE PERSONA SET NOMBRE = ?, APELLIDOS = ?, EMAIL = ?, TELEFONO = ? WHERE DNI = ?";
        try (Connection con = conectar(); PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, p.getNombre());
            pstmt.setString(2, p.getApellidos());
            pstmt.setString(3, p.getEmail());
            pstmt.setString(4, p.getTelefono());
            pstmt.setString(5, p.getDni());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.format("[DB] Error al modificar persona: %s\n", e.getMessage());
            return false;
        }
    }

    //IAG (herramienta: Antigravity)
    //SIN CAMBIOS
    public boolean modificarPasswordUsuario(String dni, String nuevaPassword) {
        String sql = "UPDATE PERSONA SET PASSWORD = ? WHERE DNI = ?";
        try (Connection con = conectar()) {
            asegurarColumnaPassword(con);
            try (PreparedStatement pstmt = con.prepareStatement(sql)) {
                pstmt.setString(1, nuevaPassword);
                pstmt.setString(2, dni);
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al modificar contraseña: %s\n", e.getMessage());
            return false;
        }
    }
    // IAG (herramienta :antigravity)
    //sin cambios
    public boolean eliminarPersona(String dni) {
        if (dni == null) {
            return false;
        }
        String sqlLiberarSolicitudes = "UPDATE ANIMAL SET ESTADO = ?, DNI_ADOPTANTE = NULL "
                + "WHERE ID_ANIMAL IN (SELECT ID_ANIMAL FROM SOLICITUD_ADOPCION WHERE DNI_SOLICITANTE = ? AND ESTADO = ?) "
                + "AND ESTADO = ?";
        String sqlLiberarAcogidas = "UPDATE ANIMAL SET ESTADO = ?, DNI_ADOPTANTE = NULL "
                + "WHERE ESTADO = ? AND (DNI_ADOPTANTE = ? "
                + "OR ID_ANIMAL IN (SELECT ID_ANIMAL FROM ACOGIDA WHERE DNI_PERSONA = ?))";
        String sqlBorrarPersona = "DELETE FROM PERSONA WHERE DNI = ?";

        try (Connection con = conectar()) {
            con.setAutoCommit(false);
            try {
                asegurarTablasAcogidaYApadrinamiento(con);

                try (PreparedStatement pstmtSol = con.prepareStatement(sqlLiberarSolicitudes)) {
                    pstmtSol.setString(1, EstadoAnimal.DISPONIBLE.name());
                    pstmtSol.setString(2, dni);
                    pstmtSol.setString(3, EstadoSolicitud.PENDIENTE.name());
                    pstmtSol.setString(4, EstadoAnimal.ADOPTADO.name());
                    pstmtSol.executeUpdate();
                }

                try (PreparedStatement pstmtAco = con.prepareStatement(sqlLiberarAcogidas)) {
                    pstmtAco.setString(1, EstadoAnimal.DISPONIBLE.name());
                    pstmtAco.setString(2, EstadoAnimal.EN_ACOGIDA.name());
                    pstmtAco.setString(3, dni);
                    pstmtAco.setString(4, dni);
                    pstmtAco.executeUpdate();
                }

                int filasBorradas;
                try (PreparedStatement pstmtDel = con.prepareStatement(sqlBorrarPersona)) {
                    pstmtDel.setString(1, dni);
                    filasBorradas = pstmtDel.executeUpdate();
                }

                con.commit();
                return filasBorradas > 0;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al eliminar persona: %s\n", e.getMessage());
            return false;
        }
    }

    //IAG (herramienta: GitHub Copilot)
    private void asegurarColumnaPassword(Connection con) throws SQLException {
        boolean existeColumna = false;
        try (PreparedStatement pstmt = con.prepareStatement("PRAGMA table_info(PERSONA)");
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                if ("PASSWORD".equalsIgnoreCase(rs.getString("name"))) {
                    existeColumna = true;
                    break;
                }
            }
        }
        if (!existeColumna) {
            try (Statement stmt = con.createStatement()) {
                stmt.execute("ALTER TABLE PERSONA ADD COLUMN PASSWORD TEXT");
            }
        }
    }

    //IAG (herramienta: GitHub Copilot)
    public boolean existeEmail(String email) {
        String sql = "SELECT 1 FROM PERSONA WHERE LOWER(EMAIL) = LOWER(?) LIMIT 1";
        try (Connection con = conectar(); PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, email);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al comprobar email: %s\n", e.getMessage());
            return false;
        }
    }

    //IAG (herramienta: GitHub Copilot)
    public boolean registrarUsuario(Usuario u, String password) {
        String sql = "INSERT INTO PERSONA (DNI, NOMBRE, APELLIDOS, EMAIL, TELEFONO, PASSWORD) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = conectar()) {
            asegurarColumnaPassword(con);
            try (PreparedStatement pstmt = con.prepareStatement(sql)) {
                pstmt.setString(1, u.getDni());
                pstmt.setString(2, u.getNombre());
                pstmt.setString(3, u.getApellidos());
                pstmt.setString(4, u.getEmail());
                pstmt.setString(5, u.getTelefono());
                pstmt.setString(6, password);
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al registrar usuario: %s\n", e.getMessage());
            return false;
        }
    }

    //IAG (herramienta: GitHub Copilot)
    public Persona autenticarUsuario(String identificador, String password) {
        if (identificador == null || password == null) {
            return null;
        }
        String idLimpio = identificador.trim();

        // Cuentas por defecto preexistentes
        if ((idLimpio.equalsIgnoreCase("usuario") || idLimpio.equalsIgnoreCase("usuario@refugio.es"))
                && password.equals("1234")) {
            Persona p = getPersonaPorDni("00000000T");
            if (p != null) {
                return new Usuario(p.getDni(), p.getNombre(), p.getApellidos(), p.getEmail(), p.getTelefono());
            }
            return new Usuario("00000000T", "usuario", "Prueba", "usuario@refugio.es", "600000000");
        }
        if ((idLimpio.equalsIgnoreCase("admin") || idLimpio.equalsIgnoreCase("admin@refugio.es"))
                && password.equals("1234")) {
            Persona p = getPersonaPorDni("11111111A");
            if (p != null) {
                return new Administrador(p.getDni(), p.getNombre(), p.getApellidos(), p.getEmail(), p.getTelefono());
            }
            return new Administrador("11111111A", "admin", "Principal", "admin@refugio.es", "600000001");
        }

        String sql = "SELECT DNI, NOMBRE, APELLIDOS, EMAIL, TELEFONO FROM PERSONA "
                   + "WHERE (LOWER(EMAIL) = LOWER(?) OR LOWER(NOMBRE) = LOWER(?)) AND PASSWORD = ? LIMIT 1";
        try (Connection con = conectar()) {
            asegurarColumnaPassword(con);
            try (PreparedStatement pstmt = con.prepareStatement(sql)) {
                pstmt.setString(1, idLimpio);
                pstmt.setString(2, idLimpio);
                pstmt.setString(3, password);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return new Usuario(
                                rs.getString("DNI"),
                                rs.getString("NOMBRE"),
                                rs.getString("APELLIDOS"),
                                rs.getString("EMAIL"),
                                rs.getString("TELEFONO")
                        );
                    }
                }
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al autenticar usuario: %s\n", e.getMessage());
        }
        return null;
    }
    
    // Metodos para Animal
    public boolean insertarAnimal(Animal a, String dniAdoptante) {
        String sql = "INSERT INTO ANIMAL (ID_ANIMAL, NOMBRE, ESPECIE, RAZA, FECHA_NAC, ESTADO, DESCRIPCION, VACUNADO, ESTERILIZADO, DNI_ADOPTANTE) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = conectar(); PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, a.getId());
            pstmt.setString(2, a.getNombre());
            pstmt.setString(3, a.getEspecie().name());
            pstmt.setString(4, a.getRaza());
            pstmt.setString(5, a.getFechaNacimiento().toString());
            pstmt.setString(6, a.getEstado().name());
            pstmt.setString(7, a.getDescripcion());
            pstmt.setInt(8, a.isVacunado() ? 1 : 0);
            pstmt.setInt(9, a.isEsterilizado() ? 1 : 0);
            if (dniAdoptante != null && !dniAdoptante.isEmpty()) {
                pstmt.setString(10, dniAdoptante);
            } else {
                pstmt.setNull(10, Types.VARCHAR);
            }
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.format("[DB] Error al insertar animal: %s\n", e.getMessage());
            return false;
        }
    }
    
    public boolean modificarAnimal(Animal a, String dniAdoptante) {
        String sql = "UPDATE ANIMAL SET NOMBRE = ?, ESPECIE = ?, RAZA = ?, FECHA_NAC = ?, ESTADO = ?, "
                   + "DESCRIPCION = ?, VACUNADO = ?, ESTERILIZADO = ?, DNI_ADOPTANTE = ? WHERE ID_ANIMAL = ?";
        try (Connection con = conectar(); PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, a.getNombre());
            pstmt.setString(2, a.getEspecie().name());
            pstmt.setString(3, a.getRaza());
            pstmt.setString(4, a.getFechaNacimiento().toString());
            pstmt.setString(5, a.getEstado().name());
            pstmt.setString(6, a.getDescripcion());
            pstmt.setInt(7, a.isVacunado() ? 1 : 0);
            pstmt.setInt(8, a.isEsterilizado() ? 1 : 0);
            if (dniAdoptante != null && !dniAdoptante.isEmpty()) {
                pstmt.setString(9, dniAdoptante);
            } else {
                pstmt.setNull(9, Types.VARCHAR);
            }
            pstmt.setString(10, a.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.format("[DB] Error al modificar animal: %s\n", e.getMessage());
            return false;
        }
    }
    
    public boolean borrarAnimal(String idAnimal) {
        String sql = "DELETE FROM ANIMAL WHERE ID_ANIMAL = ?";
        try (Connection con = conectar(); PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, idAnimal);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.format("[DB] Error al borrar animal: %s\n", e.getMessage());
            return false;
        }
    }
    
    // Metodos para Citas
    public boolean insertarCita(CitaAgenda c) {
        String sql = "INSERT INTO CITAS (ID_CITA, FECHA_HORA, TIPO_CITA, ESTADO, ID_ANIMAL, DNI_PERSONA) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = conectar(); PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, c.getId());
            pstmt.setString(2, c.getFechaHora().toString());
            pstmt.setString(3, c.getTipoCita().name());
            pstmt.setString(4, c.getEstado().name());
            pstmt.setString(5, c.getAnimal().getId());
            pstmt.setString(6, c.getPersonaAsignada().getDni());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.format("[DB] Error al insertar cita: %s\n", e.getMessage());
            return false;
        }
    }
    
    public boolean modificarCita(CitaAgenda c) {
        String sql = "UPDATE CITAS SET FECHA_HORA = ?, TIPO_CITA = ?, ESTADO = ?, ID_ANIMAL = ?, DNI_PERSONA = ? "
                   + "WHERE ID_CITA = ?";
        try (Connection con = conectar(); PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, c.getFechaHora().toString());
            pstmt.setString(2, c.getTipoCita().name());
            pstmt.setString(3, c.getEstado().name());
            pstmt.setString(4, c.getAnimal().getId());
            pstmt.setString(5, c.getPersonaAsignada().getDni());
            pstmt.setString(6, c.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.format("[DB] Error al modificar cita: %s\n", e.getMessage());
            return false;
        }
    }

    public boolean borrarCita(String idCita) {
        String sql = "DELETE FROM CITAS WHERE ID_CITA = ?";
        try (Connection con = conectar(); PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, idCita);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.format("[DB] Error al borrar cita: %s\n", e.getMessage());
            return false;
        }
    }
    
    // Metodos de Solicitud de Adopcion
    public boolean insertarSolicitud(SolicitudAdopcion s) {
        String sql = "INSERT INTO SOLICITUD_ADOPCION (ID_SOLICITUD, ID_ANIMAL, DNI_SOLICITANTE, FECHA_SOLICITUD, ESTADO) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = conectar(); PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, s.getId());
            pstmt.setString(2, s.getAnimal().getId());
            pstmt.setString(3, s.getSolicitante().getDni());
            pstmt.setString(4, s.getFechaSolicitud().toString());
            pstmt.setString(5, s.getEstado().name());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.format("[DB] Error al insertar solicitud: %s\n", e.getMessage());
            return false;
        }
    }

    public boolean modificarEstadoSolicitud(String idSolicitud, EstadoSolicitud nuevoEstado) {
        String sql = "UPDATE SOLICITUD_ADOPCION SET ESTADO = ? WHERE ID_SOLICITUD = ?";
        try (Connection con = conectar(); PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, nuevoEstado.name());
            pstmt.setString(2, idSolicitud);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.format("[DB] Error al modificar solicitud: %s\n", e.getMessage());
            return false;
        }
    }

    public boolean borrarSolicitud(String idSolicitud) {
        String sql = "DELETE FROM SOLICITUD_ADOPCION WHERE ID_SOLICITUD = ?";
        try (Connection con = conectar(); PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, idSolicitud);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.format("[DB] Error al borrar solicitud: %s\n", e.getMessage());
            return false;
        }
    }

    //IAG (herramienta: Antigravity)
    //SIN CAMBIOS
    private void asegurarTablasAcogidaYApadrinamiento(Connection con) throws SQLException {
        try (Statement stmt = con.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS ACOGIDA ("
                    + "ID_ACOGIDA TEXT PRIMARY KEY NOT NULL UNIQUE, "
                    + "ID_ANIMAL TEXT NOT NULL, "
                    + "DNI_PERSONA TEXT NOT NULL, "
                    + "ESPECIE TEXT NOT NULL, "
                    + "FECHA_INICIO TEXT NOT NULL, "
                    + "ESTADO TEXT NOT NULL, "
                    + "FOREIGN KEY(ID_ANIMAL) REFERENCES ANIMAL(ID_ANIMAL) ON DELETE CASCADE, "
                    + "FOREIGN KEY(DNI_PERSONA) REFERENCES PERSONA(DNI) ON DELETE CASCADE)");
            stmt.execute("CREATE TABLE IF NOT EXISTS APADRINAMIENTO ("
                    + "ID_APADRINAMIENTO TEXT PRIMARY KEY NOT NULL UNIQUE, "
                    + "ID_ANIMAL TEXT NOT NULL, "
                    + "DNI_PERSONA TEXT NOT NULL, "
                    + "CUOTA_MENSUAL REAL NOT NULL, "
                    + "FECHA_INICIO TEXT NOT NULL, "
                    + "FOREIGN KEY(ID_ANIMAL) REFERENCES ANIMAL(ID_ANIMAL) ON DELETE CASCADE, "
                    + "FOREIGN KEY(DNI_PERSONA) REFERENCES PERSONA(DNI) ON DELETE CASCADE)");
        }
    }

    public boolean insertarAcogida(Acogida acogida, String idAnimal, String dniPersona) {
        String sql = "INSERT INTO ACOGIDA (ID_ACOGIDA, ID_ANIMAL, DNI_PERSONA, ESPECIE, FECHA_INICIO, ESTADO) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = conectar()) {
            asegurarTablasAcogidaYApadrinamiento(con);
            try (PreparedStatement pstmt = con.prepareStatement(sql)) {
                pstmt.setString(1, acogida.getId_a());
                pstmt.setString(2, idAnimal);
                pstmt.setString(3, dniPersona);
                pstmt.setString(4, acogida.getEspecie().name());
                pstmt.setString(5, acogida.getFecha_ac().toString());
                pstmt.setString(6, acogida.getEstado().name());
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al insertar acogida: %s\n", e.getMessage());
            return false;
        }
    }

    public boolean insertarApadrinamiento(Apadrinamiento ap) {
        String sql = "INSERT INTO APADRINAMIENTO (ID_APADRINAMIENTO, ID_ANIMAL, DNI_PERSONA, CUOTA_MENSUAL, FECHA_INICIO) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = conectar()) {
            asegurarTablasAcogidaYApadrinamiento(con);
            try (PreparedStatement pstmt = con.prepareStatement(sql)) {
                pstmt.setString(1, ap.getId());
                pstmt.setString(2, ap.getAnimal().getId());
                pstmt.setString(3, ap.getPadrino().getDni());
                pstmt.setDouble(4, ap.getCuotaMensual());
                pstmt.setString(5, ap.getFechaInicio().toString());
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al insertar apadrinamiento: %s\n", e.getMessage());
            return false;
        }
    }

    public boolean existeApadrinamiento(String idAnimal, String dniPersona) {
        String sql = "SELECT 1 FROM APADRINAMIENTO WHERE ID_ANIMAL = ? AND DNI_PERSONA = ? LIMIT 1";
        try (Connection con = conectar()) {
            asegurarTablasAcogidaYApadrinamiento(con);
            try (PreparedStatement pstmt = con.prepareStatement(sql)) {
                pstmt.setString(1, idAnimal);
                pstmt.setString(2, dniPersona);
                try (ResultSet rs = pstmt.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al comprobar apadrinamiento: %s\n", e.getMessage());
            return false;
        }
    }

    public String siguienteIdAcogida() {
        int max = 0;
        String sql = "SELECT ID_ACOGIDA FROM ACOGIDA";
        try (Connection con = conectar()) {
            asegurarTablasAcogidaYApadrinamiento(con);
            try (PreparedStatement pstmt = con.prepareStatement(sql); ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String id = rs.getString("ID_ACOGIDA");
                    if (id != null && id.startsWith("AC")) {
                        try {
                            max = Math.max(max, Integer.parseInt(id.substring(2)));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al generar ID de acogida: %s\n", e.getMessage());
        }
        return "AC" + (max + 1);
    }

    public String siguienteIdApadrinamiento() {
        int max = 0;
        String sql = "SELECT ID_APADRINAMIENTO FROM APADRINAMIENTO";
        try (Connection con = conectar()) {
            asegurarTablasAcogidaYApadrinamiento(con);
            try (PreparedStatement pstmt = con.prepareStatement(sql); ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String id = rs.getString("ID_APADRINAMIENTO");
                    if (id != null && id.startsWith("AP")) {
                        try {
                            max = Math.max(max, Integer.parseInt(id.substring(2)));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al generar ID de apadrinamiento: %s\n", e.getMessage());
        }
        return "AP" + (max + 1);
    }
    
    //IAG (herramienta: Antigrabity)
     //sin cambios
    public List<Acogida> getAcogidasPorDni(String dniPersona) {
        List<Acogida> acogidas = new ArrayList<>();
        if (dniPersona == null) {
            return acogidas;
        }
        String sql = "SELECT * FROM ACOGIDA WHERE DNI_PERSONA = ? ORDER BY FECHA_INICIO DESC";
        try (Connection con = conectar()) {
            asegurarTablasAcogidaYApadrinamiento(con);
            try (PreparedStatement pstmt = con.prepareStatement(sql)) {
                pstmt.setString(1, dniPersona);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        Acogida acogida = new Acogida(
                                rs.getString("ID_ACOGIDA"),
                                Especie.valueOf(rs.getString("ESPECIE")),
                                LocalDate.parse(rs.getString("FECHA_INICIO")),
                                EstadoAnimal.valueOf(rs.getString("ESTADO"))
                        );
                        acogida.setAnimal(this.getAnimalPorId(rs.getString("ID_ANIMAL")));
                        acogidas.add(acogida);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al recuperar acogidas: %s\n", e.getMessage());
        }
        return acogidas;
    }
    
    //IAG (herramienta: Antigravity)
    //ADAPTADO (corregido el nombre de la columna FECHA_AC por FECHA_INICIO en la consulta de acogidas)
    public List<Acogida> getAcogidas() {
    	List<Acogida> acogidas = new ArrayList<>();
        String sql = "SELECT * FROM ACOGIDA ORDER BY FECHA_INICIO DESC";
        try (Connection con = conectar()) {
            asegurarTablasAcogidaYApadrinamiento(con);
            try (PreparedStatement pstmt = con.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Acogida acogida = new Acogida(
                            rs.getString("ID_ACOGIDA"),
                            Especie.valueOf(rs.getString("ESPECIE")),
                            LocalDate.parse(rs.getString("FECHA_INICIO")),
                            EstadoAnimal.valueOf(rs.getString("ESTADO"))
                    );
                    acogida.setAnimal(this.getAnimalPorId(rs.getString("ID_ANIMAL")));
                    acogida.setPersona(this.getPersonaPorDni(rs.getString("DNI_PERSONA")));
                    acogidas.add(acogida);
                }
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al recuperar acogidas: %s\n", e.getMessage());
        }
        return acogidas;
    }

    public boolean finalizarAcogida(String idAcogida) {
        if (idAcogida == null) {
            return false;
        }
        String sqlBuscar = "SELECT ID_ANIMAL FROM ACOGIDA WHERE ID_ACOGIDA = ?";
        String sqlActualizarAcogida = "UPDATE ACOGIDA SET ESTADO = ? WHERE ID_ACOGIDA = ?";
        String sqlLiberarAnimal = "UPDATE ANIMAL SET ESTADO = ?, DNI_ADOPTANTE = NULL WHERE ID_ANIMAL = ? AND ESTADO = ?";
        try (Connection con = conectar()) {
            con.setAutoCommit(false);
            try {
                asegurarTablasAcogidaYApadrinamiento(con);
                String idAnimal = null;
                try (PreparedStatement pstmt = con.prepareStatement(sqlBuscar)) {
                    pstmt.setString(1, idAcogida);
                    try (ResultSet rs = pstmt.executeQuery()) {
                        if (rs.next()) {
                            idAnimal = rs.getString("ID_ANIMAL");
                        }
                    }
                }
                if (idAnimal == null) {
                    con.rollback();
                    return false;
                }
                try (PreparedStatement pstmt = con.prepareStatement(sqlActualizarAcogida)) {
                    pstmt.setString(1, EstadoAnimal.DISPONIBLE.name());
                    pstmt.setString(2, idAcogida);
                    pstmt.executeUpdate();
                }
                try (PreparedStatement pstmt = con.prepareStatement(sqlLiberarAnimal)) {
                    pstmt.setString(1, EstadoAnimal.DISPONIBLE.name());
                    pstmt.setString(2, idAnimal);
                    pstmt.setString(3, EstadoAnimal.EN_ACOGIDA.name());
                    pstmt.executeUpdate();
                }
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al finalizar acogida: %s\n", e.getMessage());
            return false;
        }
    }

    public List<Apadrinamiento> getApadrinamientosPorDni(String dniPersona) {
        List<Apadrinamiento> lista = new ArrayList<>();
        if (dniPersona == null) {
            return lista;
        }
        String sql = "SELECT * FROM APADRINAMIENTO WHERE DNI_PERSONA = ? ORDER BY FECHA_INICIO DESC";
        try (Connection con = conectar()) {
            asegurarTablasAcogidaYApadrinamiento(con);
            try (PreparedStatement pstmt = con.prepareStatement(sql)) {
                pstmt.setString(1, dniPersona);
                try (ResultSet rs = pstmt.executeQuery()) {
                    Persona padrino = this.getPersonaPorDni(dniPersona);
                    while (rs.next()) {
                        Animal animal = this.getAnimalPorId(rs.getString("ID_ANIMAL"));
                        Apadrinamiento ap = new Apadrinamiento(
                                rs.getString("ID_APADRINAMIENTO"),
                                animal,
                                padrino,
                                rs.getDouble("CUOTA_MENSUAL"),
                                LocalDate.parse(rs.getString("FECHA_INICIO"))
                        );
                        lista.add(ap);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al recuperar apadrinamientos: %s\n", e.getMessage());
        }
        return lista;
    }
    
    public List<Apadrinamiento> getApadrinamientos() {
    	List<Apadrinamiento> lista = new ArrayList<>();
        String sql = "SELECT * FROM APADRINAMIENTO ORDER BY FECHA_INICIO DESC";
        try (Connection con = conectar()) {
            asegurarTablasAcogidaYApadrinamiento(con);
            try (PreparedStatement pstmt = con.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Animal animal = this.getAnimalPorId(rs.getString("ID_ANIMAL"));
                    Persona padrino = this.getPersonaPorDni(rs.getString("DNI_PERSONA"));
                    Apadrinamiento ap = new Apadrinamiento(
                            rs.getString("ID_APADRINAMIENTO"),
                            animal,
                            padrino,
                            rs.getDouble("CUOTA_MENSUAL"),
                            LocalDate.parse(rs.getString("FECHA_INICIO"))
                    );
                    lista.add(ap);
                }
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al recuperar todos los apadrinamientos: %s\n", e.getMessage());
        }
        return lista;
    	
    }

    public boolean modificarCuotaApadrinamiento(String idApadrinamiento, double nuevaCuota) {
        String sql = "UPDATE APADRINAMIENTO SET CUOTA_MENSUAL = ? WHERE ID_APADRINAMIENTO = ?";
        try (Connection con = conectar()) {
            asegurarTablasAcogidaYApadrinamiento(con);
            try (PreparedStatement pstmt = con.prepareStatement(sql)) {
                pstmt.setDouble(1, nuevaCuota);
                pstmt.setString(2, idApadrinamiento);
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al modificar cuota de apadrinamiento: %s\n", e.getMessage());
            return false;
        }
    }

    public boolean borrarApadrinamiento(String idApadrinamiento) {
        String sql = "DELETE FROM APADRINAMIENTO WHERE ID_APADRINAMIENTO = ?";
        try (Connection con = conectar()) {
            asegurarTablasAcogidaYApadrinamiento(con);
            try (PreparedStatement pstmt = con.prepareStatement(sql)) {
                pstmt.setString(1, idApadrinamiento);
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al borrar apadrinamiento: %s\n", e.getMessage());
            return false;
        }
    }
    
    // IAG Gemini(los ha creado partiendo del codigo anterior)
    // Getters
    public List<Animal> getAnimales() {
        List<Animal> animales = new ArrayList<>();
        String sql = "SELECT * FROM ANIMAL;";

        try (Connection con = conectar();
             PreparedStatement pStmt = con.prepareStatement(sql);
             ResultSet rs = pStmt.executeQuery()) {

            while (rs.next()) {
            	Animal a = new Animal(
            			rs.getString("ID_ANIMAL"),
            			rs.getString("NOMBRE"),
            			Especie.valueOf(rs.getString("ESPECIE")),
            			rs.getString("RAZA"),
            			LocalDate.parse(rs.getString("FECHA_NAC")),
            			EstadoAnimal.valueOf(rs.getString("ESTADO")), 
            			rs.getString("DESCRIPCION"),
            			rs.getInt("VACUNADO") == 1,
            			rs.getInt("ESTERILIZADO") == 1,
            			null
                );
            	
            	a.cargarFotosAutomaticamente();
            	animales.add(a);	
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al recuperar animales: %s\n", e.getMessage());
        }
        return animales;
    }
    
    public List<Persona> getPersona(){
    	List<Persona> personas = new ArrayList<>();
        String sql = "SELECT * FROM PERSONA;";

        try (Connection con = conectar();
             PreparedStatement pStmt = con.prepareStatement(sql);
             ResultSet rs = pStmt.executeQuery()) {

            while (rs.next()) {
            	Persona a = new Persona(
            			rs.getString("DNI"),
            			rs.getString("NOMBRE"),
            			rs.getString("APELLIDOS"),
            			rs.getString("EMAIL"),
            			rs.getString("TELEFONO")
                );
            	
            	personas.add(a);	
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al recuperar personas: %s\n", e.getMessage());
        }
        return personas;
    }
    
    public List<CitaAgenda> getCitas() {
        List<CitaAgenda> citas = new ArrayList<>();
        String sql = "SELECT * FROM CITAS;";

        try (Connection con = conectar();
             PreparedStatement pStmt = con.prepareStatement(sql);
             ResultSet rs = pStmt.executeQuery()) {

            while (rs.next()) {
                Animal animal = this.getAnimalPorId(rs.getString("ID_ANIMAL"));
                Persona persona = this.getPersonaPorDni(rs.getString("DNI_PERSONA"));

                CitaAgenda c = new CitaAgenda(
                        rs.getString("ID_CITA"),
                        LocalDateTime.parse(rs.getString("FECHA_HORA")),
                        TipoCita.valueOf(rs.getString("TIPO_CITA")),
                        animal,
                        persona,
                        EstadoCita.valueOf(rs.getString("ESTADO"))
                );
                citas.add(c);
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al recuperar citas: %s\n", e.getMessage());
        }
		return citas;
    }
    
    public List<SolicitudAdopcion> getSolicitudes() {
        List<SolicitudAdopcion> solicitudes = new ArrayList<>();
        String sql = "SELECT * FROM SOLICITUD_ADOPCION;";

        try (Connection con = conectar();
             PreparedStatement pStmt = con.prepareStatement(sql);
             ResultSet rs = pStmt.executeQuery()) {

            while (rs.next()) {
                Animal animal = this.getAnimalPorId(rs.getString("ID_ANIMAL"));
                Persona solicitante = this.getPersonaPorDni(rs.getString("DNI_SOLICITANTE"));

                SolicitudAdopcion s = new SolicitudAdopcion(
                        rs.getString("ID_SOLICITUD"),
                        animal,
                        solicitante,
                        LocalDateTime.parse(rs.getString("FECHA_SOLICITUD")),
                        EstadoSolicitud.valueOf(rs.getString("ESTADO"))
                );
                solicitudes.add(s);
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al recuperar solicitudes: %s\n", e.getMessage());
        }

        return solicitudes;
    }
    
    // Getter por ID
    public Persona getPersonaPorDni(String dni) {
        Persona persona = null;
        String sql = "SELECT * FROM PERSONA WHERE DNI = ? LIMIT 1;";

        try (Connection con = conectar();
             PreparedStatement pStmt = con.prepareStatement(sql)) {

            pStmt.setString(1, dni);

            try (ResultSet rs = pStmt.executeQuery()) {
                if (rs.next()) {
                    persona = new Persona(
                            rs.getString("DNI"),
                            rs.getString("NOMBRE"),
                            rs.getString("APELLIDOS"),
                            rs.getString("EMAIL"),
                            rs.getString("TELEFONO")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al recuperar persona con DNI %s: %s\n", dni, e.getMessage());
        }

        return persona;
    }

    public Animal getAnimalPorId(String idAnimal) {
        Animal animal = null;
        String sql = "SELECT * FROM ANIMAL WHERE ID_ANIMAL = ? LIMIT 1;";

        try (Connection con = conectar();
             PreparedStatement pStmt = con.prepareStatement(sql)) {

            pStmt.setString(1, idAnimal);

            try (ResultSet rs = pStmt.executeQuery()) {
                if (rs.next()) {
                    animal = new Animal(
                            rs.getString("ID_ANIMAL"),
                            rs.getString("NOMBRE"),
                            Especie.valueOf(rs.getString("ESPECIE")),
                            rs.getString("RAZA"),
                            LocalDate.parse(rs.getString("FECHA_NAC")),
                            EstadoAnimal.valueOf(rs.getString("ESTADO")),
                            rs.getString("DESCRIPCION"),
                            rs.getInt("VACUNADO") == 1,
                            rs.getInt("ESTERILIZADO") == 1,
                            null
                    );
                    animal.cargarFotosAutomaticamente();
                }
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al recuperar animal con ID %s: %s\n", idAnimal, e.getMessage());
        }

        return animal;
    }
    
    public CitaAgenda getCitaById(String idCita) {
        CitaAgenda cita = null;
        String sql = "SELECT * FROM CITAS WHERE ID_CITA = ? LIMIT 1;";

        try (Connection con = conectar();
             PreparedStatement pStmt = con.prepareStatement(sql)) {

            pStmt.setString(1, idCita);

            try (ResultSet rs = pStmt.executeQuery()) {
                if (rs.next()) {
                    Animal animal = this.getAnimalPorId(rs.getString("ID_ANIMAL"));
                    Persona persona = this.getPersonaPorDni(rs.getString("DNI_PERSONA"));

                    cita = new CitaAgenda(
                            rs.getString("ID_CITA"),
                            LocalDateTime.parse(rs.getString("FECHA_HORA")),
                            TipoCita.valueOf(rs.getString("TIPO_CITA")),
                            animal,
                            persona,
                            EstadoCita.valueOf(rs.getString("ESTADO"))
                    );
                }
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al recuperar cita con ID %s: %s\n", idCita, e.getMessage());
        }

        return cita;
    }
    
    public SolicitudAdopcion getSolicitudById(String idSolicitud) {
        SolicitudAdopcion solicitud = null;
        String sql = "SELECT * FROM SOLICITUD_ADOPCION WHERE ID_SOLICITUD = ? LIMIT 1;";

        try (Connection con = conectar();
             PreparedStatement pStmt = con.prepareStatement(sql)) {

            pStmt.setString(1, idSolicitud);

            try (ResultSet rs = pStmt.executeQuery()) {
                if (rs.next()) {
                    Animal animal = this.getAnimalPorId(rs.getString("ID_ANIMAL"));
                    Persona solicitante = this.getPersonaPorDni(rs.getString("DNI_SOLICITANTE"));

                    solicitud = new SolicitudAdopcion(
                            rs.getString("ID_SOLICITUD"),
                            animal,
                            solicitante,
                            LocalDateTime.parse(rs.getString("FECHA_SOLICITUD")),
                            EstadoSolicitud.valueOf(rs.getString("ESTADO"))
                    );
                }
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al recuperar solicitud con ID %s: %s\n", idSolicitud, e.getMessage());
        }

        return solicitud;
    }
    
    
    // Metodos de Producto (inventario)

   
    // Crea las tablas del inventario si no existen 
    // Devuelve true si las acaba de crear, y entonces hay que meter los productos de prueba.
    private boolean asegurarTablasProducto(Connection con) throws SQLException {
        boolean existia = false;
        boolean bien = false;
        try (PreparedStatement pstmt = con.prepareStatement("PRAGMA table_info(PRODUCTO)");
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                existia = true;
                if (rs.getString("name").equals("PRECIO_UNITARIO")) {
                    bien = true;
                }
            }
        }
        try (Statement stmt = con.createStatement()) {
            if (existia && !bien) {
                
                stmt.execute("DROP TABLE IF EXISTS MOVIMIENTO_STOCK");
                stmt.execute("DROP TABLE IF EXISTS PRODUCTO");
            }
            stmt.execute("CREATE TABLE IF NOT EXISTS PRODUCTO ("
                    + "ID_PRODUCTO TEXT PRIMARY KEY NOT NULL UNIQUE, "
                    + "NOMBRE_PRODUCTO TEXT NOT NULL UNIQUE, "
                    + "CATEGORIA TEXT NOT NULL, "
                    + "UNIDAD TEXT NOT NULL,"
                    + "STOCK_ACTUAL INTEGER NOT NULL,"
                    + "STOCK_MIN INTEGER NOT NULL,"
                    + "STOCK_MAX INTEGER NOT NULL,"
                    + "PRECIO_UNITARIO REAL NOT NULL)");
            stmt.execute("CREATE TABLE IF NOT EXISTS MOVIMIENTO_STOCK ("
                    + "ID_MOVIMIENTO INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "FECHA TEXT NOT NULL,"
                    + "ID_PRODUCTO TEXT NOT NULL,"
                    + "NOMBRE_PRODUCTO TEXT NOT NULL,"
                    + "VARIACION INTEGER NOT NULL,"
                    + "STOCK_RESULTANTE INTEGER NOT NULL,"
                    + "MOTIVO TEXT NOT NULL)");
        }
        return !existia || !bien;
    }

    public boolean insertarProducto(Producto p) {
        String sql = "INSERT INTO PRODUCTO (ID_PRODUCTO, NOMBRE_PRODUCTO, CATEGORIA, UNIDAD, "
                   + "STOCK_ACTUAL, STOCK_MIN, STOCK_MAX, PRECIO_UNITARIO) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = conectar()) {
            asegurarTablasProducto(con);
            try (PreparedStatement pstmt = con.prepareStatement(sql)) {
                pstmt.setString(1, p.getId());
                pstmt.setString(2, p.getNombre());
                pstmt.setString(3, p.getCategoria().name());
                pstmt.setString(4, p.getUnidad());
                pstmt.setInt(5, p.getStockActual());
                pstmt.setInt(6, p.getStockMinimo());
                pstmt.setInt(7, p.getStockMaximo());
                pstmt.setDouble(8, p.getPrecioUnitario());
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al insertar el producto: %s\n", e.getMessage());
            return false;
        }
    }

    public boolean modificarProducto(Producto p) {
        String sql = "UPDATE PRODUCTO SET NOMBRE_PRODUCTO = ?, CATEGORIA = ?, UNIDAD = ?, "
                   + "STOCK_ACTUAL = ?, STOCK_MIN = ?, STOCK_MAX = ?, "
                   + "PRECIO_UNITARIO = ? WHERE ID_PRODUCTO = ?";
        try (Connection con = conectar()) {
            asegurarTablasProducto(con);
            try (PreparedStatement pstmt = con.prepareStatement(sql)) {
                pstmt.setString(1, p.getNombre());
                pstmt.setString(2, p.getCategoria().name());
                pstmt.setString(3, p.getUnidad());
                pstmt.setInt(4, p.getStockActual());
                pstmt.setInt(5, p.getStockMinimo());
                pstmt.setInt(6, p.getStockMaximo());
                pstmt.setDouble(7, p.getPrecioUnitario());
                pstmt.setString(8, p.getId());
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al modificar el producto: %s\n", e.getMessage());
            return false;
        }
    }

    public boolean eliminarProducto(String IdProducto) {
        String sql = "DELETE FROM PRODUCTO WHERE ID_PRODUCTO = ?";
        try (Connection con = conectar()) {
            asegurarTablasProducto(con);
            try (PreparedStatement pstmt = con.prepareStatement(sql)) {
                pstmt.setString(1, IdProducto);
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al eliminar el producto: %s\n", e.getMessage());
            return false;
        }
    }

   
    // Si la tabla se acaba de crear (refugio.db antigua), la rellena con los productos de prueba
    public List<Producto> getProductos() {
        List<Producto> productos = new ArrayList<>();
        String sql = "SELECT * FROM PRODUCTO ORDER BY ID_PRODUCTO";

        boolean recienCreada = false;
        try (Connection con = conectar()) {
            recienCreada = asegurarTablasProducto(con);
        } catch (SQLException e) {
            System.err.format("[DB] Error al preparar las tablas del inventario: %s\n", e.getMessage());
            return productos;
        }
        if (recienCreada) {
            for (Producto p : cargarProductosPrueba()) {
                insertarProducto(p);
            }
        }

        try (Connection con = conectar();
             PreparedStatement pStmt = con.prepareStatement(sql);
             ResultSet rs = pStmt.executeQuery()) {

            while (rs.next()) {
                productos.add(new Producto(
                        rs.getString("ID_PRODUCTO"),
                        rs.getString("NOMBRE_PRODUCTO"),
                        CategoriaProducto.valueOf(rs.getString("CATEGORIA")),
                        rs.getString("UNIDAD"),
                        rs.getInt("STOCK_ACTUAL"),
                        rs.getInt("STOCK_MIN"),
                        rs.getInt("STOCK_MAX"),
                        rs.getDouble("PRECIO_UNITARIO")
                ));
            }
        } catch (SQLException | InventarioException | IllegalArgumentException e) {
            System.err.format("[DB] Error al recuperar productos: %s\n", e.getMessage());
        }
        return productos;
    }

  
    public boolean insertarMovimientoStock(MovimientoStock m) {
        String sql = "INSERT INTO MOVIMIENTO_STOCK (FECHA, ID_PRODUCTO, NOMBRE_PRODUCTO, VARIACION, "
                   + "STOCK_RESULTANTE, MOTIVO) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = conectar()) {
            asegurarTablasProducto(con);
            try (PreparedStatement pstmt = con.prepareStatement(sql)) {
                pstmt.setString(1, m.getFecha().toString());
                pstmt.setString(2, m.getProductoId());
                pstmt.setString(3, m.getProductoNombre());
                pstmt.setInt(4, m.getVariacion());
                pstmt.setInt(5, m.getStockResultante());
                pstmt.setString(6, m.getMotivo());
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.format("[DB] Error al insertar el movimiento de stock: %s\n", e.getMessage());
            return false;
        }
    }

    
    // El historial completo, con el movimiento mas reciente primero
    public List<MovimientoStock> getMovimientosStock() {
        List<MovimientoStock> movimientos = new ArrayList<>();
        String sql = "SELECT * FROM MOVIMIENTO_STOCK ORDER BY ID_MOVIMIENTO DESC";

        try (Connection con = conectar()) {
            asegurarTablasProducto(con);
            try (PreparedStatement pStmt = con.prepareStatement(sql);
                 ResultSet rs = pStmt.executeQuery()) {
                while (rs.next()) {
                    movimientos.add(new MovimientoStock(
                            LocalDateTime.parse(rs.getString("FECHA")),
                            rs.getString("ID_PRODUCTO"),
                            rs.getString("NOMBRE_PRODUCTO"),
                            rs.getInt("VARIACION"),
                            rs.getInt("STOCK_RESULTANTE"),
                            rs.getString("MOTIVO")
                    ));
                }
            }
        } catch (SQLException | DateTimeException e) {
            System.err.format("[DB] Error al recuperar movimientos de stock: %s\n", e.getMessage());
        }
        return movimientos;
    }

   
    // Los mismos productos de ejemplo que usa Inventario.conDatosDePrueba()
    public static List<Producto> cargarProductosPrueba() {
        return Inventario.conDatosDePrueba().getProductos();
    }

    //IAG (herramienta: Antigravity)
    //ADAPTADO (incluidas todas las tablas de la BBDD en orden seguro respecto a claves foráneas al borrar la BBDD)
    public void borrarBBDD() {
        String[] sentenciasDrop = {
            "DROP TABLE IF EXISTS SOLICITUD_ADOPCION;",
            "DROP TABLE IF EXISTS CITAS;",
            "DROP TABLE IF EXISTS ACOGIDA;",
            "DROP TABLE IF EXISTS APADRINAMIENTO;",
            "DROP TABLE IF EXISTS MOVIMIENTO_STOCK;",
            "DROP TABLE IF EXISTS PRODUCTO;",
            "DROP TABLE IF EXISTS ANIMAL;",
            "DROP TABLE IF EXISTS PERSONA;"
        };

        try (Connection con = conectar();
             Statement stmt = con.createStatement()) {
            for (String sql : sentenciasDrop) {
                stmt.execute(sql);
            }
            System.out.println("[DB] Tablas borradas correctamente.");
        } catch (Exception e) {
            System.err.format("[DB] Error al borrar las tablas: %s\n", e.getMessage());
        }

        try {
            Files.deleteIfExists(Paths.get(SQLITE_FILE));
            System.out.println("[DB] Fichero de la BBDD borrado.");
        } catch (Exception e) {
            System.err.format("[DB] Error al borrar el fichero de la BBDD: %s\n", e.getMessage());
        }
    }
    
    // DATOS
    // mocks (los mismos que estan en la clase PantallaAdministracion)
    public static List<Animal> cargarAnimalesPrueba() {
        List<Animal> mocks = new ArrayList<>();

        mocks.add(new Animal("A001", "Toby", Especie.PERRO, "Mestizo", LocalDate.of(2022, 5, 10), EstadoAnimal.DISPONIBLE, "Es un perro miedoso", true, true, null));
        mocks.add(new Animal("A002", "Luna", Especie.GATO, "Siamés", LocalDate.of(2023, 8, 20), EstadoAnimal.EN_ACOGIDA, "Es una gata que trepa muy bien", false, true, null));
        mocks.add(new Animal("A003", "Max", Especie.PERRO, "Labrador", LocalDate.of(2021, 2, 15), EstadoAnimal.ADOPTADO, "Es un perro jugueton", true, false, null));
        mocks.add(new Animal("A004", "Kivi", Especie.PERRO, "Galgo", LocalDate.of(2016, 3, 15), EstadoAnimal.ADOPTADO, "Le encanta correr pero se cansa rápido", false, false, null));
        mocks.add(new Animal("A005", "Coco", Especie.LORO, "Guacamayo", LocalDate.of(2007, 6, 8), EstadoAnimal.DISPONIBLE, "Le gusta cantar Rosalia", false, true, null));
        mocks.add(new Animal("A006", "Anubis", Especie.GATO, "Sphynx", LocalDate.of(2018, 9, 8), EstadoAnimal.DISPONIBLE, "Es un gato muy cariñoso. Además no suelta pelos", true, true, null));
        mocks.add(new Animal("A007", "Tito", Especie.LORO, "Cacatúa", LocalDate.of(2010, 6, 21), EstadoAnimal.DISPONIBLE, "Es un loro muy inteligente y expresivo", false, false, null));
        mocks.add(new Animal("A008", "Calamardo", Especie.OTRO, "Calamar", LocalDate.of(2010, 6, 21), EstadoAnimal.DISPONIBLE, "Toca el clarinete", false, false, null));
        
        
        return mocks;
    }

    public void inicializarSiNoExiste() {
        File bdFile = new File(SQLITE_FILE);
        if (!bdFile.exists()) {
            crearTablas();
            insertarPersona(new Persona("00000000T", "usuario", "Prueba", "usuario@refugio.es", "600000000"));
            insertarPersona(new Persona("11111111A", "admin", "Principal", "admin@refugio.es", "600000001"));

            for (Animal a : cargarAnimalesPrueba()) {
                insertarAnimal(a, null);
            }

            for (Producto p : cargarProductosPrueba()) {
                insertarProducto(p);
            }
        }
    }

    public static void main(String[] args) {
        GestorBD bd = new GestorBD();
        bd.borrarBBDD();
        bd.inicializarSiNoExiste();
    }
}