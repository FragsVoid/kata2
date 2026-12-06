package software.ulpgc.model;

public enum Gender {
    Male, Female, Unknown;

    public static Gender getGender(String text) {
        return text.isBlank() ? Unknown : valueOf(text.trim());
    }
}
