package com.ingredion.core.helpers;
import com.ingredion.core.bean.TechnicalDocumentsView;
import java.util.Comparator;

public class TechnicalDocumentsViewComparator implements Comparator<TechnicalDocumentsView> {

    @Override
    public int compare(TechnicalDocumentsView o1, TechnicalDocumentsView o2) {
        return o1.getDocumentType().compareTo(o2.getDocumentType());
    }
}
