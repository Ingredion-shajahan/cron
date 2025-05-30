package com.ingredion.core.services.taxonomy.services.interceptors;

import org.junit.jupiter.api.Test;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class SimpleTest {
    
    @Test
    public void testSharepointHeaderInterceptor() {
        try (FileWriter fileWriter = new FileWriter("simple_test_output.txt");
             PrintWriter printWriter = new PrintWriter(fileWriter)) {
            
            printWriter.println("Starting test...");
            
            try {
                SharepointHeaderInterceptorTest test = new SharepointHeaderInterceptorTest();
                test.setUp();
                test.testProcess_AddsHeader();
                printWriter.println("Test passed successfully!");
                System.out.println("Test passed successfully!");
            } catch (Exception e) {
                printWriter.println("Test failed with exception: " + e.getMessage());
                e.printStackTrace(printWriter);
                System.out.println("Test failed with exception: " + e.getMessage());
                e.printStackTrace();
            }
        } catch (IOException e) {
            System.out.println("Error writing to file: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
