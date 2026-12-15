package san_pham_online;

import java.util.Scanner;

public class sanphan {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Nhập số lượng sản phẩm: ");
        int soLuong = scanner.nextInt();
        System.out.println("Số lượng sản phẩm đã nhập: " + soLuong);
    }
}
