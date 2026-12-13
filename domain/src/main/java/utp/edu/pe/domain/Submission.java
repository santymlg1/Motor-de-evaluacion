package utp.edu.pe.domain;

import java.util.Objects;

public final class Submission {
    private final String id;
    private final String studentCode;
    private final String sourceCode;

    public Submission(String id, String studentCode, String sourceCode) {
        this.id = Objects.requireNonNull(id, "id no puede ser nulo");
        this.studentCode = Objects.requireNonNull(studentCode, "studentCode no puede ser nulo");
        this.sourceCode = Objects.requireNonNullElse(sourceCode, "");
    }

    public String getId() {
        return id;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public int length() {
        return sourceCode.length();
    }
}
