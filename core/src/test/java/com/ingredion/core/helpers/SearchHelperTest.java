package com.ingredion.core.helpers;

import com.ingredion.core.bean.CategoryType;
import com.ingredion.core.services.product.ProductManager;
import com.ingredion.core.services.sharepoint.IngredionSharePointService;
import com.ingredion.core.services.taxonomy.models.Application;
import com.ingredion.core.services.taxonomy.models.Attribute;
import com.ingredion.core.services.taxonomy.models.Region;
import com.ingredion.core.services.taxonomy.models.SubApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SearchHelperTest {

    private SearchHelper searchHelper;

    @Mock
    private IngredionSharePointService mockSharePointService;

    @Mock
    private ProductManager mockProductManager;

    @Mock
    private Region mockRegion;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        searchHelper = new SearchHelper();
        
        when(mockRegion.getName()).thenReturn("US");
    }

    @Test
    void testGetCount_FirstPageWithFewerItemsThanPageSize() {
        // Arrange
        int pageSize = 10;
        int pageNumber = 1;
        int paginationCount = 1;
        long totalCount = 5;

        // Act
        String result = searchHelper.GetCount(pageSize, pageNumber, paginationCount, totalCount);

        // Assert
        assertEquals("1-5", result, "Should show 1-5 for first page with 5 items");
    }

    @Test
    void testGetCount_FirstPageWithMoreItemsThanPageSize() {
        // Arrange
        int pageSize = 10;
        int pageNumber = 1;
        int paginationCount = 2;
        long totalCount = 15;

        // Act
        String result = searchHelper.GetCount(pageSize, pageNumber, paginationCount, totalCount);

        // Assert
        assertEquals("1-10", result, "Should show 1-10 for first page with 15 total items");
    }

    @Test
    void testGetCount_MiddlePage() {
        // Arrange
        int pageSize = 10;
        int pageNumber = 2;
        int paginationCount = 3;
        long totalCount = 25;

        // Act
        String result = searchHelper.GetCount(pageSize, pageNumber, paginationCount, totalCount);

        // Assert
        assertEquals("11-20", result, "Should show 11-20 for second page with 25 total items");
    }

    @Test
    void testGetCount_LastPage() {
        // Arrange
        int pageSize = 10;
        int pageNumber = 3;
        int paginationCount = 3;
        long totalCount = 25;

        // Act
        String result = searchHelper.GetCount(pageSize, pageNumber, paginationCount, totalCount);

        // Assert
        assertEquals("21-25", result, "Should show 21-25 for last page with 25 total items");
    }

    @Test
    void testGetApplications_WithValidData() {
        // Arrange
        List<Application> applications = new ArrayList<>();
        Application app1 = mock(Application.class);
        when(app1.getId()).thenReturn(1);
        when(app1.getTitle()).thenReturn("Application 1");
        
        Application app2 = mock(Application.class);
        when(app2.getId()).thenReturn(2);
        when(app2.getTitle()).thenReturn("Application 2");
        
        applications.add(app1);
        applications.add(app2);
        
        when(mockProductManager.getApplications(mockRegion)).thenReturn(applications);
        
        // Mock sub-applications for app1
        List<SubApplication> subApps1 = new ArrayList<>();
        SubApplication subApp1 = mock(SubApplication.class);
        when(subApp1.getId()).thenReturn(101);
        when(subApp1.getTitle()).thenReturn("SubApp 1");
        List<Application> parentApps1 = new ArrayList<>();
        parentApps1.add(app1);
        when(subApp1.getApplications()).thenReturn(parentApps1);
        subApps1.add(subApp1);
        
        when(mockProductManager.getSubApplications(mockRegion)).thenReturn(subApps1);
        
        // Mock attributes for subApp1
        List<Attribute> attributes = new ArrayList<>();
        Attribute attr1 = mock(Attribute.class);
        when(attr1.getId()).thenReturn(1001);
        when(attr1.getTitle()).thenReturn("Attribute 1");
        List<SubApplication> attrSubApps = new ArrayList<>();
        attrSubApps.add(subApp1);
        when(attr1.getSubApplications()).thenReturn(attrSubApps);
        attributes.add(attr1);
        
        when(mockProductManager.getAttributes(mockRegion)).thenReturn(attributes);

        // Act
        List<CategoryType> result = searchHelper.getApplications(mockRegion, mockProductManager);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(2, result.size(), "Should return 2 applications");
        assertEquals("Application 1", result.get(0).getLabel(), "First application should be Application 1");
        assertEquals("Application 2", result.get(1).getLabel(), "Second application should be Application 2");
        
        // Verify sub-applications were added to app1
        assertNotNull(result.get(0).getChildren(), "App1 should have children");
        assertEquals(1, result.get(0).getChildren().size(), "App1 should have 1 sub-application");
        assertEquals("SubApp 1", result.get(0).getChildren().get(0).getLabel(), "SubApp1 should be added to App1");
        
        // Verify attributes were added to subApp1
        assertNotNull(result.get(0).getChildren().get(0).getChildren(), "SubApp1 should have children");
        assertEquals(1, result.get(0).getChildren().get(0).getChildren().size(), "SubApp1 should have 1 attribute");
        assertEquals("Attribute 1", result.get(0).getChildren().get(0).getChildren().get(0).getLabel(), "Attribute1 should be added to SubApp1");
    }

    @Test
    void testGetApplications_WithNullApplications() {
        // Arrange
        when(mockProductManager.getApplications(mockRegion)).thenReturn(null);

        // Act
        List<CategoryType> result = searchHelper.getApplications(mockRegion, mockProductManager);

        // Assert
        assertNull(result, "Result should be null when applications are null");
    }

    @Test
    void testGetSubApplications_WithValidData() {
        // Arrange
        int applicationId = 1;
        
        List<SubApplication> subApps = new ArrayList<>();
        SubApplication subApp1 = mock(SubApplication.class);
        when(subApp1.getId()).thenReturn(101);
        when(subApp1.getTitle()).thenReturn("SubApp 1");
        List<Application> parentApps1 = new ArrayList<>();
        Application app1 = mock(Application.class);
        when(app1.getId()).thenReturn(applicationId);
        parentApps1.add(app1);
        when(subApp1.getApplications()).thenReturn(parentApps1);
        subApps.add(subApp1);
        
        SubApplication subApp2 = mock(SubApplication.class);
        when(subApp2.getId()).thenReturn(102);
        when(subApp2.getTitle()).thenReturn("SubApp 2");
        List<Application> parentApps2 = new ArrayList<>();
        Application app2 = mock(Application.class);
        when(app2.getId()).thenReturn(2); // Different application ID
        parentApps2.add(app2);
        when(subApp2.getApplications()).thenReturn(parentApps2);
        subApps.add(subApp2);
        
        when(mockSharePointService.getSubApplications()).thenReturn(subApps);

        // Act
        List<CategoryType> result = searchHelper.getSubApplications(mockRegion, applicationId, mockSharePointService.getSubApplications());

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(1, result.size(), "Should return 1 sub-application for application ID 1");
        assertEquals("SubApp 1", result.get(0).getLabel(), "Should return SubApp 1");
        assertEquals(101, result.get(0).getKey(), "Should have correct key");
    }

    @Test
    void testGetSubApplications_WithNullSubApplications() {
        // Arrange
        when(mockSharePointService.getSubApplications()).thenReturn(null);

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                searchHelper.getSubApplications(mockRegion, 1, mockSharePointService.getSubApplications())
        );
    }

    @Test
    void testGetAttributes_WithValidData() {
        // Arrange
        int subApplicationId = 101;
        
        List<Attribute> attributes = new ArrayList<>();
        Attribute attr1 = mock(Attribute.class);
        when(attr1.getId()).thenReturn(1001);
        when(attr1.getTitle()).thenReturn("Attribute 1");
        List<SubApplication> attrSubApps1 = new ArrayList<>();
        SubApplication subApp1 = mock(SubApplication.class);
        when(subApp1.getId()).thenReturn(subApplicationId);
        attrSubApps1.add(subApp1);
        when(attr1.getSubApplications()).thenReturn(attrSubApps1);
        attributes.add(attr1);
        
        Attribute attr2 = mock(Attribute.class);
        when(attr2.getId()).thenReturn(1002);
        when(attr2.getTitle()).thenReturn("Attribute 2");
        List<SubApplication> attrSubApps2 = new ArrayList<>();
        SubApplication subApp2 = mock(SubApplication.class);
        when(subApp2.getId()).thenReturn(102); // Different sub-application ID
        attrSubApps2.add(subApp2);
        when(attr2.getSubApplications()).thenReturn(attrSubApps2);
        attributes.add(attr2);
        
        when(mockSharePointService.getAttributes()).thenReturn(attributes);

        // Act
        List<CategoryType> result = searchHelper.getAttributes(mockRegion, subApplicationId, mockSharePointService.getAttributes());

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(1, result.size(), "Should return 1 attribute for sub-application ID 101");
        assertEquals("Attribute 1", result.get(0).getLabel(), "Should return Attribute 1");
        assertEquals(1001, result.get(0).getKey(), "Should have correct key");
    }

    @Test
    void testGetAttributes_WithNullAttributes() {
        // Arrange
        when(mockSharePointService.getAttributes()).thenReturn(null);

        // Act
        List<CategoryType> result = searchHelper.getAttributes(mockRegion, 101, mockSharePointService.getAttributes());

        // Assert
        assertNull(result, "Result should be null when attributes are null");
    }
}
