// Declare the package name for organization
package hospital;

// Import necessary Java classes for I/O, date handling, and collections
import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

// Interface defining behavior for medical staff
interface MedicalStaff {
    // Contract method that must be implemented by medical staff
    void performDuty();
}

// Custom exception for appointment scheduling conflicts
class AppointmentConflictException extends Exception {
    // Constructor with error message
    public AppointmentConflictException(String message) {
        super(message);  // Pass message to parent Exception class
    }
}

// Custom exception for file operation errors
class FileOperationException extends Exception {
    // Constructor with message and cause
    public FileOperationException(String message, Throwable cause) {
        super(message, cause);  // Initialize with message and underlying exception
    }
}

// Abstract base class representing a person in the hospital system
abstract class Person {
    // Private fields (encapsulation)
    private String id;    // Unique identifier
    private String name;  // Full name
    private int age;      // Age in years
    
    // Constructor to initialize person properties
    public Person(String id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }
    
    // Public getters for private fields (encapsulation)
    public String getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    
    // Abstract method must be implemented by subclasses
    public abstract void displayInfo();
    
    // Convert person data to string format for file storage
    public String toFileString() {
        // CSV format: id,name,age
        return id + "," + name + "," + age;
    }
}

// Concrete class representing a patient
class Patient extends Person {
    private String condition;  // Medical condition
    
    // Constructor for creating from user input
    public Patient(String id, String name, int age, String condition) {
        super(id, name, age);  // Call parent constructor
        this.condition = condition;
    }
    
    // Constructor for loading from file
    public Patient(String fileString) {
        // Split CSV string and call parent constructor
        super(fileString.split(",")[0], 
              fileString.split(",")[1], 
              Integer.parseInt(fileString.split(",")[2]));
        // Last field is condition
        this.condition = fileString.split(",")[3];
    }
    
    // Getter for condition
    public String getCondition() { return condition; }
    
    // Implement abstract method to display patient info
    @Override
    public void displayInfo() {
        System.out.println("Patient ID: " + getId());
        System.out.println("Name: " + getName());
        System.out.println("Age: " + getAge());
        System.out.println("Condition: " + condition + "\n");
    }
    
    // Override file string format to include condition
    @Override
    public String toFileString() {
        // CSV format: id,name,age,condition
        return super.toFileString() + "," + condition;
    }
}

// Doctor class (medical staff)
class Doctor extends Person implements MedicalStaff {
    private String specialization;  // Medical specialty
    
    // Constructor for user input
    public Doctor(String id, String name, int age, String specialization) {
        super(id, name, age);
        this.specialization = specialization;
    }
    
    // Constructor for file loading
    public Doctor(String fileString) {
        super(fileString.split(",")[0], 
              fileString.split(",")[1], 
              Integer.parseInt(fileString.split(",")[2]));
        this.specialization = fileString.split(",")[3];
    }
    
    // Implement MedicalStaff interface method (polymorphism)
    @Override
    public void performDuty() {
        System.out.println(getName() + " is consulting patients...");
    }
    
    // Implement displayInfo method
    @Override
    public void displayInfo() {
        System.out.println("Doctor ID: " + getId());
        System.out.println("Name: Dr. " + getName());
        System.out.println("Specialization: " + specialization);
        System.out.println("Age: " + getAge() + "\n");
    }
    
    // File format override
    @Override
    public String toFileString() {
        return super.toFileString() + "," + specialization;
    }
}

// Nurse class (medical staff)
class Nurse extends Person implements MedicalStaff {
    private String department;  // Working department
    
    public Nurse(String id, String name, int age, String department) {
        super(id, name, age);
        this.department = department;
    }
    
    public Nurse(String fileString) {
        super(fileString.split(",")[0], 
              fileString.split(",")[1], 
              Integer.parseInt(fileString.split(",")[2]));
        this.department = fileString.split(",")[3];
    }
    
    // Interface implementation with unique behavior
    @Override
    public void performDuty() {
        System.out.println("Nurse " + getName() + " is assisting in " + department);
    }
    
    @Override
    public void displayInfo() {
        System.out.println("Nurse ID: " + getId());
        System.out.println("Name: " + getName());
        System.out.println("Department: " + department);
        System.out.println("Age: " + getAge() + "\n");
    }
    
    @Override
    public String toFileString() {
        return super.toFileString() + "," + department;
    }
}

// Class representing medical appointments
class Appointment {
    // Appointment properties
    private String appointmentId;
    private Patient patient;
    private Doctor doctor;
    private Date dateTime;  // Date and time of appointment
    private String purpose; // Reason for appointment
    
