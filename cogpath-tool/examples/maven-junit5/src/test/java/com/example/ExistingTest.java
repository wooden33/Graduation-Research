package com.example;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
public class ExistingTest {
    @Test
    public void keepsExistingBehavior() { assertEquals(2, Calculator.abs(2)); }
}
