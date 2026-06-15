package com.uda.sistemabancario.gui;

import com.uda.sistemabancario.model.*;
import com.uda.sistemabancario.model.enums.*;
import com.uda.sistemabancario.service.BancoService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class BancoGUI extends JFrame {

    // ===================== ESTADO =====================

    private final BancoService               bancoService = new BancoService();
    private final List<Cliente>              clientes     = new ArrayList<>();
    private final List<Cuenta>               cuentas      = new ArrayList<>();

    private DefaultTableModel modeloClientes;
    private DefaultTableModel modeloCuentas;
    private DefaultTableModel modeloHistorial;

    private final List<JComboBox<ComboItem<Cliente>>> combosCliente   = new ArrayList<>();
    private final List<JComboBox<ComboItem<Cuenta>>>  combosCuenta    = new ArrayList<>();
    private final List<JComboBox<ComboItem<Cuenta>>>  combosRetirable = new ArrayList<>();
    private final List<JComboBox<ComboItem<Cuenta>>>  combosPlazo     = new ArrayList<>();

    // ===================== ESTILOS =====================

    private static final Color COL_AZUL    = new Color(13, 71, 161);
    private static final Color COL_MEDIO   = new Color(41, 98, 193);
    private static final Color COL_VERDE   = new Color(46, 125, 50);
    private static final Color COL_ROJO    = new Color(183, 28, 28);
    private static final Color COL_NARANJA = new Color(230, 81, 0);
    private static final Color COL_VIOLETA = new Color(74, 20, 140);
    private static final Color COL_CELESTE = new Color(2, 119, 189);
    private static final Color COL_FONDO   = new Color(240, 244, 255);
    private static final Color COL_BLANCO  = Color.WHITE;

    private static final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD   = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_TITULO = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font FONT_ITALIC = new Font("Segoe UI", Font.ITALIC, 12);

    // ===================== CONSTRUCTOR =====================

    public BancoGUI() {
        super("Sistema Bancario");
        setSize(1020, 720);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COL_FONDO);

        add(crearHeader(), BorderLayout.NORTH);
        add(crearTabs(),   BorderLayout.CENTER);

        cargarDatosDemostracion();
    }

    // ===================== HEADER =====================

    private JPanel crearHeader() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 22, 14));
        header.setBackground(COL_AZUL);

        JLabel titulo = new JLabel("Sistema Bancario");
        titulo.setFont(FONT_TITULO);
        titulo.setForeground(COL_BLANCO);

        JLabel sub = new JLabel("  |  Demo en memoria  -  Principio de Sustitucion de Liskov");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(173, 216, 230));

        header.add(titulo);
        header.add(sub);
        return header;
    }

    // ===================== TABS =====================

    private JTabbedPane crearTabs() {
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(FONT_BOLD);
        tabs.addTab("Clientes",    crearTabClientes());
        tabs.addTab("Cuentas",     crearTabCuentas());
        tabs.addTab("Operaciones", crearTabOperaciones());
        tabs.addTab("Bolsa",       crearTabBolsa());
        tabs.addTab("Servicios",   crearTabServicios());
        tabs.addTab("Prestamos",   crearTabPrestamos());
        tabs.addTab("Historial",   crearTabHistorial());
        return tabs;
    }

    // ===================== TAB: CLIENTES =====================

    private JPanel crearTabClientes() {
        JPanel panel = panelBase();

        JPanel form = formPanel("Registrar nuevo cliente");
        GridBagConstraints g = gbc();

        JTextField txtNombre = campo(22);
        JTextField txtDni    = campo(22);
        JComboBox<TipoMembresia> comboMem = new JComboBox<>(TipoMembresia.values());
        comboMem.setFont(FONT_NORMAL);

        JLabel lblInfo = infoLabel(" ");
        comboMem.addActionListener(e -> {
            TipoMembresia m = (TipoMembresia) comboMem.getSelectedItem();
            if (m != null) {
                lblInfo.setText("Comision: " + porcentaje(m.getComision())
                        + "  |  Costo mensual: $" + (int) m.getCostoMensual());
            }
        });
        comboMem.setSelectedIndex(0);

        agregarFila(form, g, 0, "Nombre completo:", txtNombre);
        agregarFila(form, g, 1, "DNI:",              txtDni);
        agregarFila(form, g, 2, "Membresia:",        comboMem);
        g.gridx = 1; g.gridy = 3; form.add(lblInfo, g);

        JButton btnReg = boton("Registrar Cliente", COL_VERDE);
        g.gridx = 0; g.gridy = 4; g.gridwidth = 2; form.add(btnReg, g);

        modeloClientes = tableModel("ID", "Nombre", "DNI", "Membresia", "Comision");
        JTable tabla = tabla(modeloClientes);

        btnReg.addActionListener(e -> {
            String nombre = txtNombre.getText().trim();
            String dni    = txtDni.getText().trim();
            if (nombre.isEmpty() || dni.isEmpty()) { error("Complete todos los campos."); return; }
            TipoMembresia m = (TipoMembresia) comboMem.getSelectedItem();
            int id = clientes.size() + 1;
            Cliente c = new Cliente(id, nombre, dni);
            c.setMembresia(m);
            clientes.add(c);
            modeloClientes.addRow(new Object[]{ id, nombre, dni, m.getNombre(), porcentaje(m.getComision()) });
            actualizarCombos();
            txtNombre.setText(""); txtDni.setText("");
            ok("Cliente '" + nombre + "' registrado con membresia " + m.getNombre() + ".");
        });

        panel.add(form,          BorderLayout.NORTH);
        panel.add(scroll(tabla), BorderLayout.CENTER);
        return panel;
    }

    // ===================== TAB: CUENTAS =====================

    private JPanel crearTabCuentas() {
        JPanel panel = panelBase();

        JPanel form = formPanel("Abrir nueva cuenta");
        GridBagConstraints g = gbc();

        JComboBox<ComboItem<Cliente>> comboCliente = registrarComboCliente();
        JComboBox<String> comboTipo = new JComboBox<>(new String[]{"Caja de Ahorro", "Plazo Fijo"});
        comboTipo.setFont(FONT_NORMAL);
        JTextField txtSaldo = campo(15); txtSaldo.setText("1000.00");
        JTextField txtTasa  = campo(15); txtTasa.setText("45.00");
        JLabel lblTasa = label("Tasa anual (%):");
        lblTasa.setVisible(false);
        txtTasa.setVisible(false);

        comboTipo.addActionListener(e -> {
            boolean esPF = comboTipo.getSelectedIndex() == 1;
            lblTasa.setVisible(esPF);
            txtTasa.setVisible(esPF);
        });

        agregarFila(form, g, 0, "Cliente:",          comboCliente);
        agregarFila(form, g, 1, "Tipo de cuenta:",   comboTipo);
        agregarFila(form, g, 2, "Saldo inicial ($):", txtSaldo);
        g.gridx = 0; g.gridy = 3; g.gridwidth = 1; form.add(lblTasa, g);
        g.gridx = 1; form.add(txtTasa, g);

        JButton btnAbrir = boton("Abrir Cuenta", COL_MEDIO);
        g.gridx = 0; g.gridy = 4; g.gridwidth = 2; form.add(btnAbrir, g);

        modeloCuentas = tableModel("ID", "Titular", "Tipo", "Saldo actual", "Tasa");
        JTable tabla = tabla(modeloCuentas);

        btnAbrir.addActionListener(e -> {
            ComboItem<Cliente> ci = (ComboItem<Cliente>) comboCliente.getSelectedItem();
            if (ci == null) { error("Registre al menos un cliente primero."); return; }
            try {
                BigDecimal saldo = new BigDecimal(txtSaldo.getText().trim());
                int id = cuentas.size() + 1;
                Cuenta cuenta;
                String tasaFila = "-";
                if (comboTipo.getSelectedIndex() == 0) {
                    CajaAhorro ca = new CajaAhorro(ci.valor, saldo);
                    ca.setIdCuenta(id);
                    cuenta = ca;
                } else {
                    BigDecimal tasa = new BigDecimal(txtTasa.getText().trim());
                    PlazoFijo pf = new PlazoFijo(ci.valor, saldo, tasa);
                    pf.setIdCuenta(id);
                    cuenta = pf;
                    tasaFila = tasa + "%";
                }
                cuentas.add(cuenta);
                actualizarCombos();
                ok("Cuenta #" + id + " abierta para " + ci.valor.getNombreCompleto() + ".");
            } catch (NumberFormatException ex) {
                error("Monto invalido. Use formato: 1000.00");
            }
        });

        panel.add(form,          BorderLayout.NORTH);
        panel.add(scroll(tabla), BorderLayout.CENTER);
        return panel;
    }

    // ===================== TAB: OPERACIONES =====================

    private JPanel crearTabOperaciones() {
        JPanel panel = panelBase();

        // ---- Depositar ----
        JPanel pDep = formPanel("Depositar");
        GridBagConstraints g = gbc();
        JComboBox<ComboItem<Cuenta>> comboDep = registrarComboCuenta();
        JTextField txtDep = campo(12);
        JButton btnDep = boton("Depositar", COL_VERDE);
        agregarFila(pDep, g, 0, "Cuenta:", comboDep);
        agregarFila(pDep, g, 1, "Monto ($):", txtDep);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2; pDep.add(btnDep, g);

        btnDep.addActionListener(e -> {
            ComboItem<Cuenta> ci = (ComboItem<Cuenta>) comboDep.getSelectedItem();
            if (ci == null) { error("No hay cuentas disponibles."); return; }
            try {
                BigDecimal monto = new BigDecimal(txtDep.getText().trim());
                bancoService.depositar(ci.valor, monto);
                txtDep.setText("");
                actualizarCombos();
                ok("Deposito de $" + monto + " realizado en cuenta #" + ci.valor.getIdCuenta() + ".");
            } catch (Exception ex) { error(ex.getMessage()); }
        });

        // ---- Retirar ----
        JPanel pRet = formPanel("Retirar  (solo Caja de Ahorro)");
        g = gbc();
        JComboBox<ComboItem<Cuenta>> comboRet = registrarComboRetirable();
        JTextField txtRet = campo(12);
        JButton btnRet = boton("Retirar", COL_ROJO);
        agregarFila(pRet, g, 0, "Cuenta:", comboRet);
        agregarFila(pRet, g, 1, "Monto ($):", txtRet);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2; pRet.add(btnRet, g);

        btnRet.addActionListener(e -> {
            ComboItem<Cuenta> ci = (ComboItem<Cuenta>) comboRet.getSelectedItem();
            if (ci == null) { error("No hay Cajas de Ahorro disponibles."); return; }
            try {
                BigDecimal monto = new BigDecimal(txtRet.getText().trim());
                bancoService.retirar((Retirable) ci.valor, monto);
                txtRet.setText("");
                actualizarCombos();
                ok("Retiro de $" + monto + " realizado.");
            } catch (Exception ex) { error(ex.getMessage()); }
        });

        // ---- Transferir ----
        JPanel pTrans = formPanel("Transferir  (comision segun membresia)");
        g = gbc();
        JComboBox<ComboItem<Cuenta>> comboTOrigen = registrarComboRetirable();
        JComboBox<ComboItem<Cuenta>> comboTDest   = registrarComboCuenta();
        JTextField txtTrans = campo(12);
        JLabel lblComTrans  = infoLabel("Seleccione cuenta origen para ver la comision.");

        comboTOrigen.addActionListener(e -> {
            ComboItem<Cuenta> ci = (ComboItem<Cuenta>) comboTOrigen.getSelectedItem();
            if (ci != null) {
                TipoMembresia m = ci.valor.getCliente().getMembresia();
                lblComTrans.setText("Membresia " + m.getNombre()
                        + "  ->  Comision: " + porcentaje(m.getComision()));
            }
        });

        JButton btnTrans = boton("Transferir", COL_MEDIO);
        agregarFila(pTrans, g, 0, "Origen:", comboTOrigen);
        agregarFila(pTrans, g, 1, "Destino:", comboTDest);
        agregarFila(pTrans, g, 2, "Monto ($):", txtTrans);
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2; pTrans.add(lblComTrans, g);
        g.gridy = 4; pTrans.add(btnTrans, g);

        btnTrans.addActionListener(e -> {
            ComboItem<Cuenta> origen = (ComboItem<Cuenta>) comboTOrigen.getSelectedItem();
            ComboItem<Cuenta> dest   = (ComboItem<Cuenta>) comboTDest.getSelectedItem();
            if (origen == null || dest == null) { error("Seleccione origen y destino."); return; }
            if (origen.valor == dest.valor) { error("El origen y destino no pueden ser la misma cuenta."); return; }
            try {
                BigDecimal monto     = new BigDecimal(txtTrans.getText().trim());
                BigDecimal comision  = bancoService.calcularComision(origen.valor, monto);
                bancoService.transferir((Retirable) origen.valor, dest.valor, monto);
                txtTrans.setText("");
                actualizarCombos();
                ok("Transferencia exitosa.\n  Monto enviado:  $" + monto
                        + "\n  Comision cobrada: $" + comision
                        + "\n  Total debitado:   $" + monto.add(comision));
            } catch (Exception ex) { error(ex.getMessage()); }
        });

        // ---- Aplicar Interes ----
        JPanel pInt = formPanel("Aplicar Interes  (solo Plazo Fijo)");
        g = gbc();
        JComboBox<ComboItem<Cuenta>> comboPlazo = registrarComboPlazo();
        JButton btnInt = boton("Aplicar Interes", COL_VIOLETA);
        agregarFila(pInt, g, 0, "Plazo Fijo:", comboPlazo);
        g.gridx = 0; g.gridy = 1; g.gridwidth = 2; pInt.add(btnInt, g);

        btnInt.addActionListener(e -> {
            ComboItem<Cuenta> ci = (ComboItem<Cuenta>) comboPlazo.getSelectedItem();
            if (ci == null) { error("No hay Plazos Fijos disponibles."); return; }
            try {
                Transaccion t = bancoService.aplicarInteres((GeneraInteres) ci.valor);
                actualizarCombos();
                ok("Interes de $" + t.getMonto() + " acreditado en cuenta #" + ci.valor.getIdCuenta() + ".");
            } catch (Exception ex) { error(ex.getMessage()); }
        });

        // Layout 2x2
        JPanel grilla = new JPanel(new GridLayout(2, 2, 10, 10));
        grilla.setBackground(COL_FONDO);
        grilla.add(pDep); grilla.add(pRet);
        grilla.add(pTrans); grilla.add(pInt);

        panel.add(grilla, BorderLayout.CENTER);
        return panel;
    }

    // ===================== TAB: BOLSA =====================

    private static final Map<String, BigDecimal> PRECIOS = new LinkedHashMap<>();
    static {
        PRECIOS.put("Apple  (AAPL)",     new BigDecimal("180.00"));
        PRECIOS.put("Google  (GOOGL)",   new BigDecimal("140.00"));
        PRECIOS.put("Microsoft  (MSFT)", new BigDecimal("380.00"));
        PRECIOS.put("Amazon  (AMZN)",    new BigDecimal("190.00"));
        PRECIOS.put("Tesla  (TSLA)",     new BigDecimal("250.00"));
    }

    private JPanel crearTabBolsa() {
        JPanel panel = panelBase();

        JPanel form = formPanel("Invertir en Bolsa  (precios simulados)");
        GridBagConstraints g = gbc();

        JComboBox<ComboItem<Cuenta>> comboCuenta = registrarComboRetirable();
        JComboBox<String> comboAccion = new JComboBox<>(PRECIOS.keySet().toArray(new String[0]));
        comboAccion.setFont(FONT_NORMAL);
        JTextField txtCantidad = campo(10); txtCantidad.setText("1");

        JLabel lblPrecio   = label("Precio unitario: -");
        JLabel lblSubtotal = label("Subtotal: -");
        JLabel lblComision = infoLabel("Comision: -");
        JLabel lblTotal    = boldLabel("Total a debitar: -");
        lblTotal.setForeground(COL_ROJO);

        Runnable calcular = () -> {
            String accion = (String) comboAccion.getSelectedItem();
            BigDecimal precio = PRECIOS.getOrDefault(accion, BigDecimal.ZERO);
            int cant = 1;
            try { cant = Integer.parseInt(txtCantidad.getText().trim()); } catch (NumberFormatException ignored) {}
            if (cant < 1) cant = 1;
            BigDecimal subtotal = precio.multiply(BigDecimal.valueOf(cant));
            lblPrecio.setText("Precio unitario: $" + precio);
            lblSubtotal.setText("Subtotal (" + cant + " acc): $" + subtotal);
            ComboItem<Cuenta> ci = (ComboItem<Cuenta>) comboCuenta.getSelectedItem();
            if (ci != null) {
                TipoMembresia m = ci.valor.getCliente().getMembresia();
                BigDecimal com  = bancoService.calcularComision(ci.valor, subtotal);
                lblComision.setText("Membresia " + m.getNombre() + "  ->  Comision: $" + com);
                lblTotal.setText("Total a debitar: $" + subtotal.add(com));
            }
        };

        comboAccion.addActionListener(ev -> calcular.run());
        comboCuenta.addActionListener(ev -> calcular.run());
        txtCantidad.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { calcular.run(); }
        });

        JButton btnInvertir = boton("Invertir", COL_NARANJA);

        agregarFila(form, g, 0, "Cuenta origen:", comboCuenta);
        agregarFila(form, g, 1, "Accion:",        comboAccion);
        agregarFila(form, g, 2, "Cantidad:",      txtCantidad);
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2;
        form.add(lblPrecio,   g); g.gridy = 4;
        form.add(lblSubtotal, g); g.gridy = 5;
        form.add(lblComision, g); g.gridy = 6;
        form.add(lblTotal,    g); g.gridy = 7;
        form.add(btnInvertir, g);

        btnInvertir.addActionListener(e -> {
            ComboItem<Cuenta> ci = (ComboItem<Cuenta>) comboCuenta.getSelectedItem();
            if (ci == null) { error("No hay Cajas de Ahorro disponibles."); return; }
            String accion = (String) comboAccion.getSelectedItem();
            BigDecimal precio = PRECIOS.get(accion);
            int cant;
            try { cant = Integer.parseInt(txtCantidad.getText().trim()); }
            catch (NumberFormatException ex) { error("Cantidad invalida."); return; }
            if (cant <= 0) { error("La cantidad debe ser mayor a 0."); return; }
            try {
                BigDecimal subtotal = precio.multiply(BigDecimal.valueOf(cant));
                BigDecimal comision = bancoService.calcularComision(ci.valor, subtotal);
                bancoService.invertirEnBolsa((Retirable) ci.valor, accion, subtotal);
                actualizarCombos();
                ok("Inversion realizada en " + accion + ".\n"
                        + "  Acciones compradas: " + cant + "\n"
                        + "  Valor invertido:    $" + subtotal + "\n"
                        + "  Comision cobrada:   $" + comision + "\n"
                        + "  Total debitado:     $" + subtotal.add(comision));
            } catch (Exception ex) { error(ex.getMessage()); }
        });

        // Panel de precios
        JPanel panelPrecios = new JPanel(new GridLayout(0, 1, 4, 4));
        panelPrecios.setBackground(new Color(225, 245, 254));
        panelPrecios.setBorder(titledBorder("Precios actuales (simulados)"));
        for (Map.Entry<String, BigDecimal> e : PRECIOS.entrySet()) {
            JLabel lbl = new JLabel("   " + e.getKey() + ":  $" + e.getValue());
            lbl.setFont(FONT_NORMAL);
            panelPrecios.add(lbl);
        }
        JLabel nota = new JLabel("   * Precios estaticos para la demo.");
        nota.setFont(FONT_ITALIC);
        nota.setForeground(Color.GRAY);
        panelPrecios.add(nota);

        JPanel centro = new JPanel(new GridLayout(1, 2, 12, 0));
        centro.setBackground(COL_FONDO);
        centro.add(form);
        centro.add(panelPrecios);
        panel.add(centro, BorderLayout.CENTER);
        return panel;
    }

    // ===================== TAB: SERVICIOS =====================

    private static final String[] SERVICIOS = { "Luz", "Agua", "Gas", "Internet", "Telefonia" };

    private JPanel crearTabServicios() {
        JPanel panel = panelBase();

        JPanel form = formPanel("Pago de Servicios");
        GridBagConstraints g = gbc();

        JComboBox<ComboItem<Cuenta>> comboCuenta = registrarComboRetirable();
        JComboBox<String> comboServicio = new JComboBox<>(SERVICIOS);
        comboServicio.setFont(FONT_NORMAL);
        JTextField txtMonto = campo(12);
        JButton btnPagar = boton("Pagar Servicio", COL_CELESTE);

        agregarFila(form, g, 0, "Cuenta:", comboCuenta);
        agregarFila(form, g, 1, "Servicio:", comboServicio);
        agregarFila(form, g, 2, "Monto ($):", txtMonto);
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2; form.add(btnPagar, g);

        btnPagar.addActionListener(e -> {
            ComboItem<Cuenta> ci = (ComboItem<Cuenta>) comboCuenta.getSelectedItem();
            if (ci == null) { error("No hay Cajas de Ahorro disponibles."); return; }
            String servicio = (String) comboServicio.getSelectedItem();
            try {
                BigDecimal monto = new BigDecimal(txtMonto.getText().trim());
                bancoService.pagarServicio((Retirable) ci.valor, servicio, monto);
                txtMonto.setText("");
                actualizarCombos();
                ok("Pago de " + servicio + " por $" + monto + " realizado correctamente.");
            } catch (Exception ex) { error(ex.getMessage()); }
        });

        JPanel info = new JPanel(new GridLayout(0, 1, 4, 4));
        info.setBackground(new Color(241, 248, 233));
        info.setBorder(titledBorder("Servicios disponibles"));
        for (String s : SERVICIOS) {
            JLabel lbl = new JLabel("   - " + s);
            lbl.setFont(FONT_NORMAL);
            info.add(lbl);
        }
        JLabel notaServ = new JLabel("   Sin comision adicional.");
        notaServ.setFont(FONT_ITALIC);
        notaServ.setForeground(Color.GRAY);
        info.add(notaServ);

        JPanel centro = new JPanel(new GridLayout(1, 2, 12, 0));
        centro.setBackground(COL_FONDO);
        centro.add(form);
        centro.add(info);
        panel.add(centro, BorderLayout.CENTER);
        return panel;
    }

    // ===================== TAB: PRESTAMOS =====================

    private JPanel crearTabPrestamos() {
        JPanel panel = panelBase();

        JPanel form = formPanel("Solicitar Prestamo");
        GridBagConstraints g = gbc();

        JComboBox<ComboItem<Cuenta>> comboCuenta = registrarComboCuenta();
        JTextField txtMonto = campo(12);
        JLabel lblInfo = infoLabel("El monto se acredita directamente en la cuenta. Sin comision.");
        JButton btnPrestamo = boton("Solicitar Prestamo", COL_VIOLETA);

        agregarFila(form, g, 0, "Cuenta:", comboCuenta);
        agregarFila(form, g, 1, "Monto ($):", txtMonto);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2; form.add(lblInfo, g);
        g.gridy = 3; form.add(btnPrestamo, g);

        btnPrestamo.addActionListener(e -> {
            ComboItem<Cuenta> ci = (ComboItem<Cuenta>) comboCuenta.getSelectedItem();
            if (ci == null) { error("No hay cuentas disponibles."); return; }
            try {
                BigDecimal monto = new BigDecimal(txtMonto.getText().trim());
                bancoService.solicitarPrestamo(ci.valor, monto);
                txtMonto.setText("");
                actualizarCombos();
                ok("Prestamo de $" + monto + " acreditado en cuenta #"
                        + ci.valor.getIdCuenta() + ".\nNuevo saldo: $" + ci.valor.consultarSaldo());
            } catch (Exception ex) { error(ex.getMessage()); }
        });

        JPanel info = new JPanel(new GridLayout(0, 1, 4, 4));
        info.setBackground(new Color(255, 243, 224));
        info.setBorder(titledBorder("Condiciones"));
        String[] lineas = {
            "   Acreditacion inmediata.",
            "   Sin comision.",
            "   Disponible para Caja de Ahorro y Plazo Fijo.",
            "   Disponible para todas las membresias."
        };
        for (String l : lineas) {
            JLabel lbl = new JLabel(l);
            lbl.setFont(FONT_NORMAL);
            info.add(lbl);
        }

        JPanel centro = new JPanel(new GridLayout(1, 2, 12, 0));
        centro.setBackground(COL_FONDO);
        centro.add(form);
        centro.add(info);
        panel.add(centro, BorderLayout.CENTER);
        return panel;
    }

    // ===================== TAB: HISTORIAL =====================

    private JPanel crearTabHistorial() {
        JPanel panel = panelBase();

        modeloHistorial = tableModel("Fecha/Hora", "Tipo", "Titular", "Cuenta #", "Monto");
        JTable tabla = tabla(modeloHistorial);

        JButton btnActualizar = boton("Actualizar historial", COL_MEDIO);
        btnActualizar.addActionListener(e -> refreshHistorial());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(COL_FONDO);
        top.add(btnActualizar);

        panel.add(top,           BorderLayout.NORTH);
        panel.add(scroll(tabla), BorderLayout.CENTER);
        return panel;
    }

    // ===================== REFRESH =====================

    private void actualizarCombos() {
        for (JComboBox<ComboItem<Cliente>> combo : combosCliente) {
            combo.removeAllItems();
            for (Cliente c : clientes) {
                combo.addItem(new ComboItem<>(c.getNombreCompleto() + "  [" + c.getDni() + "]", c));
            }
        }
        for (JComboBox<ComboItem<Cuenta>> combo : combosCuenta) {
            combo.removeAllItems();
            for (Cuenta c : cuentas) {
                combo.addItem(new ComboItem<>(labelCuenta(c), c));
            }
        }
        for (JComboBox<ComboItem<Cuenta>> combo : combosRetirable) {
            combo.removeAllItems();
            for (Cuenta c : cuentas) {
                if (c instanceof Retirable) {
                    combo.addItem(new ComboItem<>(labelCuenta(c), c));
                }
            }
        }
        for (JComboBox<ComboItem<Cuenta>> combo : combosPlazo) {
            combo.removeAllItems();
            for (Cuenta c : cuentas) {
                if (c instanceof GeneraInteres) {
                    combo.addItem(new ComboItem<>(labelCuenta(c), c));
                }
            }
        }
        refreshCuentas();
        refreshHistorial();
    }

    private void refreshCuentas() {
        if (modeloCuentas == null) return;
        modeloCuentas.setRowCount(0);
        for (Cuenta c : cuentas) {
            String tasa = (c instanceof PlazoFijo) ? ((PlazoFijo) c).getTasaInteres() + "%" : "-";
            modeloCuentas.addRow(new Object[]{
                c.getIdCuenta(),
                c.getCliente().getNombreCompleto(),
                c.getTipoCuenta(),
                "$" + c.consultarSaldo(),
                tasa
            });
        }
    }

    private void refreshHistorial() {
        if (modeloHistorial == null) return;
        modeloHistorial.setRowCount(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM HH:mm:ss");
        for (Transaccion t : bancoService.getHistorial()) {
            modeloHistorial.addRow(new Object[]{
                t.getFechaHora().format(fmt),
                t.getTipoMovimiento(),
                t.getCuenta().getCliente().getNombreCompleto(),
                "#" + t.getCuenta().getIdCuenta(),
                "$" + t.getMonto()
            });
        }
    }

    // ===================== DEMO DATA =====================

    private void cargarDatosDemostracion() {
        Cliente ana = new Cliente(1, "Ana Perez", "30111222");
        ana.setMembresia(TipoMembresia.BASICA);
        clientes.add(ana);
        modeloClientes.addRow(new Object[]{1, "Ana Perez", "30111222", "Basica", "1%"});

        Cliente luis = new Cliente(2, "Luis Gomez", "28999888");
        luis.setMembresia(TipoMembresia.BLACK);
        clientes.add(luis);
        modeloClientes.addRow(new Object[]{2, "Luis Gomez", "28999888", "Black", "0%"});

        Cliente maria = new Cliente(3, "Maria Lopez", "35222333");
        maria.setMembresia(TipoMembresia.PREMIUM);
        clientes.add(maria);
        modeloClientes.addRow(new Object[]{3, "Maria Lopez", "35222333", "Premium", "0.5%"});

        CajaAhorro cajaAna = new CajaAhorro(ana, new BigDecimal("5000.00"));
        cajaAna.setIdCuenta(1);
        cuentas.add(cajaAna);

        PlazoFijo plazoLuis = new PlazoFijo(luis, new BigDecimal("50000.00"), new BigDecimal("45.00"));
        plazoLuis.setIdCuenta(2);
        cuentas.add(plazoLuis);

        CajaAhorro cajaLuis = new CajaAhorro(luis, new BigDecimal("10000.00"));
        cajaLuis.setIdCuenta(3);
        cuentas.add(cajaLuis);

        CajaAhorro cajaMaria = new CajaAhorro(maria, new BigDecimal("8000.00"));
        cajaMaria.setIdCuenta(4);
        cuentas.add(cajaMaria);

        actualizarCombos();
    }

    // ===================== HELPERS DE REGISTRO =====================

    private JComboBox<ComboItem<Cliente>> registrarComboCliente() {
        JComboBox<ComboItem<Cliente>> combo = new JComboBox<>();
        combo.setFont(FONT_NORMAL);
        combosCliente.add(combo);
        return combo;
    }

    private JComboBox<ComboItem<Cuenta>> registrarComboCuenta() {
        JComboBox<ComboItem<Cuenta>> combo = new JComboBox<>();
        combo.setFont(FONT_NORMAL);
        combosCuenta.add(combo);
        return combo;
    }

    private JComboBox<ComboItem<Cuenta>> registrarComboRetirable() {
        JComboBox<ComboItem<Cuenta>> combo = new JComboBox<>();
        combo.setFont(FONT_NORMAL);
        combosRetirable.add(combo);
        return combo;
    }

    private JComboBox<ComboItem<Cuenta>> registrarComboPlazo() {
        JComboBox<ComboItem<Cuenta>> combo = new JComboBox<>();
        combo.setFont(FONT_NORMAL);
        combosPlazo.add(combo);
        return combo;
    }

    private String labelCuenta(Cuenta c) {
        return c.getTipoCuenta() + " #" + c.getIdCuenta()
                + " - " + c.getCliente().getNombreCompleto()
                + "  ($" + c.consultarSaldo() + ")";
    }

    // ===================== HELPERS DE UI =====================

    private JPanel panelBase() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(COL_FONDO);
        p.setBorder(new EmptyBorder(15, 15, 15, 15));
        return p;
    }

    private JPanel formPanel(String titulo) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(COL_BLANCO);
        p.setBorder(titledBorder(titulo));
        return p;
    }

    private JButton boton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setFont(FONT_BOLD);
        btn.setBackground(color);
        btn.setForeground(COL_BLANCO);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 20, 8, 20));
        btn.setOpaque(true);
        return btn;
    }

    private JTextField campo(int cols) {
        JTextField f = new JTextField(cols);
        f.setFont(FONT_NORMAL);
        return f;
    }

    private JTable tabla(DefaultTableModel modelo) {
        JTable t = new JTable(modelo);
        t.setFont(FONT_NORMAL);
        t.setRowHeight(25);
        t.setGridColor(new Color(210, 220, 240));
        t.setSelectionBackground(new Color(200, 220, 255));
        t.getTableHeader().setFont(FONT_BOLD);
        t.getTableHeader().setBackground(COL_AZUL);
        t.getTableHeader().setForeground(COL_BLANCO);
        t.getTableHeader().setReorderingAllowed(false);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        return t;
    }

    private JScrollPane scroll(JTable t) {
        return new JScrollPane(t);
    }

    private Border titledBorder(String titulo) {
        TitledBorder tb = BorderFactory.createTitledBorder(titulo);
        tb.setTitleFont(FONT_BOLD);
        tb.setTitleColor(COL_AZUL);
        return new CompoundBorder(tb, new EmptyBorder(8, 8, 8, 8));
    }

    private GridBagConstraints gbc() {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;
        return g;
    }

    private void agregarFila(JPanel p, GridBagConstraints g, int row, String texto, Component comp) {
        g.gridwidth = 1;
        g.gridx = 0; g.gridy = row; p.add(label(texto), g);
        g.gridx = 1;               p.add(comp, g);
    }

    private JLabel label(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FONT_NORMAL);
        return l;
    }

    private JLabel boldLabel(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FONT_BOLD);
        return l;
    }

    private JLabel infoLabel(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FONT_ITALIC);
        l.setForeground(COL_MEDIO);
        return l;
    }

    private DefaultTableModel tableModel(String... cols) {
        return new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private String porcentaje(double tasa) {
        if (tasa == 0) return "0% (sin comision)";
        return String.format("%.1f%%", tasa * 100);
    }

    private void ok(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Operacion exitosa", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ===================== INNER CLASS =====================

    private static class ComboItem<T> {
        final String label;
        final T      valor;
        ComboItem(String label, T valor) { this.label = label; this.valor = valor; }
        @Override public String toString() { return label; }
    }
}
