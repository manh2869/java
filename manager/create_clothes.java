package manager;

public class create_clothes {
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

    public create_clothes(int maSp, String tenSp, String loai, long gia, String chatLieu,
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

    public String getTenSp() {
        return tenSp;
    }

    public String getLoai() {
        return loai;
    }

    public long getGia() {
        return gia;
    }

    public String getChatLieu() {
        return chatLieu;
    }

    public String getMauSac() {
        return mauSac;
    }

    public String getSize() {
        return size;
    }

    public String getXuatXu() {
        return xuatXu;
    }

    public String getThuongHieu() {
        return thuongHieu;
    }

    public int getSoLuongTon() {
        return soLuongTon;
    }

    public String getMoTa() {
        return moTa;
    }
}