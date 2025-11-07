package seminarlogger;
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class ClientApp extends JFrame {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5002;
    
    private JTextField nameField, regField, seminarField;
    private JButton generateBtn;
    
    public ClientApp() {
        setTitle("Seminar Registration");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Create UI components
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        panel.add(new JLabel("Name:"));
        nameField = new JTextField();
        panel.add(nameField);
        
        panel.add(new JLabel("Reg No:"));
        regField = new JTextField();
        panel.add(regField);
        
        panel.add(new JLabel("Seminar:"));
        seminarField = new JTextField();
        panel.add(seminarField);
        
        generateBtn = new JButton("Generate QR");
        generateBtn.addActionListener(e -> generateQRCode());
        panel.add(new JLabel("")); // Empty cell
        panel.add(generateBtn);
        
        add(panel);
        setVisible(true);
    }
    
    private void generateQRCode() {
        String name = nameField.getText().trim();
        String reg = regField.getText().trim();
        String seminar = seminarField.getText().trim();
        
        // Validation
        if (name.isEmpty() || reg.isEmpty() || seminar.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!");
            return;
        }
        
        // Send to server via socket
        try (
            Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
        ) {
            // Send registration request
            String request = "REGISTER:" + name + "|" + reg + "|" + seminar;
            out.println(request);
            
            // Receive response
            String response = in.readLine();
            
            if (response.startsWith("SUCCESS:")) {
                String message = response.substring(8); // Remove "SUCCESS:"
                JOptionPane.showMessageDialog(this, "QR Code Generated!\n" + message);
                
                // Clear fields
                nameField.setText("");
                regField.setText("");
                seminarField.setText("");
            } else if (response.startsWith("ERROR:")) {
                String error = response.substring(6); // Remove "ERROR:"
                JOptionPane.showMessageDialog(this, "Error: " + error, "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (ConnectException e) {
            JOptionPane.showMessageDialog(this, 
                "Cannot connect to server!\nMake sure ServerApp is running.", 
                "Connection Error", 
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClientApp());
    }
}

