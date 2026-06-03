package model;

public class Grade {
    private int id;
    private int value;
    private String personName;
    private String disciplineName;
    

    // Constructor with discipline name
    public Grade(int id, int value, String personName, String disciplineName) {
        this.id = id;
        this.value = value;
        this.personName = personName;
        this.disciplineName = disciplineName;
    }

    // Constructor without discipline (backwards compatibility)
    public Grade(int id, int value, String personName) {
        this(id, value, personName, "N/A");
    }

    public int getId() {
        return id;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public String getPersonName() {
        return personName;
    }

    public String getDisciplineName() {
        return disciplineName;
    }

    public void setDisciplineName(String disciplineName) {
        this.disciplineName = disciplineName;
    }

    @Override
    public String toString() {
        return "Grade{person=" + personName + ", discipline=" + disciplineName + 
               ", value=" + value + "}";
    }
}
