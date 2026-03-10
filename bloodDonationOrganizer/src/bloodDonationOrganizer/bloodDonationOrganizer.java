package bloodDonationOrganizer;

import java.io.File;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.*;
import java.awt.FlowLayout;
import java.awt.event.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javax.swing.*;

// Abstract class person
abstract class Person {

    protected String name;
    protected int age;
    protected String phone;

    public Person() {
        /* No-arg constructor*/
    }

    public Person(String name, int age, String phone) {
        this.name = name;
        this.age = age;
        this.phone = phone;
    }

    // an abstract method
    abstract void displayInfo();

    // setter and getter
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}

// class donor 
class Donor extends Person {

    private String bloodType;
    private checkingTest checkingTest;

    public Donor() {
    } // No-arg constructor

    public Donor(String name, int age, String phone, String bloodType, checkingTest checkingTest) {
        super(name, age, phone);
        this.bloodType = bloodType;
        this.checkingTest = checkingTest;
    }

    @Override
    public void displayInfo() {
        System.out.printf("Donor: %s | Age: %d | Blood: %s | Test Status: %s%n",
                name, age, bloodType, checkingTest.getStatus());
    }

    public String getBloodType() {
        return bloodType;
    }

    public void setBloodType(String bloodType) {
        this.bloodType = bloodType;
    }

    public checkingTest getcheckingTest() {
        return checkingTest;
    }

    public void setcheckingTest(checkingTest checkingTest) {
        this.checkingTest = checkingTest;
    }
}

// checking test class
class checkingTest extends JFrame implements ActionListener {

    private JButton button;
    private boolean testPassed;
    private File testFile;

    public checkingTest() {
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.setLayout(new FlowLayout());

        button = new JButton("Select Test File");
        button.addActionListener(this);

        this.add(button);
        this.pack();
        this.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == button) {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setCurrentDirectory(new File("."));
            //to ceck if the file exists
            try {
                int response = fileChooser.showOpenDialog(null);
                if (response == JFileChooser.APPROVE_OPTION) {
                    testFile = new File(fileChooser.getSelectedFile().getAbsolutePath());
                    testPassed = true;
                    this.dispose();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error reading file: " + ex.getMessage());
            }
        }
    }

    public boolean isPassed() {
        return testPassed;
    }

    public String getStatus() {
        return testPassed ? "Passed (File: " + testFile.getName() + ")" : "Not Passed";
    }

    public File getTestFile() {
        return testFile;
    }
}
// scheduling Interface 

interface Schedule {

    void addAppointment(String date, String time);

    void removeAppointment(String date, String time);

    List<String> getAppointments();
}

// Appointment class
class Appointment implements Schedule {

    private String hospitalName;
    private Map<String, List<String>> appointments = new HashMap<>();

    public Appointment() {
    } // No-arg constructor

    public Appointment(String name) {
        this.hospitalName = name;
    }

    @Override
    public void addAppointment(String date, String time) {
        appointments.computeIfAbsent(date, k -> new ArrayList<>()).add(time);
    }

    @Override
    public void removeAppointment(String date, String time) {
        if (appointments.containsKey(date)) {
            appointments.get(date).remove(time);
        }
    }

    @Override
    public List<String> getAppointments() {
        List<String> allSlots = new ArrayList<>();
        appointments.forEach((date, times)
                -> times.forEach(time -> allSlots.add(date + " - " + time))
        );
        return allSlots;
    }

    // Accessors and mutators
    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String name) {
        this.hospitalName = name;
    }
}

// java fx implementation
public class bloodDonationOrganizer extends Application {

    private static final String DATA_FILE = "appointments.txt";

