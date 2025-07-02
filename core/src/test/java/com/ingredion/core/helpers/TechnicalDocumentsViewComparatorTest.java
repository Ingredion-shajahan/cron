package com.ingredion.core.helpers;

import com.ingredion.core.bean.TechnicalDocumentsView;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TechnicalDocumentsViewComparatorTest {

    @Test
    void testCompare() {
        // Arrange
        TechnicalDocumentsViewComparator comparator = new TechnicalDocumentsViewComparator();
        
        TechnicalDocumentsView doc1 = new TechnicalDocumentsView();
        doc1.setDocumentType("Data Sheet");
        
        TechnicalDocumentsView doc2 = new TechnicalDocumentsView();
        doc2.setDocumentType("Technical Specification");
        
        // Act
        int result1 = comparator.compare(doc1, doc2);
        int result2 = comparator.compare(doc2, doc1);
        int result3 = comparator.compare(doc1, doc1);
        
        // Assert
        assertTrue(result1 < 0, "Data Sheet should come before Technical Specification alphabetically");
        assertTrue(result2 > 0, "Technical Specification should come after Data Sheet alphabetically");
        assertEquals(0, result3, "Comparing the same document type should return 0");
    }

    @Test
    void testSortingWithComparator() {
        // Arrange
        List<TechnicalDocumentsView> documents = new ArrayList<>();
        
        TechnicalDocumentsView doc1 = new TechnicalDocumentsView();
        doc1.setDocumentType("Technical Specification");
        documents.add(doc1);
        
        TechnicalDocumentsView doc2 = new TechnicalDocumentsView();
        doc2.setDocumentType("Data Sheet");
        documents.add(doc2);
        
        TechnicalDocumentsView doc3 = new TechnicalDocumentsView();
        doc3.setDocumentType("User Manual");
        documents.add(doc3);
        
        // Act
        Collections.sort(documents, new TechnicalDocumentsViewComparator());
        
        // Assert
        assertEquals("Data Sheet", documents.get(0).getDocumentType(), "Data Sheet should be first");
        assertEquals("Technical Specification", documents.get(1).getDocumentType(), "Technical Specification should be second");
        assertEquals("User Manual", documents.get(2).getDocumentType(), "User Manual should be third");
    }

    @Test
    void testWithNullDocumentType() {
        // Arrange
        TechnicalDocumentsViewComparator comparator = new TechnicalDocumentsViewComparator();
        
        TechnicalDocumentsView doc1 = new TechnicalDocumentsView();
        doc1.setDocumentType(null);
        
        TechnicalDocumentsView doc2 = new TechnicalDocumentsView();
        doc2.setDocumentType("Technical Specification");
        
        // Act & Assert
        assertThrows(NullPointerException.class, () -> comparator.compare(doc1, doc2),
                "Comparing with null document type should throw NullPointerException");
    }
}
