package model;

import java.util.ArrayList;
import java.util.List;

public class Faculty {
    private int facultyId;
    private String name;
    private List<Discipline> disciplines;

    public Faculty(int facultyId, String name) {
        this.facultyId = facultyId;
        this.name = name;
        this.disciplines = new ArrayList<>();
    }

    public Faculty(String name) {
        this.facultyId = 0;
        this.name = name;
        this.disciplines = new ArrayList<>();
    }

    public int getFacultyId() {
        return facultyId;
    }

    public void setFacultyId(int facultyId) {
        this.facultyId = facultyId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public List<Discipline> getDisciplines() {
        return disciplines;
    }

    public void addDiscipline(Discipline discipline) {
        this.disciplines.add(discipline);
    }

    public void removeDiscipline(Discipline discipline) {
        this.disciplines.remove(discipline);
    }

    @Override
    public String toString() {
        return "Faculty{" +
                "id=" + facultyId +
                ", name='" + name + '\'' +
                ", disciplines=" + disciplines.size() +
                '}';
    }
}
