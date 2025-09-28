package com.spring.projects.MyToDoListApp.controllers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.internal.verification.VerificationModeFactory.times;

@ExtendWith(MockitoExtension.class)
public class HealthControllerTest {

    @Mock
    private HealthController healthController;

    @Test
    public void testCheckHealh(){
        when(healthController.checkHealh()).thenReturn("OK");
        String res = healthController.checkHealh();
        assertEquals("OK", res);
    }

    @Test
    public void testCheckHealhNegative(){
        when(healthController.checkHealh()).thenReturn(null);
        String res = healthController.checkHealh();
        assertEquals(null, res);
        //verify(healthController, times(1)).checkHealh();
        //assertThrows(NullPointerException.class, () -> healthController.checkHealh());
    }
}