package utils;

import java.io.*;
import java.util.*;

public class FileHandler {
    private static final String FILE_NAME = "bank_data.txt";

    public static void saveActivity(String log) {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME, true))) {
            out.println(log);
        } catch (IOException e) {
            System.err.println("File Error: " + e.getMessage());
        }
    }

    public static List<String> loadAllActivities() {
        List<String> activities = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) return activities;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                activities.add(line);
            }
        } catch (IOException e) {
            System.err.println("Load Error: " + e.getMessage());
        }
        return activities;
    }
}