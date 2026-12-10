
package service;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

import model.Member;
import model.Trainer;

public class FileHandler {

    private static final String MEMBER_FILE = "data/members.txt";
    private static final String TRAINER_FILE = "data/trainers.txt";

    // Save Members
    public static void saveMembers(List<Member> members) {

        try {
            new File("data").mkdirs();

            BufferedWriter writer = new BufferedWriter(
                    new FileWriter(MEMBER_FILE));

            for (Member m : members) {

                writer.write(
                    m.getId() + "|" +
                    m.getName() + "|" +
                    m.getAge() + "|" +
                    m.getPhone() + "|" +
                    m.getMembershipType() + "|" +
                    m.getJoinDate() + "|" +
                    m.getFee()
                );

                writer.newLine();
            }

            writer.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Load Members
    public static List<Member> loadMembers() {

        List<Member> members = new ArrayList<>();

        File file = new File(MEMBER_FILE);

        if (!file.exists()) {
            return members;
        }

        try (BufferedReader reader =
                new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length == 7) {

                    Member member = new Member(
                        data[0],
                        data[1],
                        Integer.parseInt(data[2]),
                        data[3],
                        data[4],
                        data[5],
                        Double.parseDouble(data[6])
                    );

                    members.add(member);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return members;
    }

    // Save Trainers
    public static void saveTrainers(List<Trainer> trainers) {

        try {
            new File("data").mkdirs();

            BufferedWriter writer = new BufferedWriter(
                    new FileWriter(TRAINER_FILE));

            for (Trainer t : trainers) {

                writer.write(
                    t.getId() + "|" +
                    t.getName() + "|" +
                    t.getAge() + "|" +
                    t.getPhone() + "|" +
                    t.getSpecialization() + "|" +
                    t.getSalary()
                );

                writer.newLine();
            }

            writer.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Load Trainers
    public static List<Trainer> loadTrainers() {

        List<Trainer> trainers = new ArrayList<>();

        File file = new File(TRAINER_FILE);

        if (!file.exists()) {
            return trainers;
        }

        try (BufferedReader reader =
                new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length == 6) {

                    Trainer trainer = new Trainer(
                        data[0],
                        data[1],
                        Integer.parseInt(data[2]),
                        data[3],
                        data[4],
                        Double.parseDouble(data[5])
                    );

                    trainers.add(trainer);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return trainers;
    }
}
