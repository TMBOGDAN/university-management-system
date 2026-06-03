package model;

public enum Role {
    STUDENT(1, "Student"),
    TEACHER(2, "Teacher"),
    ADMIN(3, "Admin");

    private final int dbId;
    private final String dbName;

    Role(int dbId, String dbName) {
        this.dbId = dbId;
        this.dbName = dbName;
    }

    public int getDbId() {
        return dbId;
    }

    public String getDbName() {
        return dbName;
    }

    public static Role fromDbId(int dbId) {
        for (Role role : values()) {
            if (role.dbId == dbId) {
                return role;
            }
        }

        throw new IllegalArgumentException("Unknown role id: " + dbId);
    }
}
