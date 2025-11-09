/**
 * Class untuk menyimpan data cuaca
 * @author HAIQALRAMADHAN
 */
public class WeatherData {
    private String kota;
    private double suhu;
    private String deskripsi;
    private int kelembaban;
    private double kecepatanAngin;
    private String waktu;
    private String icon;
    
    // Constructor kosong
    public WeatherData() {
    }
    
    // Constructor dengan parameter
    public WeatherData(String kota, double suhu, String deskripsi, 
                       int kelembaban, double kecepatanAngin, String waktu, String icon) {
        this.kota = kota;
        this.suhu = suhu;
        this.deskripsi = deskripsi;
        this.kelembaban = kelembaban;
        this.kecepatanAngin = kecepatanAngin;
        this.waktu = waktu;
        this.icon = icon;
    }
    
    // Getter dan Setter methods
    public String getKota() { 
        return kota; 
    }
    
    public void setKota(String kota) { 
        this.kota = kota; 
    }
    
    public double getSuhu() { 
        return suhu; 
    }
    
    public void setSuhu(double suhu) { 
        this.suhu = suhu; 
    }
    
    public String getDeskripsi() { 
        return deskripsi; 
    }
    
    public void setDeskripsi(String deskripsi) { 
        this.deskripsi = deskripsi; 
    }
    
    public int getKelembaban() { 
        return kelembaban; 
    }
    
    public void setKelembaban(int kelembaban) { 
        this.kelembaban = kelembaban; 
    }
    
    public double getKecepatanAngin() { 
        return kecepatanAngin; 
    }
    
    public void setKecepatanAngin(double kecepatanAngin) { 
        this.kecepatanAngin = kecepatanAngin; 
    }
    
    public String getWaktu() { 
        return waktu; 
    }
    
    public void setWaktu(String waktu) { 
        this.waktu = waktu; 
    }
    
    public String getIcon() { 
        return icon; 
    }
    
    public void setIcon(String icon) { 
        this.icon = icon; 
    }
    
    @Override
    public String toString() {
        return "WeatherData{" +
                "kota='" + kota + '\'' +
                ", suhu=" + suhu +
                ", deskripsi='" + deskripsi + '\'' +
                ", kelembaban=" + kelembaban +
                ", kecepatanAngin=" + kecepatanAngin +
                ", waktu='" + waktu + '\'' +
                ", icon='" + icon + '\'' +
                '}';
    }
}