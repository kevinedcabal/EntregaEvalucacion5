package vista;

import modelos.Persona;
import servicios.Ordenamiento;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class FrameOrdenamiento extends JFrame {
    private String rutaArchivoSeleccionado = "";
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private List<Persona> listaPersonas;

    public FrameOrdenamiento() {
        listaPersonas = new ArrayList<>();
        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("Carga inicial de los datos desordenados");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    private void inicializarComponentes() {
        JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        JButton btnCargar = new JButton("Cargar");
        JButton btnDesordenar = new JButton("Mezclar (Desordenar)");
        JButton btnVer = new JButton("Seleccionar para Detalle");
        JButton btnInsertar = new JButton("Insertar Nuevo");
        JButton btnOrdenarAZ = new JButton("Ordenar A-Z");
        JButton btnOrdenarZA = new JButton("Ordenar Z-A");


        panelSuperior.add(btnCargar);
        panelSuperior.add(btnDesordenar);
        panelSuperior.add(btnVer);
        panelSuperior.add(btnInsertar);
        panelSuperior.add(btnOrdenarAZ);
        panelSuperior.add(btnOrdenarZA);

        add(panelSuperior, BorderLayout.NORTH);


        modeloTabla = new DefaultTableModel(new String[]{"Nombre Completo", "Documento"}, 0);
        tabla = new JTable(modeloTabla);
        add(new JScrollPane(tabla), BorderLayout.CENTER);


        btnCargar.addActionListener(e -> {
            cargarArchivoCSV();
        });
        
        btnDesordenar.addActionListener(e -> {
            botonDesordenar();
        
        });

        btnInsertar.addActionListener(e -> {
            botonInsertar();
        });

        btnVer.addActionListener(e -> {
            botonVer();
        });

        btnOrdenarAZ.addActionListener(e -> {
            botonOrdenarAZ();
        });
        btnOrdenarZA.addActionListener(e -> {
            botonOrdenarZA();
 
        });

    }

    private void botonOrdenarAZ() {
        if (listaPersonas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Primero debes cargar un archivo CSV.");
            return;
        }
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                Ordenamiento.ordenarAZ(listaPersonas);
                return null;
            }

            @Override
            protected void done() {
                actualizarTabla();
                JOptionPane.showMessageDialog(null, "Ordenado de A a Z por Apellido 1");
            }
        };
        worker.execute();
    }

    private void botonOrdenarZA() {
        if (listaPersonas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Primero debes cargar un archivo CSV.");
            return;
        }
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                Ordenamiento.ordenarZA(listaPersonas);
                return null;
            }
        
            @Override
            protected void done() {
                actualizarTabla();
                JOptionPane.showMessageDialog(null, "Ordenado de Z a A por Apellido 1");
            }
        };
        worker.execute();

    }
    
    private void botonDesordenar() {
        if (listaPersonas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Primero debes cargar un archivo CSV.");
            return;
        }
        Ordenamiento.desordenarDatos(listaPersonas);
        actualizarTabla();
    }

    private void botonInsertar() {
        JTextField txtAp1 = new JTextField(10);
        JTextField txtAp2 = new JTextField(10);
        JTextField txtNom = new JTextField(10);
        JTextField txtDoc = new JTextField(10);

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Primer Apellido:"));
        panel.add(txtAp1);
        panel.add(new JLabel("Segundo Apellido:"));
        panel.add(txtAp2);
        panel.add(new JLabel("Nombre:"));
        panel.add(txtNom);
        panel.add(new JLabel("Documento (Solo números):"));
        panel.add(txtDoc);


        int result = JOptionPane.showConfirmDialog(this, panel, 
                "Insertar Nuevo Registro", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String ap1 = txtAp1.getText().trim();
            String ap2 = txtAp2.getText().trim();
            String nom = txtNom.getText().trim();
            String doc = txtDoc.getText().trim();

            if (ap1.isEmpty() || nom.isEmpty() || doc.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Error: Apellido 1, Nombre y Documento son obligatorios.", "Validación", JOptionPane.ERROR_MESSAGE);
                botonInsertar(); 
                return;
            }


            Persona nueva = new Persona(ap1, ap2, nom, doc);
            
            if (Ordenamiento.insertarEnArchivo(rutaArchivoSeleccionado, nueva)) {
                listaPersonas.add(0, nueva);
                actualizarTabla();
                JOptionPane.showMessageDialog(this, "¡Registro insertado con éxito!");
            }
        }
    }

    
    private void botonVer(){
        int fila = tabla.getSelectedRow();
        if (fila >= 0) {
            Persona p = listaPersonas.get(fila);
            String mensaje = "DETALLE DEL REGISTRO:\n" +
                            "----------------------\n" +
                            "Nombre: " + p.getNombreCompleto() + "\n" +
                            "Documento: " + p.getDocumento();
            JOptionPane.showMessageDialog(this, mensaje, "Dato Seleccionado", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Por favor, selecciona una fila de la tabla.");
        }

    }


    private void cargarArchivoCSV() {
        JFileChooser fileChooser = new JFileChooser();
        int seleccion = fileChooser.showOpenDialog(this);
        if (seleccion == JFileChooser.APPROVE_OPTION) {
            this.rutaArchivoSeleccionado = fileChooser.getSelectedFile().getAbsolutePath();
            listaPersonas.clear();
            try (BufferedReader br = new BufferedReader(new FileReader(fileChooser.getSelectedFile()))) {
                String linea;
                br.readLine(); 
                
                while ((linea = br.readLine()) != null) {
                    String[] partes = linea.split(";"); 
                    if (partes.length >= 4) {
                        listaPersonas.add(new Persona(partes[0].trim(), partes[1].trim(), partes[2].trim(), partes[3].trim()));
                    }
                }
                actualizarTabla();
                JOptionPane.showMessageDialog(this, "Datos cargados con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al leer CSV: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void actualizarTabla() {
        modeloTabla.setRowCount(0); 
        for (Persona persona : listaPersonas) {
            modeloTabla.addRow(new Object[]{persona.getNombreCompleto(), persona.getDocumento()});
        }
    }
    
}