package model;

public class Grade {
    private int id;
    private int value;
    private String personName;
    private String disciplineName;
    private String description;

    // Constructor with discipline name
    public Grade(int id, int value, String personName, String disciplineName, String description) {
        this.id = id;
        this.value = value;
        this.personName = personName;
        this.disciplineName = disciplineName;
        this.description = description;
    }

    // Constructor without discipline (backwards compatibility)
    public Grade(int id, int value, String personName, String description) {
        this(id, value, personName, "N/A", description);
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

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return "Grade{person=" + personName + ", discipline=" + disciplineName + 
               ", value=" + value + ", description=" + description + "}";
    }
}
