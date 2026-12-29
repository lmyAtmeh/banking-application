package bankapp;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuOptionTest {

    @Test
    void fromCode_returnsMatchingOptionForValidCode() {
        Optional<MenuOption> result = MenuOption.fromCode("1");

        assertTrue(result.isPresent());
        assertEquals(MenuOption.CREATE_BANK, result.get());
    }

    @Test
    void fromCode_returnsExitOptionForZero() {
        Optional<MenuOption> result = MenuOption.fromCode("0");

        assertTrue(result.isPresent());
        assertEquals(MenuOption.EXIT, result.get());
    }

    @Test
    void fromCode_returnsEmptyForInvalidCode() {
        Optional<MenuOption> result = MenuOption.fromCode("99");

        assertEquals(Optional.empty(), result);
    }

    @Test
    void getCode_andGetLabel_returnCorrectValues() {
        assertEquals("3", MenuOption.CREATE_ACCOUNT.getCode());
        assertEquals("Create account", MenuOption.CREATE_ACCOUNT.getLabel());
    }
}