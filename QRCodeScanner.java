package seminarlogger;
import javax.swing.*;
import java.io.*;
import java.net.*;

public class QRCodeScanner {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5002;
    
    public static void main(String[] args) {
        String filePath = JOptionPane.showInputDialog(null, "Enter path of QR Code image:");
        
        if (filePath == null || filePath.trim().isEmpty()) {
            System.out.println("No file selected. Exiting...");
            return;
        }
        
        // Send scan request to server
        try (
            Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
        ) {
            // Send scan request
            String request = "SCAN:" + filePath;
            out.println(request);
            System.out.println("Scanning QR Code...");
            
            // Receive response
            String response = in.readLine();
            
            if (response.startsWith("SUCCESS:")) {
                String message = response.substring(8);
                System.out.println("✓ " + message);
                JOptionPane.showMessageDialog(null, "✓ " + message);
            } else if (response.startsWith("ERROR:")) {
                String error = response.substring(6);
                System.err.println("✗ Error: " + error);
                JOptionPane.showMessageDialog(null, "Error: " + error, "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (ConnectException e) {
            String msg = "Cannot connect to server!\nMake sure ServerApp is running.";
            System.err.println("✗ " + msg);
            JOptionPane.showMessageDialog(null, msg, "Connection Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            System.err.println("✗ Error: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}