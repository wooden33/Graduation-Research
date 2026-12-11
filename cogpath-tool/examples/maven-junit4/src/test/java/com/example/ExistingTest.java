package com.example;
import org.junit.Test;
import static org.junit.Assert.*;
public class ExistingTest {
    @Test
    public void keepsExistingBehavior() { assertEquals(2, Calculator.abs(2)); }
}
