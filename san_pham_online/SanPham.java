package san_pham_online;

public class SanPham {
    private int maSp;
    private String tenSp;
    private String loai;
    private long gia;
    private String chatLieu;
    private String mauSac;
    private String size;
    private String xuatXu;
    private String thuongHieu;
    private int soLuongTon;
    private String moTa;

    public SanPham() {
    }

    public SanPham(int maSp, String tenSp, String loai, long gia, String chatLieu,
            String mauSac, String size, String xuatXu, String thuongHieu,
            int soLuongTon, String moTa) {
        this.maSp = maSp;
        this.tenSp = tenSp;
        this.loai = loai;
        this.gia = gia;
        this.chatLieu = chatLieu;
        this.mauSac = mauSac;
        this.size = size;
        this.xuatXu = xuatXu;
        this.thuongHieu = thuongHieu;
        this.soLuongTon = soLuongTon;
        this.moTa = moTa;
    }

    public int getMaSp() {
        return maSp;
    }

    public void setMaSp(int maSp) {
        this.maSp = maSp;
    }

    public String getTenSp() {
        return tenSp;
    }

    public void setTenSp(String tenSp) {
        this.tenSp = tenSp;
    }

    public String getLoai() {
        return loai;
    }

    public void setLoai(String loai) {
        this.loai = loai;
    }

    public long getGia() {
        return gia;
    }

    public void setGia(long gia) {
        this.gia = gia;
    }

    public String getChatLieu() {
        return chatLieu;
    }

    public void setChatLieu(String chatLieu) {
        this.chatLieu = chatLieu;
    }

    public String getMauSac() {
        return mauSac;
    }

    public void setMauSac(String mauSac) {
        this.mauSac = mauSac;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getXuatXu() {
        return xuatXu;
    }

    public void setXuatXu(String xuatXu) {
        this.xuatXu = xuatXu;
    }

    public String getThuongHieu() {
        return thuongHieu;
    }

    public void setThuongHieu(String thuongHieu) {
        this.thuongHieu = thuongHieu;
    }

    public int getSoLuongTon() {
        return soLuongTon;
    }

    public void setSoLuongTon(int soLuongTon) {
        this.soLuongTon = soLuongTon;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }
}