    @Override
    public void start(Stage primaryStage) {
        VBox v = new VBox(20);
        v.setPadding(new Insets(20));
        v.setStyle("-fx-background-color: #f5f5f5;");
        //place it in src folder and load it as a resource:
        Image logo = new Image(getClass().getResourceAsStream("/logo.png"));

        ImageView logoview = new ImageView(logo);
        logoview.setPreserveRatio(true);
        logoview.setFitWidth(150);

        // 1. Donor Registration Form
        GridPane rForm = new GridPane();
        rForm.setHgap(10);
        rForm.setVgap(10);
        rForm.setPadding(new Insets(15));
        rForm.setStyle("-fx-background-color: white; -fx-border-color: #ddd;");
        // Registration form fields
        TextField name = new TextField();
        TextField age = new TextField();
        TextField phoneNum = new TextField();
        ComboBox<String> bloodTypeCombo = new ComboBox<>();
        bloodTypeCombo.getItems().addAll("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
        Button testButton = new Button("Upload Test Results");

        // Add fields to form
        rForm.addRow(0, new Label("Name:"), name);
        rForm.addRow(1, new Label("Age:"), age);
        rForm.addRow(2, new Label("Phone:"), phoneNum);
        rForm.addRow(3, new Label("Blood Type:"), bloodTypeCombo);
        rForm.addRow(4, new Label("Eligibility Test:"), testButton);

        // 2. Appointment Booking
        VBox vAppointment = new VBox(10);
        vAppointment.setPadding(new Insets(15));
        vAppointment.setStyle("-fx-background-color: white; -fx-border-color: #ddd;");

        ComboBox<String> hospitalCombo = new ComboBox<>();
        hospitalCombo.getItems().addAll("King Fahad hospital Medinah", "Central Blood Bank in Medinah");

        DatePicker datePicker = new DatePicker();
        ComboBox<String> timeCombo = new ComboBox<>();
        timeCombo.getItems().addAll("9:00 AM", "10:00 AM", "1:00 PM");

        Button bookButton = new Button("Book Appointment");
        bookButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white;");

        vAppointment.getChildren().addAll(
                new Label("Select Hospital:"), hospitalCombo,
                new Label("Select Date:"), datePicker,
                new Label("Select Time:"), timeCombo,
                bookButton
        );

        // Store the test result
        checkingTest[] currentTest = new checkingTest[1];

        // Button actions
        testButton.setOnAction(e -> {
            currentTest[0] = new checkingTest();
        });

        // Create confirmation stage
        Stage confirmationStage = new Stage();
        confirmationStage.setTitle("Appointment Confirmation");

        bookButton.setOnAction(e -> {
            // Validate inputs
            if (name.getText().isEmpty() || age.getText().isEmpty()
                    || phoneNum.getText().isEmpty() || bloodTypeCombo.getValue() == null
                    || hospitalCombo.getValue() == null || datePicker.getValue() == null
                    || timeCombo.getValue() == null) {
                showAlert("Error", "Missing Information", "Please fill all fields before booking.");
                return;
            }

            // Save to file (NEW CODE)
            try (FileWriter fw = new FileWriter(DATA_FILE, true);
                    BufferedWriter bw = new BufferedWriter(fw);
                    PrintWriter out = new PrintWriter(bw)) {

                out.print(name.getText() + ",");
                out.print(age.getText() + ",");
                out.print(phoneNum.getText() + ",");
                out.print(bloodTypeCombo.getValue() + ",");
                out.print(hospitalCombo.getValue() + ",");
                out.print(datePicker.getValue() + ",");
                out.print(timeCombo.getValue() + ",");
                out.print(currentTest[0] != null && currentTest[0].isPassed() ? "Passed" : "Failed");
                out.println();
            } catch (IOException ex) {
                showAlert("Error", "File Save Failed", "Could not save appointment.");
                return;
            }

            // Create confirmation page
            VBox confirmationRoot = new VBox(15);
            confirmationRoot.setPadding(new Insets(25));
            confirmationRoot.setStyle("-fx-background-color: #f8f9fa;");

            // Title
            Label title = new Label("APPOINTMENT CONFIRMED");
            title.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: #dc3545;");

            // Donor Information Section
            Label donorHeader = new Label("DONOR INFORMATION");
            donorHeader.setStyle("-fx-font-weight: bold;");

            GridPane donorInfo = new GridPane();
            donorInfo.setHgap(10);
            donorInfo.setVgap(5);
            donorInfo.addRow(0, new Label("Name:"), new Label(name.getText()));
            donorInfo.addRow(1, new Label("Age:"), new Label(age.getText()));
            donorInfo.addRow(2, new Label("Phone:"), new Label(phoneNum.getText()));
            donorInfo.addRow(3, new Label("Blood Type:"), new Label(bloodTypeCombo.getValue()));

            String testStatus = (currentTest[0] != null && currentTest[0].isPassed())
                    ? "Passed (File: " + currentTest[0].getTestFile().getName() + ")" : "Not Passed";
            donorInfo.addRow(4, new Label("Test Status:"), new Label(testStatus));

            // Appointment Information Section
            Label appointmentHeader = new Label("APPOINTMENT DETAILS");
            appointmentHeader.setStyle("-fx-font-weight: bold;");

            GridPane appointmentInfo = new GridPane();
            appointmentInfo.setHgap(10);
            appointmentInfo.setVgap(5);
            appointmentInfo.addRow(0, new Label("Hospital:"), new Label(hospitalCombo.getValue()));
            appointmentInfo.addRow(1, new Label("Date:"), new Label(datePicker.getValue().toString()));
            appointmentInfo.addRow(2, new Label("Time:"), new Label(timeCombo.getValue()));

            // Close button
            Button closeButton = new Button("Close");
            closeButton.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white;");
            closeButton.setOnAction(event -> confirmationStage.close());

            // Add save confirmation message
            Label saveLabel = new Label("Appointment saved to " + DATA_FILE);
            saveLabel.setStyle("-fx-text-fill: green;");

            // Add all components to confirmation vbox
            confirmationRoot.getChildren().addAll(
                    title, new Separator(),
                    donorHeader, donorInfo, new Separator(),
                    appointmentHeader, appointmentInfo, new Separator(),
                    saveLabel, closeButton
            );

            // Set scene and show 
            Scene confirmationScene = new Scene(confirmationRoot, 400, 500);
            confirmationStage.setScene(confirmationScene);
            confirmationStage.show();
        });

        // Assemble main UI
        v.getChildren().addAll(
                logoview,
                new Label("Blood Donation Registration"),
                rForm,
                new Separator(),
                new Label("Book Appointment"),
                vAppointment
        );

        // Show main window
        Scene scene = new Scene(v, 1000, 950);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Blood Donation System");
        primaryStage.show();
    }

    void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }

}
