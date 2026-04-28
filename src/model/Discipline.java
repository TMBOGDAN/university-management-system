package model;

public class Discipline {
    private int disciplineId;
    private String name;
    private String code;
    private int credits;
    private Teacher responsible;

    public Discipline(int disciplineId, String name, String code, int credits) {
        this.disciplineId = disciplineId;
        this.name = name;
        this.code = code;
        this.credits = credits;
        this.responsible = null;
    }

    public Discipline(String name, String code, int credits) {
        this.disciplineId = 0;
        this.name = name;
        this.code = code;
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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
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
                ", code='" + code + '\'' +
                ", credits=" + credits +
                ", responsible=" + (responsible != null ? responsible.getName() : "Unassigned") +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Discipline discipline = (Discipline) obj;
        return disciplineId == discipline.disciplineId && code.equals(discipline.code);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(disciplineId, code);
    }
}
