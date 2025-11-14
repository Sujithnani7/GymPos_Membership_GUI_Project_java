package model;

import java.util.Date;

// ================================================
// MEMBER CLASS
// ================================================
public class Member {
    private int memberId;
    private String name;
    private String gender;
    private int age;
    private String contact;
    private String email;
    private String address;
    private String photoPath;
    private int planId;
    private int trainerId;
    private Date joinDate;
    private Date expiryDate;
    private String status;
    
    // Constructors
    public Member() {}
    
    public Member(String name, String gender, int age, String contact, String email,
                  String address, int planId, int trainerId, Date joinDate, Date expiryDate) {
        this.name = name;
        this.gender = gender;
        this.age = age;
        this.contact = contact;
        this.email = email;
        this.address = address;
        this.planId = planId;
        this.trainerId = trainerId;
        this.joinDate = joinDate;
        this.expiryDate = expiryDate;
        this.status = "Active";
    }
    
    // Getters and Setters
    public int getMemberId() { return memberId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }
    
    public int getPlanId() { return planId; }
    public void setPlanId(int planId) { this.planId = planId; }
    
    public int getTrainerId() { return trainerId; }
    public void setTrainerId(int trainerId) { this.trainerId = trainerId; }
    
    public Date getJoinDate() { return joinDate; }
    public void setJoinDate(Date joinDate) { this.joinDate = joinDate; }
    
    public Date getExpiryDate() { return expiryDate; }
    public void setExpiryDate(Date expiryDate) { this.expiryDate = expiryDate; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

// ================================================
// PLAN CLASS
// ================================================
class Plan {
    private int planId;
    private String planName;
    private int durationMonths;
    private double price;
    private String description;
    
    // Constructors
    public Plan() {}
    
    public Plan(String planName, int durationMonths, double price, String description) {
        this.planName = planName;
        this.durationMonths = durationMonths;
        this.price = price;
        this.description = description;
    }
    
    // Getters and Setters
    public int getPlanId() { return planId; }
    public void setPlanId(int planId) { this.planId = planId; }
    
    public String getPlanName() { return planName; }
    public void setPlanName(String planName) { this.planName = planName; }
    
    public int getDurationMonths() { return durationMonths; }
    public void setDurationMonths(int durationMonths) { this.durationMonths = durationMonths; }
    
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}

// ================================================
// TRAINER CLASS
// ================================================
class Trainer {
    private int trainerId;
    private String name;
    private String specialization;
    private String contact;
    private String email;
    private double salary;
    private String status;
    
    // Constructors
    public Trainer() {}
    
    public Trainer(String name, String specialization, String contact, 
                   String email, double salary) {
        this.name = name;
        this.specialization = specialization;
        this.contact = contact;
        this.email = email;
        this.salary = salary;
        this.status = "Active";
    }
    
    // Getters and Setters
    public int getTrainerId() { return trainerId; }
    public void setTrainerId(int trainerId) { this.trainerId = trainerId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

// ================================================
// PAYMENT CLASS
// ================================================
class Payment {
    private int paymentId;
    private int memberId;
    private int planId;
    private double amount;
    private String paymentMode;
    private Date paymentDate;
    private String invoicePath;
    private String remarks;
    
    // Constructors
    public Payment() {}
    
    public Payment(int memberId, int planId, double amount, 
                   String paymentMode, Date paymentDate) {
        this.memberId = memberId;
        this.planId = planId;
        this.amount = amount;
        this.paymentMode = paymentMode;
        this.paymentDate = paymentDate;
    }
    
    // Getters and Setters
    public int getPaymentId() { return paymentId; }
    public void setPaymentId(int paymentId) { this.paymentId = paymentId; }
    
    public int getMemberId() { return memberId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }
    
    public int getPlanId() { return planId; }
    public void setPlanId(int planId) { this.planId = planId; }
    
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    
    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }
    
    public Date getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Date paymentDate) { this.paymentDate = paymentDate; }
    
    public String getInvoicePath() { return invoicePath; }
    public void setInvoicePath(String invoicePath) { this.invoicePath = invoicePath; }
    
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
