package org.mediashelf.tv;

/** Bounded retry policy for ordinary idempotent GET requests. */
final class HttpRetryPolicy {
    private HttpRetryPolicy(){}
    static boolean retryable(int status){
        return status==502 || status==503 || status==504;
    }
}
