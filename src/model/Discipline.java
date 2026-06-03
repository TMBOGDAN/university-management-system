package model;

public class Discipline {
    private int disciplineId;
    private String name; 
    private int credits;
    private Teacher responsible;

    public Discipline(int disciplineId, String name, int credits) {
        this.disciplineId = disciplineId;
        this.name = name;
        
        this.credits = credits;
        this.responsible = null;
    }

    public Discipline(String name, int credits) {
        this.disciplineId = 0;
        this.name = name;
       
        this.credits = credits;
        this.responsible = null;
    }

    public int getDisciplineId() {
        return disciplineId;
    }

    public void setDisciplineId(int disciplineId) {
        this.disciplineId = disciplineId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public Teacher getResponsible() {
        return responsible;
    }

    public void setResponsible(Teacher responsible) {
        this.responsible = responsible;
    }

    @Override
    public String toString() {
        return "Discipline{" +
                "id=" + disciplineId +
                ", name='" + name + '\'' +
                ", credits=" + credits +
                ", responsible=" + (responsible != null ? responsible.getName() : "Unassigned") +
                '}';
    }
}
