package cst8288.group1.ckc.presentation;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;


class AppServicesTest {

    @Test
    void allPublicFieldsAreInitialized() {
        assertAll("AppServices public fields",
                Arrays.stream(AppServices.class.getFields())
                        .map(field -> () -> assertNotNull(field.get(null), field.getName())));
    }

    @Test
    void shouldExposeAllModuleServices() {
        Field[] fields = AppServices.class.getFields();
        assertTrue(fields.length >= 6, "AppServices should expose all module services");
    }
}
