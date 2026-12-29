package bankapp;

import java.util.Arrays;
import java.util.Optional;

public enum MenuOption {
    CREATE_BANK("1", "Create bank"),
    LIST_BANKS("2", "List banks"),
    CREATE_ACCOUNT("3", "Create account"),
    LIST_ACCOUNTS("4", "List accounts"),
    UPDATE_BANK("5", "Update bank"),
    DELETE_BANK("6", "Delete bank"),
    UPDATE_ACCOUNT("7", "Update account"),
    DELETE_ACCOUNT("8", "Delete account"),
    TRANSFER_MONEY("9", "Transfer money between accounts"),
    EXIT("0", "Exit");

    private final String code;
    private final String label;

    MenuOption(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static Optional<MenuOption> fromCode(String code) {
        return Arrays.stream(values())
                .filter(option -> option.code.equals(code))
                .findFirst();
    }
}