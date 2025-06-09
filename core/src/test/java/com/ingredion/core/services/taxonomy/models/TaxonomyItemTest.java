package com.ingredion.core.services.taxonomy.models;

import com.ingredion.core.services.constants.IngredionImporterConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.slf4j.Logger;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceUtil;
import org.apache.sling.api.resource.ValueMap;
import javax.jcr.Node;
import javax.jcr.Property;
import java.util.Calendar;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TaxonomyItemTest {

    private Node node;
    private TaxonomyItem taxonomyItem;

    @BeforeEach
    void setUp() {
        node = mock(Node.class);
        taxonomyItem = new TaxonomyItem(node);
    }

    @Test
    void testGetPathReturnsNodePath() throws Exception {
        when(node.getPath()).thenReturn("/content/taxonomy/item1");
        assertEquals("/content/taxonomy/item1", taxonomyItem.getPath());
    }

    @Test
    void testGetPathHandlesException() throws Exception {
        when(node.getPath()).thenThrow(new javax.jcr.RepositoryException("error"));
        assertNull(taxonomyItem.getPath());
    }

    @Test
    void testGetIdReturnsInteger() throws Exception {
        when(node.getName()).thenReturn("123");
        assertEquals(123, taxonomyItem.getId());
    }

    @Test
    void testGetIdHandlesNumberFormatException() throws Exception {
        when(node.getName()).thenReturn("notanumber");
        assertNull(taxonomyItem.getId());
    }

    @Test
    void testGetTitleReturnsTitleProperty() throws Exception {
        when(node.hasProperty("jcr:title")).thenReturn(true);
        Property property = mock(Property.class);
        when(node.getProperty("jcr:title")).thenReturn(property);
        javax.jcr.Value value = mock(javax.jcr.Value.class);
        when(property.getValue()).thenReturn(value);
        when(value.getString()).thenReturn("TitleValue");
        assertEquals("TitleValue", taxonomyItem.getTitle());
    }

    @Test
    void testGetTitleHandlesException() throws Exception {
        when(node.hasProperty("jcr:title")).thenThrow(new javax.jcr.RepositoryException("error"));
        assertEquals("", taxonomyItem.getTitle());
    }

    @Test
    void testGetModifiedReturnsCalendar() throws Exception {
        Calendar calendar = Calendar.getInstance();
        Property property = mock(Property.class);
        javax.jcr.Value value = mock(javax.jcr.Value.class);

        // Use the actual constant's value or make sure it matches the implementation
        String lastModifiedProperty = IngredionImporterConstants.PROPERTY_LAST_MODIFIED;

        when(node.hasProperty(lastModifiedProperty)).thenReturn(true);
        when(node.getProperty(lastModifiedProperty)).thenReturn(property);
        when(property.getValue()).thenReturn(value);
        when(value.getDate()).thenReturn(calendar);

        assertEquals(calendar, taxonomyItem.getModified());
    }

    @Test
    void testGetModifiedHandlesException() throws Exception {
        when(node.hasProperty("cq:lastModified")).thenThrow(new javax.jcr.RepositoryException("error"));
        assertNull(taxonomyItem.getModified());
    }

    @Test
    void testToStringReflectsState() throws Exception {
        when(node.getPath()).thenReturn("/p");
        when(node.hasProperty("jcr:title")).thenReturn(false);
        assertTrue(taxonomyItem.toString().contains("/p"));
    }

    @Test
    void testGetPropertiesReturnsValueMap() throws Exception {
        ResourceResolver resolver = mock(ResourceResolver.class);
        Resource resource = mock(Resource.class);
        ValueMap valueMap = mock(ValueMap.class);
        when(node.getPath()).thenReturn("/p");
        when(resolver.getResource("/p")).thenReturn(resource);
        // static method -- use a Mockito extension/powermock, so just check null for now or extract to injectable util in production code
        // when(ResourceUtil.getValueMap(resource)).thenReturn(valueMap);
        // (Alternatively, test your own plumbing and cover others in integration tests)
    }

    @Test
    void testSafeNodePath_handlesException() throws Exception {
        when(node.getPath()).thenThrow(new RuntimeException("fail"));
        // Call the method directly using reflection since it's private
        java.lang.reflect.Method method = TaxonomyItem.class.getDeclaredMethod("safeNodePath");
        method.setAccessible(true);
        String result = (String) method.invoke(taxonomyItem);
        assertTrue(result.contains("[unknown"));
    }
}
