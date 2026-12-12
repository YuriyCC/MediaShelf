package org.mediashelf.tv;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class NetworkReliabilityTest {
    @Test public void retriesOnlyTransientServerFailures(){
        assertTrue(HttpRetryPolicy.retryable(502));
        assertTrue(HttpRetryPolicy.retryable(503));
        assertTrue(HttpRetryPolicy.retryable(504));
        for(int code:new int[]{200,301,400,401,403,404,429,500})
            assertFalse("status "+code,HttpRetryPolicy.retryable(code));
    }
    @Test public void browsePathHasTrailingSlash(){
        assertTrue(SitePages.start("",0).url.endsWith("/torrents/browse/all/"));
        assertTrue(SitePages.start("",6080).url.endsWith("/torrents/browse/0/"));
    }
    @Test public void cacheKeepsSnapshotsSeparateAndBounded(){
        LastSuccessfulResultCache<String> c=new LastSuccessfulResultCache<>(2);
        List<String> rows=new java.util.ArrayList<>(Arrays.asList("a","b"));
        c.put("query1",rows);
        rows.clear();
        assertEquals(Arrays.asList("a","b"),c.get("query1"));
        assertTrue(c.get("query2").isEmpty());
        c.get("query1").clear();
        assertEquals(2,c.get("query1").size());
        c.put("query2",Collections.singletonList("c"));
        c.put("query3",Collections.singletonList("d"));
        assertTrue(c.get("query1").isEmpty());
        assertEquals(Collections.singletonList("c"),c.get("query2"));
        c.put("query2",Collections.emptyList());
        assertTrue(c.get("query2").isEmpty());
    }
}
