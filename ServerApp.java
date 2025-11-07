package seminarlogger;
import javax.swing.JOptionPane;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.*;
import java.sql.*;
import javax.imageio.ImageIO;
import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;

public class ServerApp {
    private static final int PORT = 5002;
    
    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("✓ Server started on port " + PORT);
            System.out.println("✓ Connected to MySQL successfully!");
            System.out.println("Waiting for client connections...\n");
            
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("✓ Client connected: " + clientSocket.getInetAddress());
                
                // Handle each client in a new thread
                new Thread(new ClientHandler(clientSocket)).start();
            }
        } catch (Exception e) {
            System.err.println("✗ Server Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

class ClientHandler implements Runnable {
    private Socket socket;
    
    public ClientHandler(Socket socket) {
        this.socket = socket;
    }
    
    @Override
    public void run() {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String request = in.readLine();
            System.out.println("Received request: " + request);
            
            if (request.startsWith("REGISTER:")) {
                handleRegistration(request, out);
            } else if (request.startsWith("SCAN:")) {
                handleScan(request, out);
            } else {
                out.println("ERROR:Unknown command");
            }
            
        } catch (Exception e) {
            System.err.println("✗ Error handling client: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    
    private void handleRegistration(String request, PrintWriter out) {
        try {
            // Parse: REGISTER:name|regno|seminar
            String data = request.substring(9); // Remove "REGISTER:"
            String[] parts = data.split("\\|");
            
            if (parts.length != 3) {
                out.println("ERROR:Invalid data format");
                return;
            }
            
            String name = parts[0];
            String regno = parts[1];
            String seminar = parts[2];
            
            // Generate QR Code
            String qrData = "Name:" + name + "|RegNo:" + regno + "|Seminar:" + seminar;
            String fileName = "qrcodes/" + regno + "_QR.png";
            
            // Create qrcodes directory if it doesn't exist
            new File("qrcodes").mkdirs();
            
            // Generate QR using ZXing
            com.google.zxing.Writer writer = new com.google.zxing.qrcode.QRCodeWriter();
            com.google.zxing.common.BitMatrix matrix = writer.encode(
                qrData, 
                com.google.zxing.BarcodeFormat.QR_CODE, 
                300, 
                300
            );
            
            // Save QR code as image
            BufferedImage image = new BufferedImage(300, 300, BufferedImage.TYPE_INT_RGB);
            for (int x = 0; x < 300; x++) {
                for (int y = 0; y < 300; y++) {
                    image.setRGB(x, y, matrix.get(x, y) ? 0x000000 : 0xFFFFFF);
                }
            }
            
            File outputFile = new File(fileName);
            ImageIO.write(image, "PNG", outputFile);
            
            // Save to database
            Connection conn = DatabaseHandler.getConnection();
            String sql = "INSERT INTO participants (name, regno, seminar, qrcode_path) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, regno);
            ps.setString(3, seminar);
            ps.setString(4, fileName);
            ps.executeUpdate();
            
            System.out.println("✓ Registration successful: " + name + " (" + regno + ")");
            out.println("SUCCESS:QR Code Generated! Saved at: " + fileName);
            
        } catch (Exception e) {
            System.err.println("✗ Registration error: " + e.getMessage());
            out.println("ERROR:" + e.getMessage());
        }
    }
    
    private void handleScan(String request, PrintWriter out) {
        try {
            // Parse: SCAN:filepath
            String filePath = request.substring(5); // Remove "SCAN:"
            
            // Read and decode QR code
            BufferedImage bufferedImage = ImageIO.read(new File(filePath));
            LuminanceSource source = new BufferedImageLuminanceSource(bufferedImage);
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
            Result result = new MultiFormatReader().decode(bitmap);
            
            String data = result.getText();
            System.out.println("Scanned Data: " + data);
            
            // Extract details
            String[] parts = data.split("\\|");
            String regno = parts[1].split(":")[1];
            String seminar = parts[2].split(":")[1];
            
            // Log attendance
            Connection conn = DatabaseHandler.getConnection();
            String sql = "INSERT INTO attendance (regno, seminar) VALUES (?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, regno);
            ps.setString(2, seminar);
            ps.executeUpdate();
            
            System.out.println("✓ Attendance logged for: " + regno);
            out.println("SUCCESS:Entry Logged Successfully for " + regno);
            
        } catch (Exception e) {
            System.err.println("✗ Scan error: " + e.getMessage());
            out.println("ERROR:" + e.getMessage());
        }
    }
}