import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class SJFScheduler1 extends JFrame {
    private JTextField txtProceso, txtLlegada, txtRafaga;
    private JButton btnAgregar, btnSimular, btnLimpiar;
    private JTable tablaProcesos, tablaResultados;
    private DefaultTableModel modeloProcesos, modeloResultados;
    private JPanel panelGantt;
    private JLabel lblPromedioEspera, lblPromedioRetorno;
    private List<Proceso> procesos;
    private boolean esPreventivo;
    private JRadioButton rbNoPreventivo, rbPreventivo;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SJFScheduler1 ventana = new SJFScheduler1();
            ventana.setVisible(true);
        });
    }

    public SJFScheduler1() {
        procesos = new ArrayList<>();
        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("Simulador de Planificación SJF");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
    }

    private void inicializarComponentes() {
        // Panel superior - Entrada de datos
        JPanel panelEntrada = crearPanelEntrada();
        add(panelEntrada, BorderLayout.NORTH);

        // Panel central - Tablas
        JPanel panelCentral = crearPanelCentral();
        add(panelCentral, BorderLayout.CENTER);

        // Panel inferior - Diagrama de Gantt y resultados
        JPanel panelInferior = crearPanelInferior();
        add(panelInferior, BorderLayout.SOUTH);
    }

    private JPanel crearPanelEntrada() {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createTitledBorder("Ingreso de Procesos"));
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));

        panel.add(new JLabel("Proceso:"));
        txtProceso = new JTextField(8);
        panel.add(txtProceso);

        panel.add(new JLabel("Tiempo Llegada:"));
        txtLlegada = new JTextField(8);
        panel.add(txtLlegada);

        panel.add(new JLabel("Tiempo Ráfaga:"));
        txtRafaga = new JTextField(8);
        panel.add(txtRafaga);

        btnAgregar = new JButton("Agregar Proceso");
        btnAgregar.addActionListener(e -> agregarProceso());
        panel.add(btnAgregar);

        // Tipo de SJF
        JPanel panelTipo = new JPanel();
        panelTipo.setBorder(BorderFactory.createTitledBorder("Tipo de SJF"));
        ButtonGroup grupo = new ButtonGroup();
        rbNoPreventivo = new JRadioButton("No Preventivo", true);
        rbPreventivo = new JRadioButton("Preventivo (SRTF)");
        grupo.add(rbNoPreventivo);
        grupo.add(rbPreventivo);
        panelTipo.add(rbNoPreventivo);
        panelTipo.add(rbPreventivo);
        panel.add(panelTipo);

        btnSimular = new JButton("Simular SJF");
        btnSimular.addActionListener(e -> simularSJF());
        btnSimular.setBackground(new Color(46, 204, 113));
        btnSimular.setForeground(Color.WHITE);
        panel.add(btnSimular);

        btnLimpiar = new JButton("Limpiar");
        btnLimpiar.addActionListener(e -> limpiar());
        panel.add(btnLimpiar);

        return panel;
    }

    private JPanel crearPanelCentral() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 0));

        // Tabla de procesos ingresados
        String[] columnasProcesos = {"Proceso", "Llegada", "Ráfaga"};
        modeloProcesos = new DefaultTableModel(columnasProcesos, 0);
        tablaProcesos = new JTable(modeloProcesos);
        JScrollPane scrollProcesos = new JScrollPane(tablaProcesos);
        scrollProcesos.setBorder(BorderFactory.createTitledBorder("Procesos Ingresados"));
        panel.add(scrollProcesos);

        // Tabla de resultados
        String[] columnasResultados = {"Proceso", "Llegada", "Ráfaga", "Inicio", "Fin", "Espera", "Retorno"};
        modeloResultados = new DefaultTableModel(columnasResultados, 0);
        tablaResultados = new JTable(modeloResultados);
        JScrollPane scrollResultados = new JScrollPane(tablaResultados);
        scrollResultados.setBorder(BorderFactory.createTitledBorder("Resultados"));
        panel.add(scrollResultados);

        return panel;
    }

    private JPanel crearPanelInferior() {
        JPanel panel = new JPanel(new BorderLayout());

        // Diagrama de Gantt
        panelGantt = new JPanel();
        panelGantt.setPreferredSize(new Dimension(900, 100));
        panelGantt.setBorder(BorderFactory.createTitledBorder("Diagrama de Gantt"));
        JScrollPane scrollGantt = new JScrollPane(panelGantt);
        scrollGantt.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        panel.add(scrollGantt, BorderLayout.CENTER);

        // Promedios
        JPanel panelPromedios = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        panelPromedios.setBorder(BorderFactory.createTitledBorder("Promedios"));
        lblPromedioEspera = new JLabel("Tiempo Promedio de Espera: 0.00");
        lblPromedioRetorno = new JLabel("Tiempo Promedio de Retorno: 0.00");
        lblPromedioEspera.setFont(new Font("Arial", Font.BOLD, 12));
        lblPromedioRetorno.setFont(new Font("Arial", Font.BOLD, 12));
        panelPromedios.add(lblPromedioEspera);
        panelPromedios.add(lblPromedioRetorno);
        panel.add(panelPromedios, BorderLayout.SOUTH);

        return panel;
    }

    private void agregarProceso() {
        try {
            String nombre = txtProceso.getText().trim();
            int llegada = Integer.parseInt(txtLlegada.getText().trim());
            int rafaga = Integer.parseInt(txtRafaga.getText().trim());

            if (nombre.isEmpty() || llegada < 0 || rafaga <= 0) {
                throw new IllegalArgumentException();
            }

            Proceso p = new Proceso(nombre, llegada, rafaga);
            procesos.add(p);
            modeloProcesos.addRow(new Object[]{nombre, llegada, rafaga});

            txtProceso.setText("");
            txtLlegada.setText("");
            txtRafaga.setText("");
            txtProceso.requestFocus();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Datos inválidos. Verifique los campos.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simularSJF() {
        if (procesos.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Agregue al menos un proceso.",
                    "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        esPreventivo = rbPreventivo.isSelected();
        List<Resultado> resultados;

        if (esPreventivo) {
            resultados = simularSRTF();
        } else {
            resultados = simularSJFNoPreventivo();
        }

        mostrarResultados(resultados);
    }

    private List<Resultado> simularSJFNoPreventivo() {
        List<Proceso> cola = new ArrayList<>(procesos);
        List<Resultado> resultados = new ArrayList<>();
        List<EventoGantt> gantt = new ArrayList<>();

        int tiempoActual = 0;
        List<Proceso> procesados = new ArrayList<>();

        while (!cola.isEmpty()) {
            List<Proceso> disponibles = new ArrayList<>();
            for (Proceso p : cola) {
                if (p.getLlegada() <= tiempoActual) {
                    disponibles.add(p);
                }
            }

            if (disponibles.isEmpty()) {
                tiempoActual = cola.stream()
                        .mapToInt(Proceso::getLlegada)
                        .min().getAsInt();
                continue;
            }

            Proceso siguiente = disponibles.stream()
                    .min(Comparator.comparingInt(Proceso::getRafaga)
                            .thenComparingInt(Proceso::getLlegada))
                    .get();

            int inicio = tiempoActual;
            int fin = inicio + siguiente.getRafaga();
            int espera = inicio - siguiente.getLlegada();
            int retorno = fin - siguiente.getLlegada();

            resultados.add(new Resultado(siguiente.getNombre(),
                    siguiente.getLlegada(), siguiente.getRafaga(),
                    inicio, fin, espera, retorno));

            gantt.add(new EventoGantt(siguiente.getNombre(), inicio, fin));

            tiempoActual = fin;
            cola.remove(siguiente);
            procesados.add(siguiente);
        }

        dibujarGantt(gantt);
        return resultados;
    }

    private List<Resultado> simularSRTF() {
        List<Proceso> cola = new ArrayList<>();
        for (Proceso p : procesos) {
            cola.add(new Proceso(p.getNombre(), p.getLlegada(), p.getRafaga()));
        }

        Map<String, Integer> tiemposInicio = new HashMap<>();
        Map<String, Integer> tiemposFin = new HashMap<>();
        List<EventoGantt> gantt = new ArrayList<>();

        int tiempoActual = 0;
        Proceso procesoActual = null;
        int inicioActual = 0;

        while (!cola.isEmpty()) {
            List<Proceso> disponibles = new ArrayList<>();
            for (Proceso p : cola) {
                if (p.getLlegada() <= tiempoActual && p.getRafagaRestante() > 0) {
                    disponibles.add(p);
                }
            }

            if (disponibles.isEmpty()) {
                if (procesoActual != null) {
                    gantt.add(new EventoGantt(procesoActual.getNombre(), inicioActual, tiempoActual));
                    procesoActual = null;
                }
                tiempoActual++;
                continue;
            }

            Proceso siguiente = disponibles.stream()
                    .min(Comparator.comparingInt(Proceso::getRafagaRestante)
                            .thenComparingInt(Proceso::getLlegada))
                    .get();

            if (procesoActual != siguiente) {
                if (procesoActual != null) {
                    gantt.add(new EventoGantt(procesoActual.getNombre(), inicioActual, tiempoActual));
                }
                procesoActual = siguiente;
                inicioActual = tiempoActual;
                if (!tiemposInicio.containsKey(siguiente.getNombre())) {
                    tiemposInicio.put(siguiente.getNombre(), tiempoActual);
                }
            }

            siguiente.ejecutar(1);
            tiempoActual++;

            if (siguiente.getRafagaRestante() == 0) {
                tiemposFin.put(siguiente.getNombre(), tiempoActual);
                cola.remove(siguiente);
            }
        }

        if (procesoActual != null) {
            gantt.add(new EventoGantt(procesoActual.getNombre(), inicioActual, tiempoActual));
        }

        List<Resultado> resultados = new ArrayList<>();
        for (Proceso p : procesos) {
            int inicio = tiemposInicio.get(p.getNombre());
            int fin = tiemposFin.get(p.getNombre());
            int espera = fin - p.getLlegada() - p.getRafaga();
            int retorno = fin - p.getLlegada();
            resultados.add(new Resultado(p.getNombre(), p.getLlegada(),
                    p.getRafaga(), inicio, fin, espera, retorno));
        }

        dibujarGantt(gantt);
        return resultados;
    }

    private void mostrarResultados(List<Resultado> resultados) {
        modeloResultados.setRowCount(0);
        double sumaEspera = 0, sumaRetorno = 0;

        for (Resultado r : resultados) {
            modeloResultados.addRow(new Object[]{
                    r.nombre, r.llegada, r.rafaga, r.inicio, r.fin, r.espera, r.retorno
            });
            sumaEspera += r.espera;
            sumaRetorno += r.retorno;
        }

        double promedioEspera = sumaEspera / resultados.size();
        double promedioRetorno = sumaRetorno / resultados.size();

        lblPromedioEspera.setText(String.format("Tiempo Promedio de Espera: %.2f", promedioEspera));
        lblPromedioRetorno.setText(String.format("Tiempo Promedio de Retorno: %.2f", promedioRetorno));
    }

    private void dibujarGantt(List<EventoGantt> eventos) {
        panelGantt.removeAll();
        panelGantt.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 20));

        Color[] colores = {
                new Color(52, 152, 219), new Color(46, 204, 113),
                new Color(155, 89, 182), new Color(241, 196, 15),
                new Color(230, 126, 34), new Color(231, 76, 60),
                new Color(26, 188, 156), new Color(149, 165, 166)
        };

        Map<String, Color> colorProceso = new HashMap<>();
        int colorIndex = 0;

        for (EventoGantt e : eventos) {
            if (!colorProceso.containsKey(e.proceso)) {
                colorProceso.put(e.proceso, colores[colorIndex % colores.length]);
                colorIndex++;
            }

            int ancho = (e.fin - e.inicio) * 40;
            JPanel bloque = new JPanel();
            bloque.setPreferredSize(new Dimension(ancho, 50));
            bloque.setBackground(colorProceso.get(e.proceso));
            bloque.setBorder(BorderFactory.createLineBorder(Color.BLACK));
            bloque.setLayout(new BorderLayout());

            JLabel lblProceso = new JLabel(e.proceso, SwingConstants.CENTER);
            lblProceso.setForeground(Color.WHITE);
            lblProceso.setFont(new Font("Arial", Font.BOLD, 12));
            bloque.add(lblProceso, BorderLayout.CENTER);

            JLabel lblTiempo = new JLabel(e.inicio + "-" + e.fin, SwingConstants.CENTER);
            lblTiempo.setFont(new Font("Arial", Font.PLAIN, 10));
            bloque.add(lblTiempo, BorderLayout.SOUTH);

            panelGantt.add(bloque);
        }

        panelGantt.revalidate();
        panelGantt.repaint();
    }

    private void limpiar() {
        procesos.clear();
        modeloProcesos.setRowCount(0);
        modeloResultados.setRowCount(0);
        panelGantt.removeAll();
        panelGantt.revalidate();
        panelGantt.repaint();
        lblPromedioEspera.setText("Tiempo Promedio de Espera: 0.00");
        lblPromedioRetorno.setText("Tiempo Promedio de Retorno: 0.00");
    }

    // Clases internas
    class Proceso {
        private String nombre;
        private int llegada;
        private int rafaga;
        private int rafagaRestante;

        public Proceso(String nombre, int llegada, int rafaga) {
            this.nombre = nombre;
            this.llegada = llegada;
            this.rafaga = rafaga;
            this.rafagaRestante = rafaga;
        }

        public String getNombre() { return nombre; }
        public int getLlegada() { return llegada; }
        public int getRafaga() { return rafaga; }
        public int getRafagaRestante() { return rafagaRestante; }
        public void ejecutar(int tiempo) { rafagaRestante -= tiempo; }
    }

    class Resultado {
        String nombre;
        int llegada, rafaga, inicio, fin, espera, retorno;

        public Resultado(String nombre, int llegada, int rafaga,
                         int inicio, int fin, int espera, int retorno) {
            this.nombre = nombre;
            this.llegada = llegada;
            this.rafaga = rafaga;
            this.inicio = inicio;
            this.fin = fin;
            this.espera = espera;
            this.retorno = retorno;
        }
    }

    class EventoGantt {
        String proceso;
        int inicio, fin;

        public EventoGantt(String proceso, int inicio, int fin) {
            this.proceso = proceso;
            this.inicio = inicio;
            this.fin = fin;
        }
    }
}