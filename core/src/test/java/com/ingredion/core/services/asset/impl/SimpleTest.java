package com.ingredion.core.services.asset.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
public class SimpleTest {
    
    private static final Logger LOG = LoggerFactory.getLogger(SimpleTest.class);
    
    @Test
    public void testSimple() {
        LOG.info("Running simple test to verify test execution");
        assertTrue(true, "Simple test should pass");
    }
}
