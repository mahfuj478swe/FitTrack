
package service;

import java.util.ArrayList;
import java.util.List;

import model.Member;
import model.Trainer;
import model.Person;

public class GymService {
	

    private List<Member> members;
    private List<Trainer> trainers;

    public GymService() {
        members = new ArrayList<>();
        trainers = new ArrayList<>();
    }

    // Add Member
    public void addMember(Member member) {
        members.add(member);
    }

    // Add Trainer
    public void addTrainer(Trainer trainer) {
        trainers.add(trainer);
    }

    // Get All Members
    public List<Member> getMembers() {
        return members;
    }

    // Get All Trainers
    public List<Trainer> getTrainers() {
        return trainers;
    }

    // Search Member
    public Member searchMember(String id) {

        for (Member member : members) {
            if (member.getId().equalsIgnoreCase(id)) {
                return member;
            }
        }

        return null;
    }

    // Delete Member
    public boolean deleteMember(String id) {

        Member member = searchMember(id);

        if (member != null) {
            members.remove(member);
            return true;
        }

        return false;
    }

    // Polymorphism
    public void displayAllPersons() {

        for (Person person : members) {
            person.displayInfo();
        }

        for (Person person : trainers) {
            person.displayInfo();
        }
    }
}