    // Static date formatter (shared across instances)
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    
    // Main constructor
    public Appointment(String appointmentId, Patient patient, Doctor doctor, String dateTimeStr, String purpose) 
            throws ParseException {
        this.appointmentId = appointmentId;
        this.patient = patient;
        this.doctor = doctor;
        // Parse string to Date object
        this.dateTime = dateFormat.parse(dateTimeStr);
        this.purpose = purpose;
    }
    
    // Constructor for loading from file
    public Appointment(String fileString, List<Patient> patients, List<Doctor> doctors) 
            throws ParseException {
        String[] parts = fileString.split(",");
        this.appointmentId = parts[0];
        
        // Find patient by ID in list
        this.patient = patients.stream()
            .filter(p -> p.getId().equals(parts[1]))
            .findFirst()
            .orElse(null);
        
        // Find doctor by ID in list
        this.doctor = doctors.stream()
            .filter(d -> d.getId().equals(parts[2]))
            .findFirst()
            .orElse(null);
        
        // Parse date string
        this.dateTime = dateFormat.parse(parts[3]);
        this.purpose = parts[4];
    }
    
    // Getters for properties
    public String getAppointmentId() { return appointmentId; }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
    public Date getDateTime() { return dateTime; }
    public String getPurpose() { return purpose; }
    
    // Display appointment details
    public void displayInfo() {
        System.out.println("Appointment ID: " + appointmentId);
        System.out.println("Date & Time: " + dateFormat.format(dateTime));
        System.out.println("Purpose: " + purpose);
        System.out.println("Patient: " + patient.getName() + " (ID: " + patient.getId() + ")");
        System.out.println("Doctor: Dr. " + doctor.getName() + " (ID: " + doctor.getId() + ")\n");
    }
    
    // Convert to CSV format for storage
    public String toFileString() {
        return appointmentId + "," + 
               patient.getId() + "," + 
               doctor.getId() + "," + 
               dateFormat.format(dateTime) + "," + 
               purpose;
    }
}

// Utility class for file operations
class FileHandler {
    // Generic method to save list of items to file
    public static <T> void saveToFile(List<T> items, String filename) throws FileOperationException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            for (T item : items) {
                // Polymorphic handling of different types
                if (item instanceof Patient) {
                    writer.println(((Patient) item).toFileString());
                } else if (item instanceof Doctor) {
                    writer.println(((Doctor) item).toFileString());
                } else if (item instanceof Nurse) {
                    writer.println(((Nurse) item).toFileString());
                } else if (item instanceof Appointment) {
                    writer.println(((Appointment) item).toFileString());
                }
            }
        } catch (IOException e) {
            // Wrap IO exception in custom exception
            throw new FileOperationException("Error saving to file: " + filename, e);
        }
    }
    
    // Load lines from file into string list
    public static List<String> loadFromFile(String filename) throws FileOperationException {
        List<String> lines = new ArrayList<>();
        File file = new File(filename);
        
        // Return empty list if file doesn't exist
        if (!file.exists()) {
            return lines;
        }
        
        try (Scanner scanner = new Scanner(file)) {
            // Read all lines
            while (scanner.hasNextLine()) {
                lines.add(scanner.nextLine());
            }
        } catch (FileNotFoundException e) {
            throw new FileOperationException("File not found: " + filename, e);
        }
        return lines;
    }
}

// Main hospital management system class
public class HospitalManagementSystem {
    // Collections to store hospital data
    private static List<Patient> patients = new ArrayList<>();
    private static List<Doctor> doctors = new ArrayList<>();
    private static List<Nurse> nurses = new ArrayList<>();
    private static List<Appointment> appointments = new ArrayList<>();
    
    // File names for persistence
    private static final String PATIENTS_FILE = "patients.txt";
    private static final String DOCTORS_FILE = "doctors.txt";
    private static final String NURSES_FILE = "nurses.txt";
    private static final String APPOINTMENTS_FILE = "appointments.txt";

