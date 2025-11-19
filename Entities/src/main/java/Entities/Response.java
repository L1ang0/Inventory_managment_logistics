package Entities;

public enum Response {

    SUCCESSFULLY,
    ERROR,
    NOT_FOUND,
    UNKNOWN_COMMAND;
    public boolean isSuccessful() {
        return this == SUCCESSFULLY;
    }
}

