package org.mediashelf.tv;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** In-memory snapshots only: no files, credentials, or cross-query results. */
final class LastSuccessfulResultCache<T> {
    private final Map<String,List<T>> entries;
    LastSuccessfulResultCache(int capacity){
        if(capacity<1)throw new IllegalArgumentException("capacity");
        entries=new LinkedHashMap<String,List<T>>(capacity,0.75f,true){
            @Override protected boolean removeEldestEntry(Map.Entry<String,List<T>> entry){
                return size()>capacity;
            }
        };
    }
    void put(String key,List<T> rows){entries.put(key,new ArrayList<>(rows));}
    List<T> get(String key){
        List<T> rows=entries.get(key);
        return rows==null?new ArrayList<>():new ArrayList<>(rows);
    }
}
