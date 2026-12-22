package org.dataone.cn.indexer.convert;

import static org.junit.Assert.assertEquals;

import java.util.Locale;

import org.junit.Test;

import com.carrotsearch.randomizedtesting.annotations.ThreadLeakScope;

@ThreadLeakScope(ThreadLeakScope.Scope.NONE)
public class FgdcDateConverterTest {

    /**
     * Output must be a Solr date with ASCII digits, and English month names must parse,
     * regardless of the JVM default locale (e.g. fa-IR formats digits as Persian numerals).
     */
    @Test
    public void testConvertIsLocaleIndependent() {
        Locale original = Locale.getDefault();
        try {
            for (String tag : new String[] {"en-US", "fa-IR", "ar-EG", "de-DE"}) {
                Locale.setDefault(Locale.forLanguageTag(tag));
                FgdcDateConverter converter = new FgdcDateConverter();
                assertEquals(tag, "1986-03-01T00:00:00.000Z", converter.convert("19860301"));
                assertEquals(tag, "1999-03-01T00:00:00.000Z", converter.convert("Mar 1999"));
            }
        } finally {
            Locale.setDefault(original);
        }
    }
}
