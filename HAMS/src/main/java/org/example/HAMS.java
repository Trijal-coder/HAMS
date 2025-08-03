package org.example;

import java.util.*;

class User {
    String userID, name, role, phone, citizenshipNumber, password;

    public User(String userID, String name, String role, String phone, String citizenshipNumber, String password) {
        this.userID = userID;
        this.name = name;
        this.role = role;
        this.phone = phone;
        this.citizenshipNumber = citizenshipNumber;
        this.password = password;
    }
}

class Patient extends User {
    List<Appointment> appointments = new ArrayList<>();

    public Patient(String userID, String name, String phone, String citizenshipNumber, String password) {
        super(userID, name, "patient", phone, citizenshipNumber, password);
    }

    public void bookAppointment(Appointment appointment) {
        appointments.add(appointment);
        System.out.println("Appointment booked successfully.");
    }

    public void viewAppointments() {
        for (Appointment a : appointments) {
            System.out.println(a);
        }
    }
}

class Doctor {
    String doctorID, name, specialization;
    List<String> availableSlots = new ArrayList<>();

    public Doctor(String doctorID, String name, String specialization) {
        this.doctorID = doctorID;
        this.name = name;
        this.specialization = specialization;
    }

    public void updateAvailability(List<String> slots) {
        availableSlots = slots;
    }

    public void viewSchedule() {
        System.out.println("Schedule for Dr. " + name + ": " + availableSlots);
    }

    @Override
    public String toString() {
        return doctorID + ", " + name + ", " + specialization;
    }
}

class Admin extends User {
    public Admin(String userID, String name, String phone, String citizenshipNumber, String password) {
        super(userID, name, "admin", phone, citizenshipNumber, password);
    }

    public void approveAppointment(Appointment appointment) {
        appointment.status = "Confirmed";
        System.out.println("Appointment approved.");
    }

    public void cancelAppointment(Appointment appointment) {
        appointment.status = "Cancelled";
        System.out.println("Appointment cancelled.");
    }

    public void generateReports(List<Appointment> appointments) {
        Map<String, Integer> departmentCount = new HashMap<>();
        for (Appointment a : appointments) {
            departmentCount.put(a.department, departmentCount.getOrDefault(a.department, 0) + 1);
        }
        System.out.println("Appointment Summary per Department: " + departmentCount);
    }
}

class Appointment {
    static int counter = 1;
    String appointmentID, patientID, doctorID, department, date, timeSlot, status;

    public Appointment(String patientID, String doctorID, String department, String date, String timeSlot) {
        this.appointmentID = "A" + counter++;
        this.patientID = patientID;
        this.doctorID = doctorID;
        this.department = department;
        this.date = date;
        this.timeSlot = timeSlot;
        this.status = "Pending";
    }

    @Override
    public String toString() {
        return appointmentID + ", Patient: " + patientID + ", Doctor: " + doctorID + ", Dept: " + department + ", Date: " + date + "," +
                " Slot: " + timeSlot + ", Status: " + status;
    }
}

public class HAMS {
    static Scanner sc = new Scanner(System.in);
    static Map<String, Patient> patients = new HashMap<>();
    static Map<String, Admin> admins = new HashMap<>();
    static Map<String, Doctor> doctors = new HashMap<>();
    static List<Appointment> appointments = new ArrayList<>();

    public static void main(String[] args) {
        seedAdmins();
        while (true) {
            System.out.println("1. Register Patient\n2. Login Patient\n3. Admin Login\n4. Exit");
            int choice = sc.nextInt(); sc.nextLine();
            switch (choice) {
                case 1: registerPatient(); break;
                case 2: loginPatient(); break;
                case 3: loginAdmin(); break;
                case 4: System.exit(0);
            }
        }
    }

    static void registerPatient() {
        System.out.println("Enter UserID, Name, Phone, CitizenshipNumber, Password:");
        String userID = sc.nextLine();
        String name = sc.nextLine();
        String phone = sc.nextLine();
        String citizenshipNumber = sc.nextLine();
        String password = sc.nextLine();
        patients.put(userID, new Patient(userID, name, phone, citizenshipNumber, password));
        System.out.println("Patient registered successfully.");
    }

    static void loginPatient() {
        System.out.println("Enter UserID and Password:");
        String userID = sc.nextLine();
        String password = sc.nextLine();
        Patient p = patients.get(userID);
        if (p != null && p.password.equals(password)) {
            System.out.println("Logged in successfully.");
            patientMenu(p);
        } else {
            System.out.println("Invalid credentials.");
        }
    }

    static void patientMenu(Patient p) {
        while (true) {
            System.out.println("1. Book Appointment\n2. View Appointments\n3. Logout");
            int choice = sc.nextInt(); sc.nextLine();
            if (choice == 1) bookAppointment(p);
            else if (choice == 2) p.viewAppointments();
            else break;
        }
    }

    static void bookAppointment(Patient p) {
        System.out.println("Enter Department:");
        String dept = sc.nextLine();
        System.out.println("Available Doctors:");
        for (Doctor d : doctors.values()) {
            if (d.specialization.equalsIgnoreCase(dept)) System.out.println(d);
        }
        System.out.println("Enter DoctorID:");
        String doctorID = sc.nextLine();
        System.out.println("Enter Date (YYYY-MM-DD):");
        String date = sc.nextLine();
        System.out.println("Enter TimeSlot (e.g., 10:00AM):");
        String timeSlot = sc.nextLine();
        Appointment a = new Appointment(p.userID, doctorID, dept, date, timeSlot);
        p.bookAppointment(a);
        appointments.add(a);
    }

    static void loginAdmin() {
        System.out.println("Enter AdminID and Password:");
        String adminID = sc.nextLine();
        String password = sc.nextLine();
        Admin a = admins.get(adminID);
        if (a != null && a.password.equals(password)) {
            System.out.println("Admin logged in successfully.");
            adminMenu(a);
        } else {
            System.out.println("Invalid credentials.");
        }
    }

    static void adminMenu(Admin a) {
        while (true) {
            System.out.println("1. Register Doctor\n2. View Appointments\n3. Approve Appointment\n4. Generate Reports\n5. Logout");
            int choice = sc.nextInt(); sc.nextLine();
            if (choice == 1) registerDoctor();
            else if (choice == 2) viewAllAppointments();
            else if (choice == 3) approveAppointment();
            else if (choice == 4) a.generateReports(appointments);
            else break;
        }
    }

    static void registerDoctor() {
        System.out.println("Enter DoctorID, Name, Specialization:");
        String doctorID = sc.nextLine();
        String name = sc.nextLine();
        String specialization = sc.nextLine();
        doctors.put(doctorID, new Doctor(doctorID, name, specialization));
        System.out.println("Doctor registered successfully.");
    }

    static void viewAllAppointments() {
        for (Appointment a : appointments) {
            System.out.println(a);
        }
    }

    static void approveAppointment() {
        System.out.println("Enter AppointmentID to approve:");
        String appointmentID = sc.nextLine();
        for (Appointment a : appointments) {
            if (a.appointmentID.equals(appointmentID)) {
                a.status = "Confirmed";
                System.out.println("Appointment approved.");
                return;
            }
        }
        System.out.println("Appointment not found.");
    }

    static void seedAdmins() {
        admins.put("admin1", new Admin("admin1", "Admin User", "9812345678", "1234567890", "adminpass"));
    }
}
