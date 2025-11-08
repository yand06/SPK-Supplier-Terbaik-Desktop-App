package model;

/**
 *
 * @author YAND_LAAWE
 */
public class Supplier {

    String id_supplier;
    String nama;

    public Supplier(String id_supplier, String nama) {
        this.id_supplier = id_supplier;
        this.nama = nama;
    }

    public String getId_supplier() {
        return id_supplier;
    }

    public void setId_supplier(String id_supplier) {
        this.id_supplier = id_supplier;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

}
