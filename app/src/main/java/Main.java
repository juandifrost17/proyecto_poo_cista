import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

// Punto de entrada para la versión de CONSOLA (Command Line Interface).
// Útil para pruebas rápidas, depuración o entornos sin entorno gráfico.
public class Main {

    // Contraseña "Hardcoded" para acceso de administrador en modo consola.
    private static final String CODIGO_ADMIN = "Cubafrost37";

    // Scanner único para leer la entrada del teclado en toda la ejecución.
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        // 1. Inicialización de la Capa de Datos (Repositorios).
        // Nota: Se usan las mismas implementaciones que en FxApp, por lo que comparten
        // los datos guardados en disco (si usan Serializable).
        IUsuarioRepositorio userRepo = new RepositorioUsuariosSerializable();
        IServicioRepositorio servRepo = new RepositorioServiciosSerializable();
        ITransaccionRepositorio transRepo = new RepositorioTransaccionMemoria();
        Notificador notificador = new NotificadorConsola();

        // 2. Inicialización de utilidades.
        IImportadorExcel importadorExcel = new ImportadorExcelBilletera(userRepo, servRepo);

        // 3. Inicialización de la Capa de Lógica de Negocio (Controladores).
        ModoUsuario modoUsuario = new ModoUsuario(userRepo, transRepo, servRepo, notificador);
        ModoAdmin modoAdmin = new ModoAdmin(userRepo, servRepo, transRepo, importadorExcel);

