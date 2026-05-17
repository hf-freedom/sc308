package com.pharmacy.entity;

public class PrescriptionItem {
    private String id;
    private String medicineId;
    private String medicineName;
    private Integer quantity;
    private String dosage;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getMedicineId() { return medicineId; }
    public void setMedicineId(String medicineId) { this.medicineId = medicineId; }
    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }
}
