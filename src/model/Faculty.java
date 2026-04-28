package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Faculty {
    private int facultyId;
    private String name;
    private String description;
    private List<Discipline> disciplines;

    public Faculty(int facultyId, String name, String description) {
        this.facultyId = facultyId;
        this.name = name;
        this.description = description;
        this.disciplines = new ArrayList<>();
    }

    public Faculty(String name, String description) {
        this.facultyId = 0;
        this.name = name;
        this.description = description;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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
                ", description='" + description + '\'' +
                ", disciplines=" + disciplines.size() +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Faculty faculty = (Faculty) obj;
        return facultyId == faculty.facultyId && name.equals(faculty.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(facultyId, name);
    }
}