    // Entry point of the application
    public static void main(String[] args) {
        System.out.println( "\n                WOLDIA  UNIVERSITY \n             INSTITUT OF TECHNOLOGY \n              SCHOOL OF COMPUTING  \n        DEPARTMENT OF SOFTWARE ENGINEERING \n           2nd YEAR SECOND  SEMISTER\n  Course Title:DATA STRUCTURE AND ALGORITHM(SEng2022)  \n        GROUP  ASSIGNMENT  \n          GROUP: 10  \n   \n       GROUP  MEMBERS         \n   No     NAME              IDNo    \n   1.Andebet Tesfa        160158   \n   2.Zelekew Belay        161374    \n   3.Yimen Anmaw          1601329 \n   4.Meaza Tesfaye        160839 \n   5.Mahilet Mengistu     160812 \n   6.Samrawit Setalem     161057 \n \n");
        // Load existing data from files
        loadInitialData();
        
        // Create scanner for user input
        Scanner scanner = new Scanner(System.in);
        int choice;
        
        // Main menu loop
        do {
            // Display menu options
            System.out.println("\nHospital Management System");
            System.out.println("1. Add Patient");
            System.out.println("2. Add Doctor");
            System.out.println("3. Add Nurse");
            System.out.println("4. View Patients");
            System.out.println("5. View Doctors");
            System.out.println("6. View Nurses");
            System.out.println("7. Perform Medical Duties");
            System.out.println("8. Schedule Appointment");
            System.out.println("9. View Appointments");
            System.out.println("10. Save Data");
            System.out.println("11. Exit");
            System.out.print("Select option: ");
            
            try {
                // Get user choice
                choice = scanner.nextInt();
                scanner.nextLine();  // Consume newline
                
                // Handle menu selection
                switch (choice) {
                    case 1:
                        addPatient(scanner);
                        break;
                    case 2:
                        addDoctor(scanner);
                        break;
                    case 3:
                        addNurse(scanner);
                        break;
                    case 4:
                        viewPatients();
                        break;
                    case 5:
                        viewDoctors();
                        break;
                    case 6:
                        viewNurses();
                        break;
                    case 7:
                        performDuties();
                        break;
                    case 8:
                        scheduleAppointment(scanner);
                        break;
                    case 9:
                        viewAppointments();
                        break;
                    case 10:
                        saveData();  // Manual save
                        break;
                    case 11:
                        saveData();  // Auto-save before exit
                        System.out.println("Exiting system...");
                        break;
                    default:
                        System.out.println("Invalid choice!");
                }
            } catch (InputMismatchException e) {
                // Handle invalid number input
                System.out.println("Invalid input! Please enter a number.");
                scanner.nextLine();  // Clear invalid input
                choice = 0;  // Reset choice
            } catch (Exception e) {
                // Catch-all for other exceptions
                System.out.println("Error: " + e.getMessage());
                choice = 0;
            }
        } while (choice != 11);  // Loop until exit
        
        scanner.close();  // Close resources
    }

    // Load data from files at startup
    private static void loadInitialData() {
        try {
            // Load patients from file
            List<String> patientLines = FileHandler.loadFromFile(PATIENTS_FILE);
            for (String line : patientLines) {
                patients.add(new Patient(line));
            }
            
            // Load doctors from file
            List<String> doctorLines = FileHandler.loadFromFile(DOCTORS_FILE);
            for (String line : doctorLines) {
                doctors.add(new Doctor(line));
            }
            
            // Load nurses from file
            List<String> nurseLines = FileHandler.loadFromFile(NURSES_FILE);
            for (String line : nurseLines) {
                nurses.add(new Nurse(line));
            }
            
            // Load appointments from file
            List<String> appointmentLines = FileHandler.loadFromFile(APPOINTMENTS_FILE);
            for (String line : appointmentLines) {
                try {
                    appointments.add(new Appointment(line, patients, doctors));
                } catch (ParseException e) {
                    System.out.println("Error parsing appointment date: " + e.getMessage());
                }
            }
            System.out.println("Data loaded successfully!");
        } catch (FileOperationException e) {
            System.out.println("Warning: " + e.getMessage());
        }
    }
    
