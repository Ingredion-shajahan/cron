package com.ingredion.core.services.taxonomy.services.interceptors;

import com.ingredion.core.services.sharepoint.SPOnline;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class MockingTest {
    
    @Test
    public void testStaticMocking() {
        // This test just verifies that static mocking works
        String username = "test.user";
        String password = "test.password";
        String domain = "test.domain";
        
        String rtFa = "rtFa=test-rtfa-token";
        String fedAuth = "FedAuth=test-fedauth-token";
        Pair<String, String> mockToken = new ImmutablePair<>(rtFa, fedAuth);
        
        try (MockedStatic<SPOnline> mockedStatic = mockStatic(SPOnline.class)) {
            // Set up the mock to return our token pair
            mockedStatic.when(() -> SPOnline.login(username, password, domain))
                    .thenReturn(mockToken);
            
            // Call the method and verify it returns our mock value
            Pair<String, String> result = SPOnline.login(username, password, domain);
            
            // Verify the result
            assertEquals(rtFa, result.getLeft());
            assertEquals(fedAuth, result.getRight());
            
            // Verify the static method was called with the correct parameters
            mockedStatic.verify(() -> SPOnline.login(username, password, domain));
            
            System.out.println("Static mocking test passed!");
        }
    }
}
