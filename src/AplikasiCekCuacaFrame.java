import java.awt.Image;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.ItemEvent;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;


public class AplikasiCekCuacaFrame extends javax.swing.JFrame {

    private static final String API_KEY = "1fc3ea7adb20d0336d03e9ec1db8b6fd";
    private static final String API_URL = "https://api.openweathermap.org/data/2.5/weather";
    
    private DefaultTableModel tableModel;
    private ArrayList<WeatherData> riwayatCuaca;
    private static final String FILE_FAVORIT = "kota_favorit.txt";
    private static final String FILE_CSV = "riwayat_cuaca.csv";
    
    public AplikasiCekCuacaFrame() {
        initComponents();
        setupComponents();
        loadKotaFavorit();
        loadRiwayatCuaca();
    }

    private void setupComponents() {
        // Setup table model
        tableModel = (DefaultTableModel) tableRiwayatPencarian.getModel();
        
        // Initialize data storage
        riwayatCuaca = new ArrayList<>();
        
        // Setup ComboBox
        jComboBox1.removeAllItems();
        jComboBox1.addItem("-- Pilih Kota --");
        
        // Setup placeholder untuk TextField
        setupPlaceholder();
        
        // Resize weather icon
        setupWeatherIcon();
        
        // Add event listeners for ComboBox
        jComboBox1.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                String selected = (String) jComboBox1.getSelectedItem();
                if (selected != null && !selected.equals("-- Pilih Kota --")) {
                    fieldNamaKota.setText(selected);
                    fieldNamaKota.setForeground(java.awt.Color.BLACK);
                    cekCuaca();
                }
            }
        });
    }
    
    private void setupPlaceholder() {
        fieldNamaKota.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (fieldNamaKota.getText().equals("Masukkan Nama Kota...")) {
                    fieldNamaKota.setText("");
                    fieldNamaKota.setForeground(java.awt.Color.BLACK);
                }
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                if (fieldNamaKota.getText().isEmpty()) {
                    fieldNamaKota.setText("Masukkan Nama Kota...");
                    fieldNamaKota.setForeground(new java.awt.Color(204, 204, 204));
                }
            }
        });
    }
    
    private void setupWeatherIcon() {
        try {
            // Set icon default (cloudy)
            ImageIcon icon = new ImageIcon(getClass().getResource("/resources/cloudy.png"));
            Image scaledImage = icon.getImage().getScaledInstance(128, 128, Image.SCALE_SMOOTH);
            lblGambarCuaca.setIcon(new ImageIcon(scaledImage));
        } catch (Exception e) {
            // Jika gambar tidak ditemukan, gunakan emoji
            lblGambarCuaca.setText("☁️");
            lblGambarCuaca.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 60));
            lblGambarCuaca.setHorizontalAlignment(javax.swing.JLabel.CENTER);
        }
    }
    
    private void cekCuaca() {
        String kota = fieldNamaKota.getText().trim();
        
        // Validasi input
        if (kota.isEmpty() || kota.equals("Masukkan Nama Kota...")) {
            JOptionPane.showMessageDialog(this, 
                "Masukkan nama kota terlebih dahulu!", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            WeatherData data = getWeatherData(kota);
            if (data != null) {
                displayWeatherData(data);
                tambahKeRiwayat(data);
                // PERBAIKAN: Hapus dialog sukses yang mengganggu
                // User sudah tahu berhasil karena data muncul di layar
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Gagal mengambil data cuaca.\nPeriksa koneksi internet atau nama kota.", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Terjadi kesalahan: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private WeatherData getWeatherData(String kota) {
        try {
            String urlString = API_URL + "?q=" + kota + "&appid=" + API_KEY + "&units=metric&lang=id";
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            
            int responseCode = conn.getResponseCode();
            
            if (responseCode == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String inputLine;
                StringBuilder response = new StringBuilder();
                
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();
                
                // Parse JSON menggunakan json-simple
                org.json.simple.parser.JSONParser parser = new org.json.simple.parser.JSONParser();
                JSONObject jsonResponse = (JSONObject) parser.parse(response.toString());
                
                // Ambil nama kota
                String namaKota = (String) jsonResponse.get("name");
                
                // Ambil negara dari object "sys"
                JSONObject sys = (JSONObject) jsonResponse.get("sys");
                String negara = (String) sys.get("country");
                
                // Ambil data cuaca dari object "main"
                JSONObject main = (JSONObject) jsonResponse.get("main");
                double suhu = ((Number) main.get("temp")).doubleValue();
                long kelembaban = (Long) main.get("humidity");
                
                // Ambil data angin dari object "wind"
                JSONObject wind = (JSONObject) jsonResponse.get("wind");
                double kecepatanAngin = ((Number) wind.get("speed")).doubleValue();
                
                // Ambil deskripsi cuaca dari array "weather"
                JSONArray weatherArray = (JSONArray) jsonResponse.get("weather");
                JSONObject weather = (JSONObject) weatherArray.get(0);
                String deskripsi = (String) weather.get("description");
                String icon = (String) weather.get("icon");
                
                // Format waktu
                SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm");
                String waktu = sdf.format(new Date());
                
                // Buat object WeatherData
                WeatherData data = new WeatherData();
                data.setKota(namaKota + ", " + negara);
                data.setSuhu(suhu);
                data.setDeskripsi(deskripsi);
                data.setKelembaban((int) kelembaban);
                data.setKecepatanAngin(kecepatanAngin);
                data.setWaktu(waktu);
                data.setIcon(icon);
                
                return data;
            } else if (responseCode == 401) {
                // PERBAIKAN: Tampilkan error di sini karena spesifik API
                JOptionPane.showMessageDialog(this, 
                    "API Key tidak valid atau belum aktif.\nTunggu beberapa jam setelah registrasi.", 
                    "Error API", 
                    JOptionPane.ERROR_MESSAGE);
            } else if (responseCode == 404) {
                // PERBAIKAN: Tampilkan error di sini karena spesifik kota tidak ditemukan
                JOptionPane.showMessageDialog(this, 
                    "Kota tidak ditemukan.\nPeriksa ejaan nama kota.", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            // PERBAIKAN: Hanya log error, biarkan method pemanggil yang handle
            System.err.println("Error saat mengambil data cuaca: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    private void displayWeatherData(WeatherData data) {
        fieldSuhu.setText(String.format("%.1f °C", data.getSuhu()));
        fieldKondisi.setText(data.getDeskripsi());
        fieldKelembaban.setText(data.getKelembaban() + " %");
        fieldKecepatanAngin.setText(String.format("%.1f m/s", data.getKecepatanAngin()));
        
        // Load weather icon berdasarkan kondisi
        loadWeatherIcon(data.getIcon());
    }
    
    private void loadWeatherIcon(String iconCode) {
        try {
            String iconFileName = getIconFileName(iconCode);
            ImageIcon icon = new ImageIcon(getClass().getResource("/resources/" + iconFileName));
            Image scaledImage = icon.getImage().getScaledInstance(128, 128, Image.SCALE_SMOOTH);
            lblGambarCuaca.setIcon(new ImageIcon(scaledImage));
            lblGambarCuaca.setText("");
        } catch (Exception e) {
            // Fallback: gunakan emoji berdasarkan icon code
            String emoji = getWeatherEmoji(iconCode);
            lblGambarCuaca.setIcon(null);
            lblGambarCuaca.setText(emoji);
            lblGambarCuaca.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 60));
            lblGambarCuaca.setHorizontalAlignment(javax.swing.JLabel.CENTER);
        }
    }
    
    private String getIconFileName(String iconCode) {
        // Mapping icon code OpenWeatherMap ke file gambar lokal
        if (iconCode.startsWith("01")) return "sunny.png";      // clear sky
        if (iconCode.startsWith("02")) return "cloudy.png";     // few clouds
        if (iconCode.startsWith("03")) return "cloudy.png";     // scattered clouds
        if (iconCode.startsWith("04")) return "cloudy.png";     // broken clouds
        if (iconCode.startsWith("09")) return "rainy.png";      // shower rain
        if (iconCode.startsWith("10")) return "rainy.png";      // rain
        if (iconCode.startsWith("11")) return "stormy.png";     // thunderstorm
        if (iconCode.startsWith("13")) return "snowy.png";      // snow
        if (iconCode.startsWith("50")) return "cloudy.png";     // mist
        return "cloudy.png"; // default
    }
    
    private String getWeatherEmoji(String iconCode) {
        if (iconCode.startsWith("01")) return "☀️"; // clear sky
        if (iconCode.startsWith("02")) return "⛅"; // few clouds
        if (iconCode.startsWith("03")) return "☁️"; // scattered clouds
        if (iconCode.startsWith("04")) return "☁️"; // broken clouds
        if (iconCode.startsWith("09")) return "🌧️"; // shower rain
        if (iconCode.startsWith("10")) return "🌦️"; // rain
        if (iconCode.startsWith("11")) return "⛈️"; // thunderstorm
        if (iconCode.startsWith("13")) return "❄️"; // snow
        if (iconCode.startsWith("50")) return "🌫️"; // mist
        return "🌡️";
    }
    
    private void tambahKeRiwayat(WeatherData data) {
        riwayatCuaca.add(data);
        Object[] row = {
            data.getKota(),
            String.format("%.1f", data.getSuhu()),
            data.getDeskripsi(),
            data.getKelembaban(),
            String.format("%.1f", data.getKecepatanAngin()),
            data.getWaktu()
        };
        tableModel.addRow(row);
    }
    
    private void tambahKeFavorit() {
        String kota = fieldNamaKota.getText().trim();
        
        if (kota.isEmpty() || kota.equals("Masukkan Nama Kota...")) {
            JOptionPane.showMessageDialog(this, 
                "Masukkan nama kota terlebih dahulu!", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Cek duplikat
        for (int i = 0; i < jComboBox1.getItemCount(); i++) {
            if (jComboBox1.getItemAt(i).equalsIgnoreCase(kota)) {
                JOptionPane.showMessageDialog(this, 
                    "Kota sudah ada di daftar favorit!", 
                    "Informasi", 
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }
        
        // Tambahkan ke ComboBox
        jComboBox1.addItem(kota);
        
        // Simpan ke file
        simpanKotaFavorit(kota);
        
        JOptionPane.showMessageDialog(this, 
            "Kota berhasil ditambahkan ke favorit!", 
            "Sukses", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void simpanKotaFavorit(String kota) {
        try (FileWriter fw = new FileWriter(FILE_FAVORIT, true);
             PrintWriter writer = new PrintWriter(fw)) {
            writer.println(kota);
        } catch (IOException e) {
            System.err.println("Error menyimpan favorit: " + e.getMessage());
        }
    }
    
    private void loadKotaFavorit() {
        File file = new File(FILE_FAVORIT);
        if (!file.exists()) return;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_FAVORIT))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    jComboBox1.addItem(line.trim());
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading favorit: " + e.getMessage());
        }
    }
    
    private void simpanKeCSV() {
        if (riwayatCuaca.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Tidak ada data untuk disimpan!", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_CSV))) {
            writer.println("Kota,Suhu,Kondisi,Kelembaban,Kecepatan Angin,Waktu");
            for (WeatherData data : riwayatCuaca) {
                writer.printf("%s,%.1f,%s,%d,%.1f,%s%n",
                        data.getKota(),
                        data.getSuhu(),
                        data.getDeskripsi(),
                        data.getKelembaban(),
                        data.getKecepatanAngin(),
                        data.getWaktu());
            }
            JOptionPane.showMessageDialog(this, 
                "Data berhasil disimpan ke " + FILE_CSV, 
                "Sukses", 
                JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, 
                "Gagal menyimpan data: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void muatDariCSV() {
        File file = new File(FILE_CSV);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, 
                "File CSV tidak ditemukan!", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_CSV))) {
            tableModel.setRowCount(0);
            riwayatCuaca.clear();
            
            String line = reader.readLine(); // Skip header
            while ((line = reader.readLine()) != null) {
                // PERBAIKAN: Handle CSV dengan data yang mengandung koma (contoh: "Jakarta, ID")
                String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                
                if (parts.length >= 6) {
                    try {
                        WeatherData data = new WeatherData();
                        data.setKota(parts[0].replace("\"", ""));
                        data.setSuhu(Double.parseDouble(parts[1]));
                        data.setDeskripsi(parts[2]);
                        data.setKelembaban(Integer.parseInt(parts[3]));
                        data.setKecepatanAngin(Double.parseDouble(parts[4]));
                        data.setWaktu(parts[5]);
                        
                        riwayatCuaca.add(data);
                        Object[] row = {parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]};
                        tableModel.addRow(row);
                    } catch (NumberFormatException e) {
                        // PERBAIKAN: Skip baris yang error, lanjutkan ke baris berikutnya
                        System.err.println("Error parsing line: " + line);
                        continue;
                    }
                }
            }
            JOptionPane.showMessageDialog(this, 
                "Data berhasil dimuat dari " + FILE_CSV, 
                "Sukses", 
                JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, 
                "Gagal memuat data: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadRiwayatCuaca() {
        File file = new File(FILE_CSV);
        if (file.exists()) {
            // PERBAIKAN: Load tanpa dialog, karena ini auto-load saat startup
            try (BufferedReader reader = new BufferedReader(new FileReader(FILE_CSV))) {
                tableModel.setRowCount(0);
                riwayatCuaca.clear();
                
                String line = reader.readLine(); // Skip header
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                    
                    if (parts.length >= 6) {
                        try {
                            WeatherData data = new WeatherData();
                            data.setKota(parts[0].replace("\"", ""));
                            data.setSuhu(Double.parseDouble(parts[1]));
                            data.setDeskripsi(parts[2]);
                            data.setKelembaban(Integer.parseInt(parts[3]));
                            data.setKecepatanAngin(Double.parseDouble(parts[4]));
                            data.setWaktu(parts[5]);
                            
                            riwayatCuaca.add(data);
                            Object[] row = {parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]};
                            tableModel.addRow(row);
                        } catch (NumberFormatException e) {
                            System.err.println("Error parsing line: " + line);
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("Error loading riwayat: " + e.getMessage());
            }
        }
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        fieldNamaKota = new javax.swing.JTextField();
        jComboBox1 = new javax.swing.JComboBox<>();
        btnCekCuaca = new javax.swing.JButton();
        btnTambahFavorit = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        fieldSuhu = new javax.swing.JTextField();
        fieldKondisi = new javax.swing.JTextField();
        fieldKelembaban = new javax.swing.JTextField();
        fieldKecepatanAngin = new javax.swing.JTextField();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tableRiwayatPencarian = new javax.swing.JTable();
        btnSimpanCSV = new javax.swing.JButton();
        btnMuatCSV = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        lblGambarCuaca = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(0, 153, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED), "APLIKASI CEK CUACA", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Times New Roman", 1, 24))); // NOI18N
        jPanel1.setForeground(new java.awt.Color(0, 0, 0));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setText("MASUKKAN NAMA KOTA");

        jLabel2.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setText("PILIH KOTA FAVORIT");

        fieldNamaKota.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        fieldNamaKota.setForeground(new java.awt.Color(0, 0, 0));
        fieldNamaKota.setText("Masukkan Nama Kota...");

        jComboBox1.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jComboBox1.setForeground(new java.awt.Color(0, 0, 0));
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Banjarmasin", "Balikpapan", "Samarinda", "Tabalong" }));

        btnCekCuaca.setBackground(new java.awt.Color(0, 0, 0));
        btnCekCuaca.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        btnCekCuaca.setForeground(new java.awt.Color(255, 255, 255));
        btnCekCuaca.setText("Cek Cuaca");
        btnCekCuaca.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCekCuacaActionPerformed(evt);
            }
        });

        btnTambahFavorit.setBackground(new java.awt.Color(0, 0, 0));
        btnTambahFavorit.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        btnTambahFavorit.setForeground(new java.awt.Color(255, 255, 255));
        btnTambahFavorit.setText("Tambah Ke Favorit");
        btnTambahFavorit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahFavoritActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 292, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(105, 105, 105)
                        .addComponent(btnCekCuaca)
                        .addGap(18, 18, 18)
                        .addComponent(btnTambahFavorit)
                        .addGap(0, 129, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jComboBox1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(fieldNamaKota))))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(47, 47, 47)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(fieldNamaKota, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(31, 31, 31)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 52, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCekCuaca)
                    .addComponent(btnTambahFavorit))
                .addGap(16, 16, 16))
        );

        jPanel2.setBackground(new java.awt.Color(0, 153, 255));
        jPanel2.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel3.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setText("Suhu");

        jLabel4.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 0));
        jLabel4.setText("Kondisi");

        jLabel5.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 0, 0));
        jLabel5.setText("Kelembaban ");

        jLabel6.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 0, 0));
        jLabel6.setText("Kecepatan Angin");

        fieldSuhu.setEditable(false);
        fieldSuhu.setBackground(new java.awt.Color(255, 255, 255));
        fieldSuhu.setFont(new java.awt.Font("Times New Roman", 0, 16)); // NOI18N

        fieldKondisi.setEditable(false);
        fieldKondisi.setBackground(new java.awt.Color(255, 255, 255));

        fieldKelembaban.setEditable(false);
        fieldKelembaban.setBackground(new java.awt.Color(255, 255, 255));

        fieldKecepatanAngin.setEditable(false);
        fieldKecepatanAngin.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6)
                    .addComponent(jLabel5)
                    .addComponent(jLabel4)
                    .addComponent(jLabel3))
                .addGap(12, 12, 12)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(fieldKelembaban, javax.swing.GroupLayout.DEFAULT_SIZE, 510, Short.MAX_VALUE)
                    .addComponent(fieldKondisi, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(fieldSuhu, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(fieldKecepatanAngin))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(30, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(fieldSuhu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(fieldKondisi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(fieldKelembaban, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(fieldKecepatanAngin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6))
                .addContainerGap())
        );

        jPanel3.setBackground(new java.awt.Color(0, 153, 255));
        jPanel3.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        tableRiwayatPencarian.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        tableRiwayatPencarian.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null}
            },
            new String [] {
                "Kota", "Suhu (C)", "Kondisi", "Kelembaban (%)", "Angin (m/s)", "Waktu"
            }
        ));
        jScrollPane1.setViewportView(tableRiwayatPencarian);

        btnSimpanCSV.setBackground(new java.awt.Color(0, 0, 0));
        btnSimpanCSV.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpanCSV.setText("Simpan Ke CSV");
        btnSimpanCSV.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanCSVActionPerformed(evt);
            }
        });

        btnMuatCSV.setBackground(new java.awt.Color(0, 0, 0));
        btnMuatCSV.setForeground(new java.awt.Color(255, 255, 255));
        btnMuatCSV.setText("Muat Dari CSV");
        btnMuatCSV.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMuatCSVActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jScrollPane1)
                        .addContainerGap())
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnSimpanCSV, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnMuatCSV)
                        .addGap(47, 47, 47))))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 239, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnSimpanCSV, javax.swing.GroupLayout.DEFAULT_SIZE, 33, Short.MAX_VALUE)
                    .addComponent(btnMuatCSV, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        jPanel4.setBackground(new java.awt.Color(0, 153, 255));
        jPanel4.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        lblGambarCuaca.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/sunny.png"))); // NOI18N

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap(72, Short.MAX_VALUE)
                .addComponent(lblGambarCuaca)
                .addGap(65, 65, 65))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(lblGambarCuaca, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(36, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(12, 12, 12))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCekCuacaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCekCuacaActionPerformed
        cekCuaca();
    }//GEN-LAST:event_btnCekCuacaActionPerformed

    private void btnTambahFavoritActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahFavoritActionPerformed
        tambahKeFavorit();
    }//GEN-LAST:event_btnTambahFavoritActionPerformed

    private void btnSimpanCSVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanCSVActionPerformed
        simpanKeCSV();
    }//GEN-LAST:event_btnSimpanCSVActionPerformed

    private void btnMuatCSVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMuatCSVActionPerformed
        muatDariCSV();
    }//GEN-LAST:event_btnMuatCSVActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(AplikasiCekCuacaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(AplikasiCekCuacaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(AplikasiCekCuacaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(AplikasiCekCuacaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new AplikasiCekCuacaFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCekCuaca;
    private javax.swing.JButton btnMuatCSV;
    private javax.swing.JButton btnSimpanCSV;
    private javax.swing.JButton btnTambahFavorit;
    private javax.swing.JTextField fieldKecepatanAngin;
    private javax.swing.JTextField fieldKelembaban;
    private javax.swing.JTextField fieldKondisi;
    private javax.swing.JTextField fieldNamaKota;
    private javax.swing.JTextField fieldSuhu;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblGambarCuaca;
    private javax.swing.JTable tableRiwayatPencarian;
    // End of variables declaration//GEN-END:variables
}
