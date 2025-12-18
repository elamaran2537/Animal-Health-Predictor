import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import javax.swing.*;

/* =========================
   MAIN CLASS
   ========================= */
public class AnimalHealthPredictor extends JFrame implements ActionListener {

    private JTextField animalIdField, animalNameField, weightField, temperatureField;
    private JComboBox<String> animalTypeCombo, ageCombo, behaviorCombo;
    private JButton nextButton, predictButton, resetButton;
    private JTextArea resultArea;
    private JLabel statusLabel;
    private JList<String> historyList;
    private java.util.List<String> predictions;

    public AnimalHealthPredictor() {

        setTitle("Animal Health Predictor");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        predictions = FileHandler.loadPredictions();

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Animal Details", createAnimalPanel());
        tabs.add("Health Assessment", createHealthPanel());
        tabs.add("History", createHistoryPanel());

        add(tabs, BorderLayout.CENTER);

        statusLabel = new JLabel("Enter animal details");
        add(statusLabel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JPanel createAnimalPanel() {
        JPanel p = new JPanel(new GridLayout(6, 2, 5, 5));

        animalIdField = new JTextField();
        animalNameField = new JTextField();
        weightField = new JTextField();

        animalTypeCombo = new JComboBox<>(new String[]{
                "Goat", "Sheep", "Cow", "Horse", "Pig", "Lion", "Lioness"
        });
        ageCombo = new JComboBox<>(new String[]{"Young", "Adult", "Old"});

        nextButton = new JButton("Next");
        nextButton.addActionListener(this);

        p.add(new JLabel("Animal ID:"));
        p.add(animalIdField);
        p.add(new JLabel("Animal Type:"));
        p.add(animalTypeCombo);
        p.add(new JLabel("Animal Name:"));
        p.add(animalNameField);
        p.add(new JLabel("Age:"));
        p.add(ageCombo);
        p.add(new JLabel("Weight (kg):"));
        p.add(weightField);
        p.add(nextButton);

        return p;
    }

    private JPanel createHealthPanel() {
        JPanel p = new JPanel(new BorderLayout());

        JPanel top = new JPanel(new GridLayout(3, 2, 5, 5));

        temperatureField = new JTextField();
        behaviorCombo = new JComboBox<>(new String[]{
                "Good", "Bad", "Tired", "Active", "Lethargic"
        });

        predictButton = new JButton("Predict");
        predictButton.addActionListener(this);

        resetButton = new JButton("Reset");
        resetButton.addActionListener(this);

        top.add(new JLabel("Temperature (°C):"));
        top.add(temperatureField);
        top.add(new JLabel("Behavior:"));
        top.add(behaviorCombo);
        top.add(predictButton);
        top.add(resetButton);

        resultArea = new JTextArea(6, 30);
        resultArea.setEditable(false);

        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(resultArea), BorderLayout.CENTER);

        return p;
    }

    private JPanel createHistoryPanel() {
        JPanel p = new JPanel(new BorderLayout());
        historyList = new JList<>(predictions.toArray(new String[0]));
        p.add(new JScrollPane(historyList), BorderLayout.CENTER);
        return p;
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == nextButton) {
            statusLabel.setText("Enter health parameters");
        }

        if (e.getSource() == predictButton) {
            try {
                int id = Integer.parseInt(animalIdField.getText());
                String name = animalNameField.getText();
                String type = (String) animalTypeCombo.getSelectedItem();
                String age = (String) ageCombo.getSelectedItem();
                double weight = Double.parseDouble(weightField.getText());
                double temp = Double.parseDouble(temperatureField.getText());
                String behavior = (String) behaviorCombo.getSelectedItem();

                Animal animal = new Animal(id, name, type, age, weight);

                String result = HealthPredictor.predictHealth(
                        type, age, weight, temp, behavior
                );

                Prediction prediction = new Prediction(animal, temp, behavior, result);
                FileHandler.savePrediction(prediction);

                resultArea.setText(result);
                statusLabel.setText("Prediction saved successfully");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input");
            }
        }

        if (e.getSource() == resetButton) {
            animalIdField.setText("");
            animalNameField.setText("");
            weightField.setText("");
            temperatureField.setText("");
            resultArea.setText("");
            statusLabel.setText("Reset completed");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AnimalHealthPredictor::new);
    }
}

/* =========================
   ANIMAL CLASS
   ========================= */
class Animal {

    private int id;
    private String name;
    private String type;
    private String age;
    private double weight;

    public Animal(int id, String name, String type, String age, double weight) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.age = age;
        this.weight = weight;
    }

    @Override
    public String toString() {
        return "ID: " + id +
               ", Name: " + name +
               ", Type: " + type +
               ", Age: " + age +
               ", Weight: " + weight;
    }
}

/* =========================
   PREDICTION CLASS
   ========================= */
class Prediction {

    private Animal animal;
    private double temperature;
    private String behavior;
    private String result;

    public Prediction(Animal animal, double temperature,
                      String behavior, String result) {
        this.animal = animal;
        this.temperature = temperature;
        this.behavior = behavior;
        this.result = result;
    }

    @Override
    public String toString() {
        return animal.toString() +
               ", Temperature: " + temperature +
               ", Behavior: " + behavior +
               ", Result: " + result;
    }
}

/* =========================
   HEALTH PREDICTOR CLASS
   ========================= */
class HealthPredictor {

    public static String predictHealth(String type, String age,
                                       double weight, double temperature,
                                       String behavior) {

        if (temperature > 40 || behavior.equalsIgnoreCase("Lethargic")) {
            return "High Risk: Immediate veterinary attention required";
        } else if (temperature >= 38 && temperature <= 40 &&
                   behavior.equalsIgnoreCase("Tired")) {
            return "Medium Risk: Monitor animal health closely";
        } else {
            return "Low Risk: Animal is healthy";
        }
    }
}

/* =========================
   FILE HANDLER CLASS
   ========================= */
class FileHandler {

    private static final String FILE_NAME = "predictions.txt";

    public static void savePrediction(Prediction p) {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME, true))) {
            out.println(p.toString());
        } catch (IOException e) {
            System.out.println("Error saving file");
        }
    }

    public static java.util.List<String> loadPredictions() {
        java.util.List<String> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                list.add(line);
            }
        } catch (IOException e) {
            // file may not exist initially
        }
        return list;
    }
}