    // Save all data to files
    private static void saveData() {
        try {
            FileHandler.saveToFile(patients, PATIENTS_FILE);
            FileHandler.saveToFile(doctors, DOCTORS_FILE);
            FileHandler.saveToFile(nurses, NURSES_FILE);
            FileHandler.saveToFile(appointments, APPOINTMENTS_FILE);
            System.out.println("Data saved successfully!");
        } catch (FileOperationException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    // Add a new patient
    private static void addPatient(Scanner scanner) {
        System.out.print("Enter Patient ID: ");
        String id = scanner.nextLine();
        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Age: ");
        int age = scanner.nextInt();
        scanner.nextLine();  // Consume newline
        System.out.print("Enter Condition: ");
        String condition = scanner.nextLine();
        
        // Create and add new patient
        patients.add(new Patient(id, name, age, condition));
        System.out.println("Patient added successfully!");
    }

    // Add a new doctor
    private static void addDoctor(Scanner scanner) {
        System.out.print("Enter Doctor ID: ");
        String id = scanner.nextLine();
        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Age: ");
        int age = scanner.nextInt();
        scanner.nextLine();  // Consume newline
        System.out.print("Enter Specialization: ");
        String specialization = scanner.nextLine();
        
        doctors.add(new Doctor(id, name, age, specialization));
        System.out.println("Doctor added successfully!");
    }

    // Add a new nurse
    private static void addNurse(Scanner scanner) {
        System.out.print("Enter Nurse ID: ");
        String id = scanner.nextLine();
        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Age: ");
        int age = scanner.nextInt();
        scanner.nextLine();  // Consume newline
        System.out.print("Enter Department: ");
        String department = scanner.nextLine();
        
        nurses.add(new Nurse(id, name, age, department));
        System.out.println("Nurse added successfully!");
    }

    // Display all patients
    private static void viewPatients() {
        System.out.println("\n--- PATIENT LIST (" + patients.size() + ") ---");
        for (Patient patient : patients) {
            patient.displayInfo();  // Polymorphic call
        }
    }

    // Display all doctors
    private static void viewDoctors() {
        System.out.println("\n--- DOCTOR LIST (" + doctors.size() + ") ---");
        for (Doctor doctor : doctors) {
            doctor.displayInfo();
        }
    }

    // Display all nurses
    private static void viewNurses() {
        System.out.println("\n--- NURSE LIST (" + nurses.size() + ") ---");
        for (Nurse nurse : nurses) {
            nurse.displayInfo();
        }
    }

    // Simulate medical duties
    private static void performDuties() {
        System.out.println("\n--- MEDICAL STAFF DUTIES ---");
        // Polymorphism: Different behavior for each staff type
        for (Doctor doctor : doctors) {
            doctor.performDuty();  // Doctor's implementation
        }
        for (Nurse nurse : nurses) {
            nurse.performDuty();  // Nurse's implementation
        }
    }
    
    // Schedule a new appointment
    private static void scheduleAppointment(Scanner scanner) {
        // Check preconditions
        if (patients.isEmpty() || doctors.isEmpty()) {
            System.out.println("Cannot schedule appointment. Patients or doctors list is empty.");
            return;
        }
        
        try {
            // Get appointment details
            System.out.print("Enter Appointment ID: ");
            String id = scanner.nextLine();
            
            // Select patient
            System.out.println("\nAvailable Patients:");
            viewPatients();
            System.out.print("Enter Patient ID: ");
            String patientId = scanner.nextLine();
            // Find patient by ID
            Patient patient = patients.stream()
                .filter(p -> p.getId().equals(patientId))
                .findFirst()
                .orElse(null);
            
            if (patient == null) {
                System.out.println("Patient not found!");
                return;
            }
            
            // Select doctor
            System.out.println("\nAvailable Doctors:");
            viewDoctors();
            System.out.print("Enter Doctor ID: ");
            String doctorId = scanner.nextLine();
            Doctor doctor = doctors.stream()
                .filter(d -> d.getId().equals(doctorId))
                .findFirst()
                .orElse(null);
            
            if (doctor == null) {
                System.out.println("Doctor not found!");
                return;
            }
            
            // Get appointment time
            System.out.print("Enter Date & Time (dd/MM/yyyy HH:mm): ");
            String dateTime = scanner.nextLine();
            
            // Check for scheduling conflicts
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            Date newApptDate = sdf.parse(dateTime);
            
            for (Appointment appt : appointments) {
                // Check if same doctor has appointment within 30 minutes
                if (appt.getDoctor().getId().equals(doctorId) && 
                    Math.abs(appt.getDateTime().getTime() - newApptDate.getTime()) < 30 * 60 * 1000) {
                    throw new AppointmentConflictException("Doctor has another appointment at: " + 
                        sdf.format(appt.getDateTime()));
                }
            }
            
            // Get appointment purpose
            System.out.print("Enter Purpose: ");
            String purpose = scanner.nextLine();
            
            // Create and add new appointment
            appointments.add(new Appointment(id, patient, doctor, dateTime, purpose));
            System.out.println("Appointment scheduled successfully!");
        } catch (ParseException e) {
            // Handle date format errors
            System.out.println("Invalid date format! Use dd/MM/yyyy HH:mm");
        } catch (AppointmentConflictException e) {
            // Handle scheduling conflicts
            System.out.println("Appointment conflict: " + e.getMessage());
        }
    }
    
    // Display all appointments
    private static void viewAppointments() {
        System.out.println("\n--- APPOINTMENT LIST (" + appointments.size() + ") ---");
        for (Appointment appointment : appointments) {
            appointment.displayInfo();
        }
    }
}