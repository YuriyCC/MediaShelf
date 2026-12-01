package org.mediashelf.tv;

import java.io.IOException;

/** A bounded, local-only report of the original failing HTTP response. */
final class HttpDiagnosticException extends IOException {
    private final String requestUrl, finalUrl, statusMessage, contentType, excerpt;
    private final int status;

    HttpDiagnosticException(String requestUrl, String finalUrl, int status,
                            String statusMessage, String contentType, String visibleBody) {
        super("HTTP " + status);
        this.requestUrl=requestUrl;
        this.finalUrl=finalUrl;
        this.status=status;
        this.statusMessage=clean(statusMessage,120);
        this.contentType=clean(contentType,120);
        this.excerpt=clean(visibleBody,800);
    }

    private static String clean(String value,int max){
        if(value==null)return "";
        String s=value.replaceAll("[\\p{Cntrl}\\s]+"," ").trim();
        return s.length()>max?s.substring(0,max)+"…":s;
    }

    String report(){
        return "HTTP: "+status+(statusMessage.isEmpty()?"":" "+statusMessage)+
            "\nЗапрос: "+requestUrl+
            "\nКонечный URL: "+finalUrl+
            "\nТип ответа: "+(contentType.isEmpty()?"не указан":contentType)+
            "\n\nТекст ответа (до 800 символов):\n"+
            (excerpt.isEmpty()?"нет доступного текста":excerpt);
    }
}