        // 4. Bucle principal del menú.
        boolean salir = false;
        while (!salir) {
            System.out.println("==== MENÚ PRINCIPAL ====");
            System.out.println("1. Modo Usuario");
            System.out.println("2. Modo Admin");
            System.out.println("0. Salir");
            System.out.print("Opción: ");
            String op = sc.nextLine();

            switch (op) {
                case "1" -> menuUsuario(modoUsuario);
                case "2" -> {
                    // Autenticación simple para admin.
                    System.out.print("Código admin: ");
                    if (CODIGO_ADMIN.equals(sc.nextLine())) {
                        menuAdmin(modoAdmin);
                    } else {
                        System.out.println("Código incorrecto.");
                    }
                }
                case "0" -> salir = true;
                default -> {
                    System.out.println("Opción inválida.");
                }
            }
        }
    }

    // --- SUB-MENÚ: ADMINISTRADOR ---
    private static void menuAdmin(ModoAdmin admin) {
        boolean salir = false;
        while (!salir) {
            System.out.println("==== MODO ADMIN ====");
            System.out.println("1. Crear usuario");
            System.out.println("2. Crear servicio");
            System.out.println("3. Cargar datos (Excel)"); // Funcionalidad clave del admin.
            System.out.println("4. Listar usuarios");
            System.out.println("5. Listar servicios");
            System.out.println("6. Listar transacciones");
            System.out.println("7. Salir");
            System.out.print("Opción: ");
            String op = sc.nextLine();

            try {
                switch (op) {
                    case "1" -> {
                        // Captura de datos línea a línea.
                        System.out.print("Nombre: "); String nombre = sc.nextLine();
                        System.out.print("Apellido: "); String apellido = sc.nextLine();
                        System.out.print("Cédula: "); String cedula = sc.nextLine();
                        System.out.print("Alias: "); String alias = sc.nextLine();
                        System.out.print("Email: "); String email = sc.nextLine();
                        System.out.print("Contraseña: "); String pass = sc.nextLine();
                        System.out.print("Teléfono (593... o +593...): "); String tel = sc.nextLine();
                        System.out.print("Fecha nacimiento (yyyy-mm-dd): "); String fecha = sc.nextLine();

                        LocalDate fn = LocalDate.parse(fecha.trim());
                        // Delegación a la lógica de negocio.
                        admin.crearUsuario(nombre, apellido, cedula, alias, email, pass, fn, tel);
                        System.out.println("Usuario creado.");
                    }
                    case "2" -> {
                        System.out.print("Código: "); String codigo = sc.nextLine();
                        System.out.print("Nombre servicio: "); String nombre = sc.nextLine();
                        System.out.print("Valor: "); double valor = Double.parseDouble(sc.nextLine());

                        admin.crearServicio(codigo, nombre, valor);
                        System.out.println("Servicio creado.");
                    }
                    case "3" -> {
                        // Carga masiva desde Excel.
                        System.out.print("Ruta del Excel: ");
                        String ruta = sc.nextLine();
                        ResultadoImportacion r = admin.cargarDesdeExcel(ruta);

                        System.out.println("Importación completada.");
                        System.out.println("Usuarios cargados: " + r.getUsuariosCargados());
                        System.out.println("Servicios cargados: " + r.getServiciosCargados());
                    }
                    case "4" -> {
                        // Reporte de usuarios.
                        List<Usuario> usuarios = admin.listarUsuarios();
                        if (usuarios.isEmpty()) System.out.println("No hay usuarios.");
                        else for (Usuario u : usuarios) System.out.println(UsuarioFormatter.lineaDetalle(u));
                    }
                    case "5" -> {
                        // Reporte de servicios.
                        List<Servicio> servicios = admin.listarServicios();
                        if (servicios.isEmpty()) System.out.println("No hay servicios.");
                        else for (Servicio s : servicios) System.out.println(s.getCodigo() + " - " + s.getNombre() + " - $" + s.getValor());
                    }
                    case "6" -> {
                        // Reporte de auditoría global.
                        List<Transaccion> trans = admin.listarTransacciones();
                        if (trans.isEmpty()) System.out.println("No hay transacciones.");
                        else for (Transaccion t : trans) System.out.println(t);
                    }
                    case "7" -> salir = true;
                    default -> {
                        System.out.println("Opción inválida.");
                    }
                }
            } catch (Exception e) {
                // Manejo centralizado de excepciones en la vista.
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // --- SUB-MENÚ: ACCESO USUARIO (LOGIN/REGISTRO) ---
    private static void menuUsuario(ModoUsuario modoUsuario) {
        boolean volver = false;
        while (!volver) {
            System.out.println("==== MODO USUARIO ====");
            System.out.println("1. Registrarse");
            System.out.println("2. Iniciar sesión");
            System.out.println("0. Volver");
            System.out.print("Opción: ");
            String op = sc.nextLine();

            try {
                switch (op) {
                    case "1" -> registrarUsuario(modoUsuario);
                    case "2" -> {
                        String alias = pedir("Alias: ");
                        String pass = pedir("Contraseña: ");
                        // Valida credenciales antes de entrar al menú de sesión.
                        modoUsuario.login(alias, pass);
                        sesionUsuario(modoUsuario, alias, pass);
                    }
                    case "0" -> volver = true;
                    default -> {
                        System.out.println("Opción inválida.");
                    }
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // --- SESIÓN ACTIVA DE USUARIO ---
    private static void sesionUsuario(ModoUsuario modoUsuario, String alias, String pass) {
        boolean salirSesion = false;
        while (!salirSesion) {
            System.out.println("==== SESIÓN INICIADA ====");
            System.out.println("Usuario: " + alias);
            System.out.println("1. Ver mis datos");
            System.out.println("2. Consultar saldo");
            System.out.println("3. Depositar");
            System.out.println("4. Retirar");
            System.out.println("5. Transferir");
            System.out.println("6. Pagar servicio");
            System.out.println("7. Historial");
            System.out.println("8. Cerrar sesión");
            System.out.println("0. Volver");
            System.out.print("Opción: ");
            String op = sc.nextLine();

            try {
                switch (op) {
                    case "1" -> {
                        System.out.println(modoUsuario.verMisDatos(alias, pass));
                    }
                    case "2" -> {
                        System.out.println("Saldo: " + String.format("%.2f", modoUsuario.saldo(alias, pass)));
                    }
                    case "3" -> {
                        double monto = Double.parseDouble(pedir("Monto: "));
                        modoUsuario.depositar(alias, pass, monto);
                        System.out.println("Depósito realizado.");
                    }
                    case "4" -> {
                        double monto = Double.parseDouble(pedir("Monto: "));
                        modoUsuario.retirar(alias, pass, monto);
                        System.out.println("Retiro realizado.");
                    }
                    case "5" -> {
                        String destino = pedir("Alias destino: ");
                        double monto = Double.parseDouble(pedir("Monto: "));
                        modoUsuario.transferir(alias, pass, destino, monto);
                        System.out.println("Transferencia realizada.");
                    }
                    case "6" -> {
                        String codigo = pedir("Código del servicio: ");
                        Servicio s = buscarServicioPorCodigo(modoUsuario, codigo);
                        if (s == null) throw new ExcepcionBase("Servicio no encontrado.");

                        System.out.println("Servicio: " + s.getNombre());
                        System.out.println("Valor: $" + String.format("%.2f", s.getValor()));

                        String conf = pedir("¿Confirmar pago? (S/N): ").trim().toUpperCase();
                        if (conf.equals("S")) {
                            modoUsuario.pagarServicio(alias, pass, codigo);
                            System.out.println("Pago realizado.");
                        } else {
                            System.out.println("Pago cancelado.");
                        }
                    }
                    case "7" -> {
                        List<Transaccion> hist = modoUsuario.historial(alias, pass);
                        if (hist.isEmpty()) System.out.println("No hay transacciones.");
                        else for (Transaccion t : hist) System.out.println(t);
                    }
                    case "8", "0" -> salirSesion = true;
                    default -> {
                        System.out.println("Opción inválida.");
                    }
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void registrarUsuario(ModoUsuario modoUsuario) {
        String nombre = pedir("Nombre: ");
        String apellido = pedir("Apellido: ");
        String cedula = pedir("Cédula: ");
        String alias = pedir("Alias: ");
        String email = pedir("Email: ");
        String pass = pedir("Contraseña: ");
        String fecha = pedir("Fecha nacimiento (yyyy-mm-dd): ");
        String tel = pedir("Teléfono (593... o +593...): ");

        LocalDate fn;
        try {
            fn = LocalDate.parse(fecha.trim());
        } catch (Exception e) {
            throw new ExcepcionBase("Fecha inválida. Use el formato yyyy-mm-dd.");
        }
        Usuario u = modoUsuario.registrar(nombre, apellido, cedula, alias, email, pass, fn, tel);
        System.out.println("Registrado.");
        System.out.println(UsuarioFormatter.lineaDetalle(u));
    }

    // Método auxiliar para buscar servicios (lógica de UI para confirmar pago).
    private static Servicio buscarServicioPorCodigo(ModoUsuario modoUsuario, String codigo) {
        if (codigo == null) return null;
        String c = codigo.trim();
        if (c.isEmpty()) return null;

        List<Servicio> servicios = modoUsuario.listarServicios();
        for (Servicio s : servicios) {
            if (s != null && s.getCodigo() != null && s.getCodigo().equalsIgnoreCase(c)) {
                return s;
            }
        }
        return null;
    }

    // --- UTILIDADES DE CONSOLA ---
    private static String pedir(String msg) {
        System.out.print(msg);
        return sc.nextLine();
    }

}