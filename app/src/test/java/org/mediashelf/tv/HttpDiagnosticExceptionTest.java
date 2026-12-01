package org.mediashelf.tv;
import org.junit.Test;
import static org.junit.Assert.*;
public class HttpDiagnosticExceptionTest {
    @Test public void showsOriginalAndFinalUrlAndStatus(){
        HttpDiagnosticException e=new HttpDiagnosticException("https://example.test/a",
            "https://example.test/b",502,"Bad Gateway","text/html","Server\n error");
        assertEquals("HTTP 502",e.getMessage());
        assertTrue(e.report().contains("HTTP: 502 Bad Gateway"));
        assertTrue(e.report().contains("https://example.test/a"));
        assertTrue(e.report().contains("https://example.test/b"));
        assertTrue(e.report().contains("Server error"));
    }
    @Test public void handlesEmptyAndLongResponse(){
        assertTrue(new HttpDiagnosticException("a","a",403,null,null,null).report().contains("нет доступного текста"));
        String report=new HttpDiagnosticException("a","a",403,"Forbidden","text/plain","x".repeat(900)).report();
        assertTrue(report.contains("x".repeat(800)+"…"));
        assertFalse(report.contains("x".repeat(801)));
    }
}
